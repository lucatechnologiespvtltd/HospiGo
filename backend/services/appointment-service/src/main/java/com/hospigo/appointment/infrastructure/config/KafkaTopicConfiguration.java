package com.hospigo.appointment.infrastructure.config;

import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {
    private final int partitions;
    private final int replicas;
    private final String minInsyncReplicas;

    public KafkaTopicConfiguration(
            @Value("${hospigo.kafka.topic-partitions:12}") int partitions,
            @Value("${hospigo.kafka.topic-replicas:1}") int replicas,
            @Value("${hospigo.kafka.min-insync-replicas:1}") String minInsyncReplicas
    ) {
        this.partitions = partitions;
        this.replicas = replicas;
        this.minInsyncReplicas = minInsyncReplicas;
    }

    @Bean
    public NewTopic appointmentBookedTopic() {
        return topic("appointment.booked.v1");
    }

    @Bean
    public NewTopic appointmentBookedRetryTopic() {
        return topic("appointment.booked.v1.retry");
    }

    @Bean
    public NewTopic appointmentBookedDlqTopic() {
        return topic("appointment.booked.v1.dlq");
    }

    @Bean
    public NewTopic appointmentCancelledTopic() {
        return topic("appointment.cancelled.v1");
    }

    @Bean
    public NewTopic appointmentCancelledRetryTopic() {
        return topic("appointment.cancelled.v1.retry");
    }

    @Bean
    public NewTopic appointmentCancelledDlqTopic() {
        return topic("appointment.cancelled.v1.dlq");
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name)
                .partitions(partitions)
                .replicas(replicas)
                .configs(Map.of(
                        "cleanup.policy", "delete",
                        "retention.ms", "604800000",
                        "min.insync.replicas", minInsyncReplicas
                ))
                .build();
    }
}
