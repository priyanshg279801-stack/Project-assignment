package com.example.demoEcomm.kafkaConsumers;


import com.example.demoEcomm.events.OrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order-events",
            groupId = "ecommerce-group"
    )
    public void consume(OrderEvent event) {

        log.info(
                "Received Event -> OrderId: {}, EventType: {}",
                event.getOrderId(),
                event.getEventType()
        );

        switch (event.getEventType()) {

            case "ORDER_PLACED":
                handleOrderPlaced(event);
                break;

            case "ORDER_SHIPPED":
                handleOrderShipped(event);
                break;

            default:
                log.warn(
                        "Unknown Event Type: {}",
                        event.getEventType()
                );
        }
    }

    private void handleOrderPlaced(OrderEvent event) {

        log.info(
                "Processing ORDER_PLACED for Order {}",
                event.getOrderId()
        );

        // Example:
        // Send Email
        // Generate Invoice
        // Update Analytics
        // Audit Logging
    }

    private void handleOrderShipped(OrderEvent event) {

        log.info(
                "Processing ORDER_SHIPPED for Order {}",
                event.getOrderId()
        );

        // Example:
        // Notify Customer
        // Update Shipment Tracking
    }
}
