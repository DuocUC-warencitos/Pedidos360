import { environment } from '@env/environment';

const base = `${environment.apiGatewayUrl}/v1/kafka/admin`;

export const apiAdminKafka =
{
    get:
    {
        topics: `${base}/topics`,
        topic: (name: string) => `${base}/topics/${encodeURIComponent(name)}`,
        topicDescription: (name: string) => `${base}/topics/${encodeURIComponent(name)}/description`,
        consumerGroups: `${base}/consumer-groups`,
        consumerGroup: (groupId: string) => `${base}/consumer-groups/${encodeURIComponent(groupId)}`,
        consumerGroupDescription: (groupId: string) => `${base}/consumer-groups/${encodeURIComponent(groupId)}/description`,
        consumerGroupOffsets: (groupId: string) => `${base}/consumer-groups/${encodeURIComponent(groupId)}/offsets`,
        cluster: `${base}/cluster`,
        brokers: `${base}/cluster/brokers`,
    },
    post:
    {
        topics: `${base}/topics`,
    },
    delete:
    {
        topic: (name: string) => `${base}/topics/${encodeURIComponent(name)}`,
        consumerGroup: (groupId: string) => `${base}/consumer-groups/${encodeURIComponent(groupId)}`,
    },
};
