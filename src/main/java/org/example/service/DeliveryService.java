
package org.example.service;

import org.example.entity.Delivery;
import org.example.entity.Order;
import org.example.repository.DeliveryRepository;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            OrderRepository orderRepository) {

        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
    }

    // Assign delivery to an order
    public Delivery assignDelivery(
            Long orderId,
            String deliveryPerson) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (deliveryRepository.existsByOrderId(orderId)) {
            throw new RuntimeException(
                    "Delivery already assigned to this order");
        }

        Delivery delivery = new Delivery();

        delivery.setOrder(order);
        delivery.setDeliveryAddress(order.getDeliveryAddress());
        delivery.setDeliveryPerson(deliveryPerson);
        delivery.setDeliveryStatus("ASSIGNED");
        delivery.setAssignedAt(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    // Get all deliveries
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    // Get delivery by ID
    public Delivery getDeliveryById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Delivery not found"));
    }

    // Get delivery by order ID
    public Delivery getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Delivery not found"));
    }

    // Update delivery status
    public Delivery updateDeliveryStatus(Long id, String status) {

        Delivery delivery = getDeliveryById(id);

        delivery.setDeliveryStatus(status);

        if ("DELIVERED".equalsIgnoreCase(status)) {
            delivery.setDeliveredAt(LocalDateTime.now());
        }

        return deliveryRepository.save(delivery);
    }
}
