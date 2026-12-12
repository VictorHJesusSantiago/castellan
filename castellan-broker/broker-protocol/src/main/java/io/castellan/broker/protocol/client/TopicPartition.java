package io.castellan.broker.protocol.client;

/** One partition of one topic — the unit consumer-group assignment is expressed in terms of. */
public record TopicPartition(String topic, int partition) {

    public TopicPartition {
        requireValidTopic(topic);
        if (partition < 0) {
            throw new IllegalArgumentException("partition must not be negative");
        }
    }

    public static void requireValidTopic(String topic) {
        if (topic == null || !topic.matches("[A-Za-z0-9._-]{1,249}")
                || topic.equals(".") || topic.equals("..")) {
            throw new IllegalArgumentException("topic must be 1-249 safe ASCII characters");
        }
    }
}
