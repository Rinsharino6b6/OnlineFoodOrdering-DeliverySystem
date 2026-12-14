
package org.example.service;

import org.example.entity.Order;
import org.example.entity.Payment;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // Create a payment record
    public Payment createPayment(
            Long orderId,
            String paymentMethod,
            String transactionId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new RuntimeException(
                    "Payment already exists for this order");
        }

        if (order.getTotalAmount() == null ||
                order.getTotalAmount().signum() <= 0) {
            throw new RuntimeException("Invalid order amount");
        }

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("PENDING");
        payment.setTransactionId(transactionId);
        payment.setPaymentDate(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    // Get payment by order ID
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    // Update payment status
    public Payment updatePaymentStatus(Long id, String status) {

        Payment payment = getPaymentById(id);

        payment.setPaymentStatus(status);

        return paymentRepository.save(payment);
    }
}
