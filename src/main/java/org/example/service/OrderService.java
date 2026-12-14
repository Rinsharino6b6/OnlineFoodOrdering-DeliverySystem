
package org.example.service;

import org.example.entity.Customer;
import org.example.entity.Order;
import org.example.repository.CustomerRepository;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    // Place a new order
    public Order placeOrder(Long customerId,
                            BigDecimal totalAmount,
                            String deliveryAddress) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Order amount must be greater than zero");
        }

        Order order = new Order();

        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setOrderStatus("PENDING");
        order.setDeliveryAddress(deliveryAddress);

        return orderRepository.save(order);
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    // Get orders by customer
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    // Update order status
    public Order updateOrderStatus(Long id, String status) {

        Order order = getOrderById(id);

        order.setOrderStatus(status);

        return orderRepository.save(order);
    }

    // Cancel order
    public void cancelOrder(Long id) {

        Order order = getOrderById(id);

        order.setOrderStatus("CANCELLED");

        orderRepository.save(order);
    }
}
