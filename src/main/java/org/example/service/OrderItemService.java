
package org.example.service;

import org.example.entity.Food;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.repository.FoodRepository;
import org.example.repository.OrderItemRepository;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final FoodRepository foodRepository;

    public OrderItemService(
            OrderItemRepository orderItemRepository,
            OrderRepository orderRepository,
            FoodRepository foodRepository) {

        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.foodRepository = foodRepository;
    }

    // Add food to an order
    @Transactional
    public OrderItem addItem(Long orderId, Long foodId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() ->
                        new RuntimeException("Food not found"));

        if (!food.isAvailable()) {
            throw new RuntimeException("Food is not available");
        }

        OrderItem item = new OrderItem();

        item.setOrder(order);
        item.setFood(food);
        item.setQuantity(quantity);
        item.setPrice(food.getPrice());

        OrderItem savedItem = orderItemRepository.save(item);

        updateOrderTotal(order);

        return savedItem;
    }

    // Get all items in an order
    public List<OrderItem> getItemsByOrder(Long orderId) {

        return orderItemRepository.findByOrderId(orderId);
    }

    // Update item quantity
    @Transactional
    public OrderItem updateQuantity(Long itemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new RuntimeException("Order item not found"));

        item.setQuantity(quantity);

        OrderItem updatedItem = orderItemRepository.save(item);

        updateOrderTotal(item.getOrder());

        return updatedItem;
    }

    // Remove an item from an order
    @Transactional
    public void removeItem(Long itemId) {

        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new RuntimeException("Order item not found"));

        Order order = item.getOrder();

        orderItemRepository.delete(item);

        updateOrderTotal(order);
    }

    // Calculate and update order total
    private void updateOrderTotal(Order order) {

        List<OrderItem> items =
                orderItemRepository.findByOrderId(order.getId());

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {

            BigDecimal subtotal = item.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity()));

            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        orderRepository.save(order);
    }
}
