#Requires -Version 5.1
<#
.SYNOPSIS
    Despliega kafka-admin-service en su EC2 via SSH (env + compose), usando la imagen del pipeline (GHCR).
.DESCRIPTION
    Sigue el patron de deploy-analytics-service.ps1: sube el
    infra/docker/kafka-admin-service/docker-compose.yml propio + un .env generado
    (KAFKA_BOOTSTRAP_SERVERS desde terraform, JWT/CORS desde infra/envs/comun.env,
    imagen GHCR del pipeline .github/workflows/docker-publish.yml).
    Overrides por servicio: infra/envs/kafka-admin-service/.env.
    Limpia el stack legado (docker-compose.prod.yml) del user_data si existe.
.EXAMPLE
    .\deploy-kafka-admin.ps1
#>
[CmdletBinding()]
param(
    [string]$KeyPath,
    [string]$HostIp,
    [string]$KafkaBootstrapServers,
    [string]$SshUser = "ec2-user",
    [string]$AppDir = "/opt/kafka-admin",
    [string]$Image,
    [string]$TerraformExe,
    [string]$EnvDeployFile,
    [string]$CorsAllowedOrigins
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "_comun.ps1")

$TerraformDir = Join-Path $PSScriptRoot "..\terraform"
$Exe = Get-TerraformExe -Override $TerraformExe
$comun = Initialize-ComunEnv -ScriptRoot $PSScriptRoot -EnvDeployFile $EnvDeployFile
$deploy = $comun.Values
$KeyPath = Assert-SshKey -KeyPath $KeyPath -Deploy $deploy -EnvPath $comun.Path

if (-not $HostIp) { $HostIp = Get-TerraformOutput -Name "ec2_kafka_admin_public_ip" -Exe $Exe -TerraformDir $TerraformDir }
if (-not $KafkaBootstrapServers) {
    $KafkaBootstrapServers = Get-TerraformOutput -Name "kafka_bootstrap_servers" -Exe $Exe -TerraformDir $TerraformDir
}

# Imagen por defecto = la que genera el pipeline (GHCR). Override: GHCR_IMAGE_KAFKA_ADMIN / -Image.
if (-not $Image) {
    $Image = if ($deploy["GHCR_IMAGE_KAFKA_ADMIN"]) { $deploy["GHCR_IMAGE_KAFKA_ADMIN"] } else { "ghcr.io/duocuc-warencitos/kafka-admin-service:latest" }
}

# CORS en AWS: kafka-admin-service expuesto por API Gateway -> CORS_ENABLED=true + origen del front.
if (-not $CorsAllowedOrigins) { $CorsAllowedOrigins = $deploy["CORS_ALLOWED_ORIGINS"] }
$JwtIssuerUri = $deploy["JWT_ISSUER_URI"]

$baseLines = @(
    "SERVER_PORT=8080"
    "KAFKA_BOOTSTRAP_SERVERS=$KafkaBootstrapServers"
    "JWT_ISSUER_URI=$JwtIssuerUri"
    "CORS_ENABLED=true"
    "CORS_ALLOWED_ORIGINS=$CorsAllowedOrigins"
    "GHCR_IMAGE_KAFKA_ADMIN=$Image"
)

$overrides = Get-ServiceOverrides -ScriptRoot $PSScriptRoot -Service "kafka-admin-service"
$envLines = Merge-EnvLines -BaseLines $baseLines -Overrides $overrides

if (-not ($envLines | Where-Object { $_ -match "^CORS_ALLOWED_ORIGINS=.+" })) {
    Write-Host "==> Aviso: CORS_ALLOWED_ORIGINS vacio; el front no podra llamar a kafka-admin-service (POST/DELETE -> 403)."
}
if (-not ($envLines | Where-Object { $_ -match "^KAFKA_BOOTSTRAP_SERVERS=.+" })) {
    Write-Host "==> Aviso: KAFKA_BOOTSTRAP_SERVERS vacio; kafka-admin-service no podra conectar al cluster Kafka."
}
if (-not ($envLines | Where-Object { $_ -match "^JWT_ISSUER_URI=.+" })) {
    Write-Host "==> Aviso: JWT_ISSUER_URI vacio; las llamadas autenticadas fallaran (401)."
}

$target = "$SshUser@$HostIp"
$sshOptions = @("-i", $KeyPath, "-o", "StrictHostKeyChecking=accept-new")

Wait-RemoteSsh -SshTarget $target -SshOptions $sshOptions
Ensure-RemoteDisk -SshTarget $target -SshOptions $sshOptions
Wait-RemoteDocker -SshTarget $target -SshOptions $sshOptions

$tmpEnv = Join-Path $env:TEMP "kafka-admin-service.env"
Write-EnvFile -Path $tmpEnv -Lines $envLines

$remoteScript = @'
set -e
APP_DIR="__APP_DIR__"
cd "$APP_DIR"
if [ -f docker-compose.prod.yml ]; then
  echo "Limpiando stack legado (docker-compose.prod.yml)..."
  docker compose --env-file .env -f docker-compose.prod.yml down --remove-orphans || true
  mv docker-compose.prod.yml docker-compose.prod.yml.legacy
fi
docker compose --env-file .env -f docker-compose.yml pull || echo 'Aviso: pull fallo; se usa la imagen local si existe'
docker compose --env-file .env -f docker-compose.yml up -d --remove-orphans
sleep 10
docker compose --env-file .env -f docker-compose.yml ps
docker logs --tail 30 kafka-admin-service || true
'@

$remoteScript = ($remoteScript.Replace("__APP_DIR__", $AppDir)) -replace "`r", ""

try {
    Write-Host "==> Preparando $AppDir en $target"
    ssh @sshOptions $target "sudo mkdir -p $AppDir && sudo chown -R ec2-user:ec2-user $AppDir"

    Write-Host "==> Subiendo docker-compose.yml + .env"
    scp @sshOptions "$PSScriptRoot\..\docker\kafka-admin-service\docker-compose.yml" "${target}:$AppDir/docker-compose.yml"
    scp @sshOptions $tmpEnv "${target}:$AppDir/.env"

    Connect-RemoteGhcr -Deploy $deploy -SshTarget $target -SshOptions $sshOptions

    Write-Host "==> Levantando kafka-admin-service ($Image)"
    Invoke-RemoteScript -SshTarget $target -SshOptions $sshOptions -Script $remoteScript
    if ($LASTEXITCODE -ne 0) { throw "docker compose up fallo en kafka-admin-service ($target)." }
}
finally {
    Remove-Item -LiteralPath $tmpEnv -Force -ErrorAction SilentlyContinue
}

$kafkaAdminIp = $HostIp
$null = Wait-HttpStatus -Url "http://${kafkaAdminIp}:8080/actuator/health" -Name "kafka-admin-service" -TimeoutSeconds 120 -AcceptStatus @(200)

Write-Host ""
Write-Host "kafka-admin-service desplegado. URL: http://${kafkaAdminIp}:8080/api/v1/kafka/admin"
Write-Host "(Via API Gateway: <apigw_url>/api/v1/kafka/admin)"


