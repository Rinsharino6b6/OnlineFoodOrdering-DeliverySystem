
package org.example.controller;

import org.example.entity.OrderItem;
import org.example.service.OrderItemService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    // Add food to an order
    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItem addItem(
            @PathVariable Long orderId,
            @RequestParam Long foodId,
            @RequestParam Integer quantity) {

        return orderItemService.addItem(orderId, foodId, quantity);
    }

    // Get all items in an order
    @GetMapping("/order/{orderId}")
    public List<OrderItem> getItemsByOrder(
            @PathVariable Long orderId) {

        return orderItemService.getItemsByOrder(orderId);
    }

    // Update item quantity
    @PutMapping("/{itemId}")
    public OrderItem updateQuantity(
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {

        return orderItemService.updateQuantity(itemId, quantity);
    }

    // Remove an item
    @DeleteMapping("/{itemId}")
    public String removeItem(@PathVariable Long itemId) {

        orderItemService.removeItem(itemId);

        return "Order item removed successfully";
    }
}
