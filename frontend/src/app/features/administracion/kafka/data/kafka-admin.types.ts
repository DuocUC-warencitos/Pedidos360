export interface TopicResponse {
  name: string;
  partitions: number;
  replicationFactor: number;
}

export interface PartitionResponse {
  partition: number;
  leader: number;
  replicas: number[];
  isr: number[];
}

export interface TopicDescriptionResponse {
  topic: TopicResponse;
  internal: boolean;
  partitions: PartitionResponse[];
}

export interface ConsumerGroupResponse {
  groupId: string;
  state: string;
}

export interface GroupMemberResponse {
  memberId: string;
  clientId: string;
  clientHost: string;
}

export interface ConsumerGroupDescriptionResponse {
  consumerGroup: ConsumerGroupResponse;
  coordinator: string;
  members: GroupMemberResponse[];
}

export interface ConsumerGroupOffsetResponse {
  topic: string;
  partition: number;
  offset: number;
  metadata: string;
}

export interface BrokerResponse {
  id: number;
  host: string;
  port: number;
  rack: string | null;
}

export interface ClusterResponse {
  id: string;
  controller: string;
  brokers: BrokerResponse[];
}

export interface TopicRequest {
  name: string;
  partitions: number;
  replicationFactor: number;
}
