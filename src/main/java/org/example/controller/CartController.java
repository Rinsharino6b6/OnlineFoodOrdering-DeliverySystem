
package org.example.controller;

import org.example.entity.Cart;
import org.example.entity.CartItem;
import org.example.service.CartService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Create cart
    @PostMapping("/{customerId}")
    public ResponseEntity<Cart> createCart(@PathVariable Long customerId) {
        return new ResponseEntity<>(
                cartService.createCart(customerId),
                HttpStatus.CREATED
        );
    }

    // Add food to cart
    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartItem> addFoodToCart(
            @PathVariable Long customerId,
            @RequestParam Long foodId,
            @RequestParam Integer quantity) {

        return new ResponseEntity<>(
                cartService.addFoodToCart(customerId, foodId, quantity),
                HttpStatus.CREATED
        );
    }

    // View cart
    @GetMapping("/{customerId}/items")
    public ResponseEntity<List<CartItem>> getCartItems(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                cartService.getCartItems(customerId)
        );
    }

    // Update quantity
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartItem> updateQuantity(
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                cartService.updateQuantity(itemId, quantity)
        );
    }

    // Remove one item
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeCartItem(
            @PathVariable Long itemId) {

        cartService.removeCartItem(itemId);

        return ResponseEntity.noContent().build();
    }

    // Clear cart
    @DeleteMapping("/{customerId}/items")
    public ResponseEntity<Void> clearCart(
            @PathVariable Long customerId) {

        cartService.clearCart(customerId);

        return ResponseEntity.noContent().build();
    }
}
