
package org.example.controller;

import org.example.entity.Delivery;
import org.example.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // Assign delivery to an order
    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Delivery assignDelivery(
            @PathVariable Long orderId,
            @RequestParam String deliveryPerson) {

        return deliveryService.assignDelivery(
                orderId, deliveryPerson);
    }

    // Get all deliveries
    @GetMapping
    public List<Delivery> getAllDeliveries() {
        return deliveryService.getAllDeliveries();
    }

    // Get delivery by ID
    @GetMapping("/{id}")
    public Delivery getDeliveryById(@PathVariable Long id) {
        return deliveryService.getDeliveryById(id);
    }

    // Get delivery by order ID
    @GetMapping("/order/{orderId}")
    public Delivery getDeliveryByOrderId(
            @PathVariable Long orderId) {

        return deliveryService.getDeliveryByOrderId(orderId);
    }

    // Update delivery status
    @PutMapping("/{id}/status")
    public Delivery updateDeliveryStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return deliveryService.updateDeliveryStatus(id, status);
    }
}
