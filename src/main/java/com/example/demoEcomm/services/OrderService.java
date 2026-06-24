package com.example.demoEcomm.services;

import com.example.demoEcomm.entities.Customer;
import com.example.demoEcomm.entities.Product;
import com.example.demoEcomm.kafkaProducers.OrderEventProducer;
import com.example.demoEcomm.repositories.CustomerRepository;
import com.example.demoEcomm.repositories.OrderRepository;
import com.example.demoEcomm.repositories.ProductRepository;
import com.example.demoEcomm.status.OrderStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderEventProducer orderEventProducer;

    public Order createOrder(OrderRequest request) {

        Customer customer = customerRepository.findById(
                        request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));

        List<OrderItem> orderItems = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findById(
                            itemRequest.getProductId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found"));

            if (product.getQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientInventoryException(
                        "Insufficient inventory for product : "
                                + product.getName());
            }

            // Inventory Update
            product.setQuantity(
                    product.getQuantity()
                            - itemRequest.getQuantity());

            productRepository.save(product);

            OrderItem item = new OrderItem();

            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setPrice(product.getPrice());

            orderItems.add(item);

            totalAmount = totalAmount.add(
                    product.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            itemRequest.getQuantity())));
        }

        Order order = new Order();

        order.setCustomer(customer);
        order.setItems(orderItems);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        orderEventProducer.publishOrderPlaced(savedOrder);

        return savedOrder;
    }

    public Order confirmOrder(Long orderId) {

        Order order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(
                    "Only CREATED orders can be CONFIRMED");
        }

        order.setStatus(OrderStatus.CONFIRMED);

        return orderRepository.save(order);
    }

    public Order shipOrder(Long orderId) {

        Order order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStateException(
                    "Only CONFIRMED orders can be SHIPPED");
        }

        order.setStatus(OrderStatus.SHIPPED);

        Order savedOrder = orderRepository.save(order);

        orderEventProducer.publishOrderShipped(savedOrder);

        return savedOrder;
    }

    public Order deliverOrder(Long orderId) {

        Order order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException(
                    "Only SHIPPED orders can be DELIVERED");
        }

        order.setStatus(OrderStatus.DELIVERED);

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"));
    }

    @Transactional(readOnly = true)
    public Page<Order> getAllOrders(Pageable pageable) {

        return orderRepository.findAll(pageable);
    }

    public void cancelOrder(Long orderId) {

        Order order = getOrder(orderId);

        if (order.getStatus() == OrderStatus.SHIPPED ||
                order.getStatus() == OrderStatus.DELIVERED) {

            throw new InvalidOrderStateException(
                    "Order cannot be cancelled");
        }

        // Restore inventory
        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            product.setQuantity(
                    product.getQuantity()
                            + item.getQuantity());

            productRepository.save(product);
        }

        orderRepository.delete(order);
    }
}
