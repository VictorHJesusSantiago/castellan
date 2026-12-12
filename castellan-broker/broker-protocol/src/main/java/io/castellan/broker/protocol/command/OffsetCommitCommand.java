package io.castellan.broker.protocol.command;

/** A consumer group's offset commit, sequenced through Raft so a committed offset survives a
 * leader failover (unlike group membership itself — see {@link BrokerCommand}'s docs). */
public record OffsetCommitCommand(
        String groupId,
        String topic,
        int partition,
        long offset
) implements BrokerCommand {

    public OffsetCommitCommand {
        if (groupId == null || groupId.isBlank() || groupId.length() > 249) {
            throw new IllegalArgumentException("groupId must contain 1-249 characters");
        }
        new io.castellan.broker.protocol.client.TopicPartition(topic, partition);
        if (offset < 0) {
            throw new IllegalArgumentException("offset must not be negative");
        }
    }
}
