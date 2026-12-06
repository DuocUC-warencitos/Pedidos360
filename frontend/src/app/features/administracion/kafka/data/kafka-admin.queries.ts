import { inject } from '@angular/core';
import { injectMutation, injectQuery, keepPreviousData, QueryClient } from '@tanstack/angular-query-experimental';
import { lastValueFrom } from 'rxjs';

import { KafkaAdminService } from './kafka-admin.service';
import {
  ClusterResponse,
  ConsumerGroupOffsetResponse,
  ConsumerGroupResponse,
  TopicDescriptionResponse,
  TopicRequest,
  TopicResponse,
} from './kafka-admin.types';

const INTERVALO_REFRESCO_MS = 5000;
const CLAVE_KAFKA = ['kafka'];

function refrescoAutomatico() {
  return {
    refetchInterval: INTERVALO_REFRESCO_MS,
    refetchIntervalInBackground: false,
    refetchOnWindowFocus: false,
  };
}

export function useKafkaTopicsQuery() {
  const service = inject(KafkaAdminService);

  return injectQuery(() => ({
    queryKey: [...CLAVE_KAFKA, 'topics'],
    queryFn: async (): Promise<TopicResponse[]> => await lastValueFrom(service.listarTopics()),
    placeholderData: keepPreviousData,
    ...refrescoAutomatico(),
  }));
}

export function useKafkaTopicDescriptionQuery(name: () => string | null) {
  const service = inject(KafkaAdminService);

  return injectQuery(() => ({
    queryKey: [...CLAVE_KAFKA, 'topics', name(), 'description'],
    queryFn: async (): Promise<TopicDescriptionResponse> =>
      await lastValueFrom(service.obtenerDescripcionTopic(name() as string)),
    enabled: name() !== null && name() !== '',
  }));
}

export function useKafkaConsumerGroupsQuery() {
  const service = inject(KafkaAdminService);

  return injectQuery(() => ({
    queryKey: [...CLAVE_KAFKA, 'consumer-groups'],
    queryFn: async (): Promise<ConsumerGroupResponse[]> => await lastValueFrom(service.listarConsumerGroups()),
    placeholderData: keepPreviousData,
    ...refrescoAutomatico(),
  }));
}

export function useKafkaConsumerGroupOffsetsQuery(groupId: () => string | null) {
  const service = inject(KafkaAdminService);

  return injectQuery(() => ({
    queryKey: [...CLAVE_KAFKA, 'consumer-groups', groupId(), 'offsets'],
    queryFn: async (): Promise<ConsumerGroupOffsetResponse[]> =>
      await lastValueFrom(service.listarOffsetsConsumerGroup(groupId() as string)),
    enabled: groupId() !== null && groupId() !== '',
  }));
}

export function useKafkaClusterQuery() {
  const service = inject(KafkaAdminService);

  return injectQuery(() => ({
    queryKey: [...CLAVE_KAFKA, 'cluster'],
    queryFn: async (): Promise<ClusterResponse> => await lastValueFrom(service.describirCluster()),
    ...refrescoAutomatico(),
  }));
}

export function useCrearTopicKafkaMutation(
  onSuccessCb: () => void,
  onErrorCb: (err: unknown) => void,
) {
  const service = inject(KafkaAdminService);
  const qc = inject(QueryClient);

  return injectMutation(() => ({
    mutationFn: (request: TopicRequest) => lastValueFrom(service.crearTopic(request)),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: CLAVE_KAFKA });
      onSuccessCb();
    },
    onError: onErrorCb,
  }));
}

export function useEliminarTopicKafkaMutation(
  onSuccessCb: () => void,
  onErrorCb: (err: unknown) => void,
) {
  const service = inject(KafkaAdminService);
  const qc = inject(QueryClient);

  return injectMutation(() => ({
    mutationFn: (name: string) => lastValueFrom(service.eliminarTopic(name)),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: CLAVE_KAFKA });
      onSuccessCb();
    },
    onError: onErrorCb,
  }));
}

export function useEliminarConsumerGroupKafkaMutation(
  onSuccessCb: () => void,
  onErrorCb: (err: unknown) => void,
) {
  const service = inject(KafkaAdminService);
  const qc = inject(QueryClient);

  return injectMutation(() => ({
    mutationFn: (groupId: string) => lastValueFrom(service.eliminarConsumerGroup(groupId)),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: CLAVE_KAFKA });
      onSuccessCb();
    },
    onError: onErrorCb,
  }));
}
