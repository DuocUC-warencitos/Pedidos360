import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AuthService } from '@core/auth/auth.service';
import { NotificationService } from '@core/notification/notification.service';
import { QueryState } from '@shared/components/query-state/query-state';
import { UiEmptyState } from '@shared/ui/empty-state/ui-empty-state';
import { UiPager } from '@shared/ui/pager/ui-pager';

import {
    useCrearTopicKafkaMutation,
    useEliminarConsumerGroupKafkaMutation,
    useEliminarTopicKafkaMutation,
    useKafkaClusterQuery,
    useKafkaConsumerGroupOffsetsQuery,
    useKafkaConsumerGroupsQuery,
    useKafkaTopicDescriptionQuery,
    useKafkaTopicsQuery,
} from '../data/kafka-admin.queries';
import { TopicResponse } from '../data/kafka-admin.types';

const TAMANO_POR_DEFECTO = 8;

@Component({
    selector: 'app-kafka-admin-page',
    standalone: true,
    imports: [FormsModule, QueryState, UiEmptyState, UiPager],
    templateUrl: './kafka-admin-page.html',
})
export class KafkaAdminPage {
    private readonly notify = inject(NotificationService);
    private readonly auth = inject(AuthService);

    readonly isAdmin = computed(() => this.auth.isAdmin());

    // ---- Topics ----
    readonly textoBusqueda = signal('');
    readonly pagina = signal(0);
    readonly tamano = signal(TAMANO_POR_DEFECTO);

    readonly topicsQuery = useKafkaTopicsQuery();
    readonly consumerGroupsQuery = useKafkaConsumerGroupsQuery();
    readonly clusterQuery = useKafkaClusterQuery();

    readonly topicNombre = signal('');
    readonly topicPartitions = signal(1);
    readonly topicReplicationFactor = signal(1);
    readonly panelCreacion = signal(false);

    readonly topicSeleccionado = signal<string | null>(null);
    readonly grupoSeleccionado = signal<string | null>(null);

    readonly descripcionTopicQuery = useKafkaTopicDescriptionQuery(this.topicSeleccionado);
    readonly offsetsQuery = useKafkaConsumerGroupOffsetsQuery(this.grupoSeleccionado);

    private readonly crearTopicMutation = useCrearTopicKafkaMutation(
        () => {
            this.notify.success('Topic creado');
            this.topicNombre.set('');
            this.panelCreacion.set(false);
        },
        () => this.notify.error('No se pudo crear el topic.'),
    );

    private readonly eliminarTopicMutation = useEliminarTopicKafkaMutation(
        () => this.notify.success('Topic eliminado'),
        () => this.notify.error('No se pudo eliminar el topic.'),
    );

    private readonly eliminarConsumerGroupMutation = useEliminarConsumerGroupKafkaMutation(
        () => {
            this.notify.success('Consumer group eliminado');
            this.grupoSeleccionado.set(null);
        },
        () => this.notify.error('No se pudo eliminar el consumer group.'),
    );

    readonly procesando = computed(() =>
        this.crearTopicMutation.isPending() ||
        this.eliminarTopicMutation.isPending() ||
        this.eliminarConsumerGroupMutation.isPending(),
    );

    readonly cargandoCatalogo = computed(() =>
        this.topicsQuery.isFetching() ||
        this.consumerGroupsQuery.isFetching() ||
        this.clusterQuery.isFetching(),
    );

    readonly topics = computed(() => this.topicsQuery.data() ?? []);
    readonly consumerGroups = computed(() => this.consumerGroupsQuery.data() ?? []);
    readonly cluster = computed(() => this.clusterQuery.data() ?? null);

    readonly topicsFiltrados = computed(() => {
        const q = this.textoBusqueda().trim().toLowerCase();
        const lista = this.topics();
        if (q === '') return lista;
        return lista.filter((t) => t.name.toLowerCase().includes(q));
    });

    readonly totalTopics = computed(() => this.topics().length);
    readonly totalParticiones = computed(() =>
        this.topics().reduce((acc, t) => acc + (t.partitions ?? 0), 0),
    );
    readonly totalConsumerGroups = computed(() => this.consumerGroups().length);
    readonly totalBrokers = computed(() => this.cluster()?.brokers?.length ?? 0);

    readonly totalElementos = computed(() => this.topicsFiltrados().length);
    readonly totalPaginas = computed(() => Math.max(1, Math.ceil(this.totalElementos() / this.tamano())));

    readonly topicsPagina = computed(() => {
        const inicio = this.pagina() * this.tamano();
        return this.topicsFiltrados().slice(inicio, inicio + this.tamano());
    });

    readonly hayFiltros = computed(() => this.textoBusqueda().trim() !== '');

    readonly descripcion = computed(() => this.descripcionTopicQuery.data() ?? null);
    readonly offsets = computed(() => this.offsetsQuery.data() ?? []);

    refrescar(): void {
        void this.topicsQuery.refetch();
        void this.consumerGroupsQuery.refetch();
        void this.clusterQuery.refetch();
    }

    alternarCreacion(): void {
        if (this.procesando()) return;
        this.panelCreacion.update((v) => !v);
    }

    limpiarFiltros(): void {
        this.textoBusqueda.set('');
        this.pagina.set(0);
    }

    buscar(valor: string): void {
        this.textoBusqueda.set(valor);
        this.pagina.set(0);
    }

    irAPagina(pagina: number): void {
        if (pagina < 0 || pagina >= this.totalPaginas()) return;
        this.pagina.set(pagina);
    }

    cambiarTamano(tamano: number): void {
        this.tamano.set(tamano);
        this.pagina.set(0);
    }

    alternarTopic(name: string): void {
        this.topicSeleccionado.update((actual) => (actual === name ? null : name));
    }

    alternarGrupo(groupId: string): void {
        this.grupoSeleccionado.update((actual) => (actual === groupId ? null : groupId));
    }

    crearTopic(): void {
        if (this.procesando()) return;

        const nombre = this.topicNombre().trim();

        if (nombre === '') {
            this.notify.error('Ingresa el nombre del topic.');
            return;
        }

        const partitions = Math.floor(Number(this.topicPartitions()));
        const replicationFactor = Math.floor(Number(this.topicReplicationFactor()));

        if (!Number.isFinite(partitions) || partitions < 1) {
            this.notify.error('Las particiones deben ser un entero ≥ 1.');
            return;
        }

        if (!Number.isFinite(replicationFactor) || replicationFactor < 1) {
            this.notify.error('El factor de replicación debe ser un entero ≥ 1.');
            return;
        }

        this.crearTopicMutation.mutate({ name: nombre, partitions, replicationFactor });
    }

    eliminarTopic(topic: TopicResponse): void {
        if (this.procesando()) return;

        if (!window.confirm(`¿Seguro que quieres eliminar el topic "${topic.name}"?`)) {
            return;
        }

        this.eliminarTopicMutation.mutate(topic.name);
    }

    eliminarConsumerGroup(groupId: string): void {
        if (this.procesando()) return;

        if (!window.confirm(`¿Seguro que quieres eliminar el consumer group "${groupId}"?`)) {
            return;
        }

        this.eliminarConsumerGroupMutation.mutate(groupId);
    }
}
