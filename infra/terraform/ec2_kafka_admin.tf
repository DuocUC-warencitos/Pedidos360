# ---------- EC2 kafka-admin-service ----------
# Administracion Kafka (topics/consumer-groups/cluster) expuesta por API Gateway.
# kafka-admin-service habla con el cluster Kafka KRaft existente (puerto 9092).
# Sigue el patron de analytics/rabbit-admin: EC2 con Docker + compose propio
# (infra/docker/kafka-admin-service/docker-compose.yml); el compose + .env los sube
# infra/scripts/deploy-kafka-admin.ps1 (integrado en deploy-all.ps1).
resource "aws_instance" "kafka_admin" {
  ami                         = local.ami_id
  instance_type               = var.instance_type
  subnet_id                   = local.public_subnet_ids[0]
  vpc_security_group_ids      = [aws_security_group.ec2_kafka_admin.id]
  key_name                    = var.key_name
  associate_public_ip_address = true

  root_block_device {
    volume_size = var.ec2_volume_size
  }

  user_data = templatefile("${path.module}/user_data_docker.sh.tmpl", {
    app_dir = "/opt/kafka-admin"
  })

  tags = { Name = "${var.project}-kafka-admin-ec2" }

  depends_on = [aws_instance.kafka]
}
