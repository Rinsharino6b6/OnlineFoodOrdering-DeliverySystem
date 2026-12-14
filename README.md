# Online Food Delivery System

## Project Overview
The Online Food Delivery System is a Java-based backend application developed using Spring Boot, Spring Data JPA, Hibernate, and MySQL.

It provides REST APIs and a console-based menu to manage food delivery operations, including customers, restaurants, food items, carts, orders, payments, and deliveries.

## Technologies Used
- Java 22
- Spring Boot 3.5.7
- Spring Data JPA
- Hibernate
- MySQL 8.0
- Maven
- IntelliJ IDEA
- Postman (API testing)

## Modules

1. **Customer Management** – Add, view, update, and delete customers.
2. **Restaurant Management** – Manage restaurant information.
3. **Food Management** – Add, view, search, update, and delete food items.
4. **Cart Management** – Manage cart items and quantities.
5. **Order Management** – Place orders and manage order status.
6. **Order Item Management** – Manage food items associated with orders.
7. **Payment Management** – Record payments and update payment status.
8. **Delivery Management** – Assign deliveries and update delivery status.

## Database
Database: `food_delivery_db`

The application uses MySQL with Hibernate/JPA for database operations.

## How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/Rinsharino6b6/OnlineFoodOrdering-DeliverySystem.git
   ```

2. Open the project in IntelliJ IDEA.

3. Configure your MySQL database credentials in `application.properties`.

4. Create the database:
   ```sql
   CREATE DATABASE food_delivery_db;
   ```

5. Run the `Main.java` application.

6. Use the console menu to access the different management modules.

## Project Status
Completed Backend development and console-based management operations.

## Author
Rinsha K. A