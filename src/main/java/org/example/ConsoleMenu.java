package org.example;

import org.example.dto.CustomerRequest;
import org.example.dto.CustomerResponse;
import org.example.entity.*;
import org.example.service.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class ConsoleMenu implements CommandLineRunner {

    private final CustomerService customerService;
    private final FoodService foodService;
    private final RestaurantService restaurantService;
    private final CartService cartService;
    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final PaymentService paymentService;
    private final DeliveryService deliveryService;

    public ConsoleMenu(CustomerService customerService,
                       FoodService foodService,
                       RestaurantService restaurantService,
                       CartService cartService,
                       OrderService orderService,
                       OrderItemService orderItemService,
                       PaymentService paymentService,
                       DeliveryService deliveryService) {
        this.customerService = customerService;
        this.foodService = foodService;
        this.restaurantService = restaurantService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.paymentService = paymentService;
        this.deliveryService = deliveryService;
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n================================");
            System.out.println("       FOOD DELIVERY SYSTEM");
            System.out.println("================================");
            System.out.println("1. Customer Management");
            System.out.println("2. Food Management");
            System.out.println("3. Restaurant Management");
            System.out.println("4. Cart Management");
            System.out.println("5. Order Management");
            System.out.println("6. Order Item Management");
            System.out.println("7. Payment Management");
            System.out.println("8. Delivery Management");
            System.out.println("0. Exit");

            int choice = readInt(sc, "Enter your choice: ");
            switch (choice) {
                case 1 -> customerMenu(sc);
                case 2 -> foodMenu(sc);
                case 3 -> restaurantMenu(sc);
                case 4 -> cartMenu(sc);
                case 5 -> orderMenu(sc);
                case 6 -> orderItemMenu(sc);
                case 7 -> paymentMenu(sc);
                case 8 -> deliveryMenu(sc);
                case 0 -> {
                    System.out.println("Thank you for using Food Delivery System!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // -------------------- CUSTOMER --------------------

    private void customerMenu(Scanner sc) {
        while (true) {
            menuHeader("CUSTOMER MANAGEMENT",
                    "1. Add Customer", "2. View All Customers",
                    "3. Search Customer By ID", "4. Update Customer",
                    "5. Delete Customer", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> addCustomer(sc);
                case 2 -> viewAllCustomers();
                case 3 -> searchCustomer(sc);
                case 4 -> updateCustomer(sc);
                case 5 -> deleteCustomer(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addCustomer(Scanner sc) {
        try {
            CustomerRequest request = new CustomerRequest();
            request.setName(readText(sc, "Name: "));
            request.setEmail(readText(sc, "Email: "));
            request.setPhone(readText(sc, "Phone: "));
            request.setPassword(readText(sc, "Password: "));
            request.setAddress(readText(sc, "Address: "));
            CustomerResponse saved = customerService.addCustomer(request);
            System.out.println("Customer registered. ID: " + saved.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllCustomers() {
        try {
            List<CustomerResponse> customers = customerService.getAllCustomers();
            if (customers.isEmpty()) {
                System.out.println("No customers found.");
                return;
            }
            customers.forEach(this::printCustomer);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchCustomer(Scanner sc) {
        try {
            printCustomer(customerService.getCustomerById(readLong(sc, "Customer ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateCustomer(Scanner sc) {
        try {
            Long id = readLong(sc, "Customer ID to update: ");
            CustomerResponse old = customerService.getCustomerById(id);
            CustomerRequest request = new CustomerRequest();

            request.setName(readOrKeep(sc, "Name", old.getName()));
            request.setEmail(readOrKeep(sc, "Email", old.getEmail()));
            request.setPhone(readOrKeep(sc, "Phone", old.getPhone()));
            String password = readText(sc, "New password (Enter to keep current): ");
            request.setPassword(password.isBlank() ? null : password);
            request.setAddress(readOrKeep(sc, "Address", old.getAddress()));

            printCustomer(customerService.updateCustomer(id, request));
            System.out.println("Customer updated successfully.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void deleteCustomer(Scanner sc) {
        try {
            Long id = readLong(sc, "Customer ID to delete: ");
            if (confirm(sc, "Delete customer " + id + "?")) {
                customerService.deleteCustomer(id);
                System.out.println("Customer deleted.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printCustomer(CustomerResponse c) {
        System.out.println("\nCustomer ID: " + c.getId()
                + "\nName: " + c.getName()
                + "\nEmail: " + c.getEmail()
                + "\nPhone: " + c.getPhone()
                + "\nAddress: " + c.getAddress());
    }

    // -------------------- FOOD --------------------

    private void foodMenu(Scanner sc) {
        while (true) {
            menuHeader("FOOD MANAGEMENT",
                    "1. Add Food", "2. View All Foods", "3. Search Food By ID",
                    "4. Update Food", "5. Delete Food", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> addFood(sc);
                case 2 -> viewAllFoods();
                case 3 -> searchFood(sc);
                case 4 -> updateFood(sc);
                case 5 -> deleteFood(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Food readFoodDetails(Scanner sc, Food old) {
        Food food = new Food();
        food.setName(readOrKeep(sc, "Food name", old == null ? null : old.getName()));
        food.setDescription(readOrKeep(sc, "Description", old == null ? null : old.getDescription()));
        food.setPrice(readDecimal(sc, "Price", old == null ? null : old.getPrice()));
        food.setCategory(readOrKeep(sc, "Category", old == null ? null : old.getCategory()));
        food.setImageUrl(readOrKeep(sc, "Image URL", old == null ? null : old.getImageUrl()));
        food.setAvailable(readBoolean(sc, "Available", old == null || old.isAvailable()));
        return food;
    }

    private void addFood(Scanner sc) {
        try {
            Food saved = foodService.addFood(readFoodDetails(sc, null));
            System.out.println("Food added. ID: " + saved.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllFoods() {
        try {
            List<Food> foods = foodService.getAllFoods();
            if (foods.isEmpty()) {
                System.out.println("No foods found.");
                return;
            }
            foods.forEach(this::printFood);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchFood(Scanner sc) {
        try {
            Food food = foodService.getFoodById(readLong(sc, "Food ID: "))
                    .orElseThrow(() -> new RuntimeException("Food not found."));
            printFood(food);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateFood(Scanner sc) {
        try {
            Long id = readLong(sc, "Food ID to update: ");
            Food old = foodService.getFoodById(id)
                    .orElseThrow(() -> new RuntimeException("Food not found."));
            Food updated = foodService.updateFood(id, readFoodDetails(sc, old));
            printFood(updated);
            System.out.println("Food updated.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void deleteFood(Scanner sc) {
        try {
            Long id = readLong(sc, "Food ID to delete: ");
            if (confirm(sc, "Delete food " + id + "?")) {
                foodService.deleteFood(id);
                System.out.println("Food deleted. If it is referenced by an order/cart, the database may reject deletion.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printFood(Food f) {
        System.out.println("\nFood ID: " + f.getId()
                + "\nName: " + f.getName()
                + "\nDescription: " + f.getDescription()
                + "\nPrice: " + f.getPrice()
                + "\nCategory: " + f.getCategory()
                + "\nImage URL: " + f.getImageUrl()
                + "\nAvailable: " + f.isAvailable());
    }

    // -------------------- RESTAURANT --------------------

    private void restaurantMenu(Scanner sc) {
        while (true) {
            menuHeader("RESTAURANT MANAGEMENT",
                    "1. Add Restaurant", "2. View All Restaurants",
                    "3. Search Restaurant By ID", "4. Update Restaurant",
                    "5. Delete Restaurant", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> addRestaurant(sc);
                case 2 -> viewAllRestaurants();
                case 3 -> searchRestaurant(sc);
                case 4 -> updateRestaurant(sc);
                case 5 -> deleteRestaurant(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Restaurant readRestaurantDetails(Scanner sc, Restaurant old) {
        Restaurant r = new Restaurant();
        r.setName(readOrKeep(sc, "Name", old == null ? null : old.getName()));
        r.setDescription(readOrKeep(sc, "Description", old == null ? null : old.getDescription()));
        r.setAddress(readOrKeep(sc, "Address", old == null ? null : old.getAddress()));
        r.setPhone(readOrKeep(sc, "Phone", old == null ? null : old.getPhone()));
        r.setEmail(readOrKeep(sc, "Email", old == null ? null : old.getEmail()));
        r.setCuisineType(readOrKeep(sc, "Cuisine type", old == null ? null : old.getCuisineType()));
        r.setOpeningTime(readTime(sc, "Opening time (HH:mm)", old == null ? null : old.getOpeningTime()));
        r.setClosingTime(readTime(sc, "Closing time (HH:mm)", old == null ? null : old.getClosingTime()));
        r.setActive(readBoolean(sc, "Active", old == null || old.isActive()));
        return r;
    }

    private void addRestaurant(Scanner sc) {
        try {
            Restaurant saved = restaurantService.addRestaurant(readRestaurantDetails(sc, null));
            System.out.println("Restaurant added. ID: " + saved.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllRestaurants() {
        try {
            List<Restaurant> list = restaurantService.getAllRestaurants();
            if (list.isEmpty()) {
                System.out.println("No restaurants found.");
                return;
            }
            list.forEach(this::printRestaurant);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchRestaurant(Scanner sc) {
        try {
            printRestaurant(restaurantService.getRestaurantById(readLong(sc, "Restaurant ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateRestaurant(Scanner sc) {
        try {
            Long id = readLong(sc, "Restaurant ID to update: ");
            Restaurant old = restaurantService.getRestaurantById(id);
            Restaurant updated = restaurantService.updateRestaurant(id, readRestaurantDetails(sc, old));
            printRestaurant(updated);
            System.out.println("Restaurant updated.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void deleteRestaurant(Scanner sc) {
        try {
            Long id = readLong(sc, "Restaurant ID to delete: ");
            if (confirm(sc, "Delete restaurant " + id + "?")) {
                restaurantService.deleteRestaurant(id);
                System.out.println("Restaurant deleted.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printRestaurant(Restaurant r) {
        System.out.println("\nRestaurant ID: " + r.getId()
                + "\nName: " + r.getName()
                + "\nDescription: " + r.getDescription()
                + "\nAddress: " + r.getAddress()
                + "\nPhone: " + r.getPhone()
                + "\nEmail: " + r.getEmail()
                + "\nCuisine: " + r.getCuisineType()
                + "\nOpening: " + r.getOpeningTime()
                + "\nClosing: " + r.getClosingTime()
                + "\nActive: " + r.isActive());
    }

    // -------------------- CART --------------------

    private void cartMenu(Scanner sc) {
        while (true) {
            menuHeader("CART MANAGEMENT",
                    "1. Create Cart", "2. Add Food To Cart", "3. View Cart",
                    "4. Update Item Quantity", "5. Remove Cart Item",
                    "6. Clear Cart", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> createCart(sc);
                case 2 -> addFoodToCart(sc);
                case 3 -> viewCart(sc);
                case 4 -> updateCartQuantity(sc);
                case 5 -> removeCartItem(sc);
                case 6 -> clearCart(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void createCart(Scanner sc) {
        try {
            Cart cart = cartService.createCart(readLong(sc, "Customer ID: "));
            System.out.println("Cart created. Cart ID: " + cart.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void addFoodToCart(Scanner sc) {
        try {
            CartItem item = cartService.addFoodToCart(
                    readLong(sc, "Customer ID: "),
                    readLong(sc, "Food ID: "),
                    readInt(sc, "Quantity: "));
            System.out.println("Food added to cart. Cart item ID: " + item.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewCart(Scanner sc) {
        try {
            Long customerId = readLong(sc, "Customer ID: ");
            List<CartItem> items = cartService.getCartItems(customerId);
            if (items.isEmpty()) {
                System.out.println("Cart is empty.");
                return;
            }
            for (CartItem item : items) {
                System.out.println("\nCart item ID: " + item.getId()
                        + "\nFood: " + item.getFood().getName()
                        + "\nUnit price: " + item.getFood().getPrice()
                        + "\nQuantity: " + item.getQuantity());
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateCartQuantity(Scanner sc) {
        try {
            CartItem item = cartService.updateQuantity(
                    readLong(sc, "Cart item ID: "),
                    readInt(sc, "New quantity: "));
            System.out.println("Quantity updated. Item ID: " + item.getId()
                    + ", quantity: " + item.getQuantity());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void removeCartItem(Scanner sc) {
        try {
            Long id = readLong(sc, "Cart item ID to remove: ");
            if (confirm(sc, "Remove cart item " + id + "?")) {
                cartService.removeCartItem(id);
                System.out.println("Cart item removed.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void clearCart(Scanner sc) {
        try {
            Long customerId = readLong(sc, "Customer ID: ");
            if (confirm(sc, "Clear this customer's cart?")) {
                cartService.clearCart(customerId);
                System.out.println("Cart cleared.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    // -------------------- ORDER --------------------

    private void orderMenu(Scanner sc) {
        while (true) {
            menuHeader("ORDER MANAGEMENT",
                    "1. Place Order", "2. View All Orders", "3. Search Order By ID",
                    "4. View Customer Orders", "5. Update Order Status",
                    "6. Cancel Order", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> placeOrder(sc);
                case 2 -> viewAllOrders();
                case 3 -> searchOrder(sc);
                case 4 -> viewCustomerOrders(sc);
                case 5 -> updateOrderStatus(sc);
                case 6 -> cancelOrder(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void placeOrder(Scanner sc) {
        try {
            Long customerId = readLong(sc, "Customer ID: ");
            BigDecimal amount = readDecimal(sc, "Order total amount", null);
            String address = readText(sc, "Delivery address: ");
            Order order = orderService.placeOrder(customerId, amount, address);
            System.out.println("Order placed. Order ID: " + order.getId()
                    + ", status: " + order.getOrderStatus());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            if (orders.isEmpty()) {
                System.out.println("No orders found.");
                return;
            }
            orders.forEach(this::printOrder);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchOrder(Scanner sc) {
        try {
            printOrder(orderService.getOrderById(readLong(sc, "Order ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewCustomerOrders(Scanner sc) {
        try {
            List<Order> orders = orderService.getOrdersByCustomer(readLong(sc, "Customer ID: "));
            if (orders.isEmpty()) {
                System.out.println("No orders found for this customer.");
                return;
            }
            orders.forEach(this::printOrder);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateOrderStatus(Scanner sc) {
        try {
            Long id = readLong(sc, "Order ID: ");
            String status = readText(sc, "New status (PENDING/CONFIRMED/PREPARING/SHIPPED/DELIVERED): ");
            printOrder(orderService.updateOrderStatus(id, status.toUpperCase()));
            System.out.println("Order status updated.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void cancelOrder(Scanner sc) {
        try {
            Long id = readLong(sc, "Order ID to cancel: ");
            if (confirm(sc, "Cancel order " + id + "?")) {
                orderService.cancelOrder(id);
                System.out.println("Order cancelled.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printOrder(Order o) {
        System.out.println("\nOrder ID: " + o.getId()
                + "\nCustomer ID: " + (o.getCustomer() == null ? null : o.getCustomer().getId())
                + "\nOrder date: " + o.getOrderDate()
                + "\nTotal: " + o.getTotalAmount()
                + "\nStatus: " + o.getOrderStatus()
                + "\nDelivery address: " + o.getDeliveryAddress());
    }

    // -------------------- ORDER ITEM --------------------

    private void orderItemMenu(Scanner sc) {
        while (true) {
            menuHeader("ORDER ITEM MANAGEMENT",
                    "1. Add Item To Order", "2. View Items In Order",
                    "3. Update Item Quantity", "4. Remove Order Item",
                    "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> addOrderItem(sc);
                case 2 -> viewOrderItems(sc);
                case 3 -> updateOrderItemQuantity(sc);
                case 4 -> removeOrderItem(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addOrderItem(Scanner sc) {
        try {
            OrderItem item = orderItemService.addItem(
                    readLong(sc, "Order ID: "),
                    readLong(sc, "Food ID: "),
                    readInt(sc, "Quantity: "));
            System.out.println("Order item added. Item ID: " + item.getId());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewOrderItems(Scanner sc) {
        try {
            List<OrderItem> items = orderItemService.getItemsByOrder(readLong(sc, "Order ID: "));
            if (items.isEmpty()) {
                System.out.println("No items found for this order.");
                return;
            }
            for (OrderItem item : items) {
                System.out.println("\nOrder item ID: " + item.getId()
                        + "\nFood: " + item.getFood().getName()
                        + "\nQuantity: " + item.getQuantity()
                        + "\nUnit price: " + item.getPrice()
                        + "\nSubtotal: " + item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateOrderItemQuantity(Scanner sc) {
        try {
            OrderItem item = orderItemService.updateQuantity(
                    readLong(sc, "Order item ID: "),
                    readInt(sc, "New quantity: "));
            System.out.println("Order item updated. ID: " + item.getId()
                    + ", quantity: " + item.getQuantity());
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void removeOrderItem(Scanner sc) {
        try {
            Long id = readLong(sc, "Order item ID to remove: ");
            if (confirm(sc, "Remove order item " + id + "?")) {
                orderItemService.removeItem(id);
                System.out.println("Order item removed.");
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    // -------------------- PAYMENT --------------------

    private void paymentMenu(Scanner sc) {
        while (true) {
            menuHeader("PAYMENT MANAGEMENT",
                    "1. Create Payment Record", "2. View All Payments",
                    "3. Search Payment By ID", "4. Search Payment By Order ID",
                    "5. Update Payment Status", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> createPayment(sc);
                case 2 -> viewAllPayments();
                case 3 -> searchPayment(sc);
                case 4 -> searchPaymentByOrder(sc);
                case 5 -> updatePaymentStatus(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void createPayment(Scanner sc) {
        try {
            Payment payment = paymentService.createPayment(
                    readLong(sc, "Order ID: "),
                    readText(sc, "Payment method (CASH/CARD/UPI): "),
                    readText(sc, "Transaction ID (enter NA if not available): "));
            printPayment(payment);
            System.out.println("Payment record created with PENDING status.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllPayments() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            if (payments.isEmpty()) {
                System.out.println("No payments found.");
                return;
            }
            payments.forEach(this::printPayment);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchPayment(Scanner sc) {
        try {
            printPayment(paymentService.getPaymentById(readLong(sc, "Payment ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchPaymentByOrder(Scanner sc) {
        try {
            printPayment(paymentService.getPaymentByOrderId(readLong(sc, "Order ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updatePaymentStatus(Scanner sc) {
        try {
            Long id = readLong(sc, "Payment ID: ");
            String status = readText(sc, "New status (PENDING/SUCCESS/FAILED/REFUNDED): ");
            printPayment(paymentService.updatePaymentStatus(id, status.toUpperCase()));
            System.out.println("Payment status updated. This only updates the record; it does not process a real payment.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printPayment(Payment p) {
        System.out.println("\nPayment ID: " + p.getId()
                + "\nOrder ID: " + (p.getOrder() == null ? null : p.getOrder().getId())
                + "\nAmount: " + p.getAmount()
                + "\nMethod: " + p.getPaymentMethod()
                + "\nStatus: " + p.getPaymentStatus()
                + "\nTransaction ID: " + p.getTransactionId()
                + "\nPayment date: " + p.getPaymentDate());
    }

    // -------------------- DELIVERY --------------------

    private void deliveryMenu(Scanner sc) {
        while (true) {
            menuHeader("DELIVERY MANAGEMENT",
                    "1. Assign Delivery", "2. View All Deliveries",
                    "3. Search Delivery By ID", "4. Search Delivery By Order ID",
                    "5. Update Delivery Status", "0. Back to Main Menu");
            switch (readInt(sc, "Enter your choice: ")) {
                case 1 -> assignDelivery(sc);
                case 2 -> viewAllDeliveries();
                case 3 -> searchDelivery(sc);
                case 4 -> searchDeliveryByOrder(sc);
                case 5 -> updateDeliveryStatus(sc);
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void assignDelivery(Scanner sc) {
        try {
            Delivery delivery = deliveryService.assignDelivery(
                    readLong(sc, "Order ID: "),
                    readText(sc, "Delivery person name: "));
            printDelivery(delivery);
            System.out.println("Delivery assigned.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void viewAllDeliveries() {
        try {
            List<Delivery> deliveries = deliveryService.getAllDeliveries();
            if (deliveries.isEmpty()) {
                System.out.println("No deliveries found.");
                return;
            }
            deliveries.forEach(this::printDelivery);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchDelivery(Scanner sc) {
        try {
            printDelivery(deliveryService.getDeliveryById(readLong(sc, "Delivery ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void searchDeliveryByOrder(Scanner sc) {
        try {
            printDelivery(deliveryService.getDeliveryByOrderId(readLong(sc, "Order ID: ")));
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateDeliveryStatus(Scanner sc) {
        try {
            Long id = readLong(sc, "Delivery ID: ");
            String status = readText(sc, "New status (ASSIGNED/PICKED_UP/IN_TRANSIT/DELIVERED): ");
            printDelivery(deliveryService.updateDeliveryStatus(id, status.toUpperCase()));
            System.out.println("Delivery status updated.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void printDelivery(Delivery d) {
        System.out.println("\nDelivery ID: " + d.getId()
                + "\nOrder ID: " + (d.getOrder() == null ? null : d.getOrder().getId())
                + "\nAddress: " + d.getDeliveryAddress()
                + "\nDelivery person: " + d.getDeliveryPerson()
                + "\nStatus: " + d.getDeliveryStatus()
                + "\nAssigned at: " + d.getAssignedAt()
                + "\nDelivered at: " + d.getDeliveredAt());
    }

    // -------------------- COMMON INPUT / DISPLAY HELPERS --------------------

    private void menuHeader(String title, String... options) {
        System.out.println("\n===== " + title + " =====");
        for (String option : options) {
            System.out.println(option);
        }
    }

    private String readText(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int readInt(Scanner sc, String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(sc, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private long readLong(Scanner sc, String prompt) {
        while (true) {
            try {
                return Long.parseLong(readText(sc, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid ID.");
            }
        }
    }

    private BigDecimal readDecimal(Scanner sc, String prompt, BigDecimal current) {
        while (true) {
            String value = readText(sc, prompt + (current == null ? ": " : " [" + current + ", Enter to keep]: "));
            if (value.isBlank() && current != null) {
                return current;
            }
            try {
                BigDecimal number = new BigDecimal(value);
                if (number.signum() < 0) {
                    System.out.println("Value cannot be negative.");
                    continue;
                }
                return number;
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid decimal number.");
            }
        }
    }

    private String readOrKeep(Scanner sc, String field, String current) {
        String value = readText(sc, field + (current == null ? ": " : " [" + current + ", Enter to keep]: "));
        return value.isBlank() && current != null ? current : value;
    }

    private boolean readBoolean(Scanner sc, String field, boolean current) {
        while (true) {
            String value = readText(sc, field + " (yes/no) [" + (current ? "yes" : "no") + "]: ");
            if (value.isBlank()) return current;
            if (value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y") || value.equalsIgnoreCase("true")) return true;
            if (value.equalsIgnoreCase("no") || value.equalsIgnoreCase("n") || value.equalsIgnoreCase("false")) return false;
            System.out.println("Enter yes or no.");
        }
    }

    private LocalTime readTime(Scanner sc, String field, LocalTime current) {
        while (true) {
            String value = readText(sc, field + (current == null ? ": " : " [" + current + ", Enter to keep]: "));
            if (value.isBlank() && current != null) return current;
            try {
                return LocalTime.parse(value);
            } catch (RuntimeException e) {
                System.out.println("Use 24-hour HH:mm format, for example 09:30 or 18:45.");
            }
        }
    }

    private boolean confirm(Scanner sc, String message) {
        String answer = readText(sc, message + " (yes/no): ");
        return answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y");
    }

    private void showError(RuntimeException e) {
        System.out.println("Operation failed: " + e.getMessage());
    }
}
