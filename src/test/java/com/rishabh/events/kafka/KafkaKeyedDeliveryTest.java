package com.rishabh.events.kafka;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EmbeddedKafka(
        partitions = 3,
        topics = {"orders"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class KafkaKeyedDeliveryTest {
    @Autowired KafkaOrderPublisher publisher;
    @Autowired EmbeddedKafkaBroker broker;

    @Test
    void sameKeyUsesOneKafkaPartitionAndConsumerReceivesOrderedRecords() throws Exception {
        publisher.publish("orders", "order-42", "first").get();
        publisher.publish("orders", "order-42", "second").get();

        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "keyed-delivery-test");
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                properties, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            consumer.subscribe(List.of("orders"));
            List<ConsumerRecord<String, String>> delivered = new ArrayList<>();
            for (int attempt = 0; attempt < 10 && delivered.size() < 2; attempt++) {
                ConsumerRecords<String, String> polled = consumer.poll(Duration.ofSeconds(1));
                polled.forEach(delivered::add);
            }
            assertEquals(2, delivered.size());
            assertEquals("first", delivered.get(0).value());
            assertEquals("second", delivered.get(1).value());
            assertEquals(delivered.get(0).partition(), delivered.get(1).partition());
            assertTrue(delivered.get(0).offset() < delivered.get(1).offset());
        }
    }
}
