
package org.example.service;

import org.example.entity.Food;
import org.example.repository.FoodRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FoodService {

    private final FoodRepository foodRepository;

    // Constructor Injection
    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    // Add new food
    public Food addFood(Food food) {
        return foodRepository.save(food);
    }

    // Get all food items
    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    // Get food by ID
    public Optional<Food> getFoodById(Long id) {
        return foodRepository.findById(id);
    }

    // Update food
    public Food updateFood(Long id, Food updatedFood) {

        Food existingFood = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found with ID: " + id));

        existingFood.setName(updatedFood.getName());
        existingFood.setDescription(updatedFood.getDescription());
        existingFood.setPrice(updatedFood.getPrice());
        existingFood.setCategory(updatedFood.getCategory());
        existingFood.setImageUrl(updatedFood.getImageUrl());
        existingFood.setAvailable(updatedFood.isAvailable());

        return foodRepository.save(existingFood);
    }

    // Delete food
    public void deleteFood(Long id) {
        foodRepository.deleteById(id);
    }
}
