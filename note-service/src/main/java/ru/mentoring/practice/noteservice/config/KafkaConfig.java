package ru.mentoring.practice.noteservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic noteEventsTopic() {
        return TopicBuilder.name("note-events")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic noteEventsDltTopic() {
        return TopicBuilder.name("note-events.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, NoteEvent> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        record.topic() + ".DLT",
                                        record.partition()
                                )
                );

        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 1L));
    }
}