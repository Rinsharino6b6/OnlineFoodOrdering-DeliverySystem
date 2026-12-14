
package org.example.service;

import org.example.entity.Restaurant;
import org.example.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public Restaurant addRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found: " + id));
    }

    public Restaurant updateRestaurant(Long id, Restaurant updatedRestaurant) {

        Restaurant existing = getRestaurantById(id);

        existing.setName(updatedRestaurant.getName());
        existing.setDescription(updatedRestaurant.getDescription());
        existing.setAddress(updatedRestaurant.getAddress());
        existing.setPhone(updatedRestaurant.getPhone());
        existing.setEmail(updatedRestaurant.getEmail());
        existing.setCuisineType(updatedRestaurant.getCuisineType());
        existing.setOpeningTime(updatedRestaurant.getOpeningTime());
        existing.setClosingTime(updatedRestaurant.getClosingTime());
        existing.setActive(updatedRestaurant.isActive());

        return restaurantRepository.save(existing);
    }

    public void deleteRestaurant(Long id) {
        restaurantRepository.deleteById(id);
    }
}
