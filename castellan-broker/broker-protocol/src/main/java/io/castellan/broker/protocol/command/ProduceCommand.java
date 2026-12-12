package io.castellan.broker.protocol.command;

/** A produced record, sequenced through Raft so every node's {@code PartitionLog} appends it (and
 * assigns it the same offset) in the exact same order. {@code producerId == -1} means the
 * producer isn't requesting idempotence; otherwise {@code (producerId, sequence)} is this
 * partition's dedup key — see {@code broker-server}'s {@code ProducerSequenceTable}, applied at
 * the point every node's {@code ApplyListener} handles this command, not before, since dedup must
 * itself be linearized the same way the append is. */
public record ProduceCommand(
        String topic,
        int partition,
        long producerId,
        long sequence,
        byte[] key,
        byte[] value
) implements BrokerCommand {

    public ProduceCommand {
        new io.castellan.broker.protocol.client.TopicPartition(topic, partition);
        if ((key != null && key.length > 3 * 1024 * 1024)
                || (value != null && value.length > 3 * 1024 * 1024)) {
            throw new IllegalArgumentException("record key and value must each be at most 3 MiB");
        }
        if (producerId < -1 || (producerId >= 0 && sequence < 0)) {
            throw new IllegalArgumentException("invalid idempotent producer identity or sequence");
        }
    }
}
