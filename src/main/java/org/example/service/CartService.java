
package org.example.service;

import org.example.entity.Cart;
import org.example.entity.CartItem;
import org.example.entity.Customer;
import org.example.entity.Food;

import org.example.repository.CartRepository;
import org.example.repository.CartItemRepository;
import org.example.repository.CustomerRepository;
import org.example.repository.FoodRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final FoodRepository foodRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            CustomerRepository customerRepository,
            FoodRepository foodRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.foodRepository = foodRepository;
    }

    // Create cart for a customer
    public Cart createCart(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (cartRepository.findByCustomerId(customerId).isPresent()) {
            throw new RuntimeException("Customer already has a cart");
        }

        Cart cart = new Cart();
        cart.setCustomer(customer);

        return cartRepository.save(cart);
    }

    // Add food to cart
    @Transactional
    public CartItem addFoodToCart(Long customerId, Long foodId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() ->
                        new RuntimeException("Food not found"));

        if (!food.isAvailable()) {
            throw new RuntimeException("Food is currently unavailable");
        }

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        for (CartItem item : items) {
            if (item.getFood().getId().equals(foodId)) {
                item.setQuantity(item.getQuantity() + quantity);
                return cartItemRepository.save(item);
            }
        }

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setFood(food);
        cartItem.setQuantity(quantity);

        return cartItemRepository.save(cartItem);
    }

    // View cart items
    public List<CartItem> getCartItems(Long customerId) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        return cartItemRepository.findByCartId(cart.getId());
    }

    // Update quantity
    @Transactional
    public CartItem updateQuantity(Long itemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        item.setQuantity(quantity);

        return cartItemRepository.save(item);
    }

    // Remove one item
    public void removeCartItem(Long itemId) {

        if (!cartItemRepository.existsById(itemId)) {
            throw new RuntimeException("Cart item not found");
        }

        cartItemRepository.deleteById(itemId);
    }

    // Clear cart
    @Transactional
    public void clearCart(Long customerId) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        cartItemRepository.deleteAll(items);
    }
}
