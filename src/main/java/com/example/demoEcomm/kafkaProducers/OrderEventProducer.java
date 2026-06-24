package com.example.demoEcomm.kafkaProducers;

import com.example.demoEcomm.entities.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendOrderPlaced(Order order) {

        kafkaTemplate.send(
                "order-events",
                "ORDER_PLACED:" + order.getId());
    }

    public void sendOrderShipped(Order order) {

        kafkaTemplate.send(
                "order-events",
                "ORDER_SHIPPED:" + order.getId());
    }
}