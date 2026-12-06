import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { apiAdminKafka } from './kafka-admin.api';
import {
  ClusterResponse,
  ConsumerGroupDescriptionResponse,
  ConsumerGroupOffsetResponse,
  ConsumerGroupResponse,
  TopicDescriptionResponse,
  TopicRequest,
  TopicResponse,
} from './kafka-admin.types';

@Injectable({
  providedIn: 'root',
})
export class KafkaAdminService {
  private readonly http = inject(HttpClient);

  listarTopics(): Observable<TopicResponse[]> {
    return this.http.get<TopicResponse[]>(apiAdminKafka.get.topics);
  }

  obtenerTopic(name: string): Observable<TopicResponse> {
    return this.http.get<TopicResponse>(apiAdminKafka.get.topic(name));
  }

  obtenerDescripcionTopic(name: string): Observable<TopicDescriptionResponse> {
    return this.http.get<TopicDescriptionResponse>(apiAdminKafka.get.topicDescription(name));
  }

  crearTopic(request: TopicRequest): Observable<TopicResponse> {
    return this.http.post<TopicResponse>(apiAdminKafka.post.topics, request);
  }

  eliminarTopic(name: string): Observable<void> {
    return this.http.delete<void>(apiAdminKafka.delete.topic(name));
  }

  listarConsumerGroups(): Observable<ConsumerGroupResponse[]> {
    return this.http.get<ConsumerGroupResponse[]>(apiAdminKafka.get.consumerGroups);
  }

  obtenerConsumerGroup(groupId: string): Observable<ConsumerGroupResponse> {
    return this.http.get<ConsumerGroupResponse>(apiAdminKafka.get.consumerGroup(groupId));
  }

  obtenerDescripcionConsumerGroup(groupId: string): Observable<ConsumerGroupDescriptionResponse> {
    return this.http.get<ConsumerGroupDescriptionResponse>(apiAdminKafka.get.consumerGroupDescription(groupId));
  }

  listarOffsetsConsumerGroup(groupId: string): Observable<ConsumerGroupOffsetResponse[]> {
    return this.http.get<ConsumerGroupOffsetResponse[]>(apiAdminKafka.get.consumerGroupOffsets(groupId));
  }

  eliminarConsumerGroup(groupId: string): Observable<void> {
    return this.http.delete<void>(apiAdminKafka.delete.consumerGroup(groupId));
  }

  describirCluster(): Observable<ClusterResponse> {
    return this.http.get<ClusterResponse>(apiAdminKafka.get.cluster);
  }
}
