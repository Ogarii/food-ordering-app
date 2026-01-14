package com.example.foodorderingapp.repository;

import com.example.foodorderingapp.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findByEmail(String email);
    Optional<Restaurant> findByName(String name);
    Optional<Restaurant> findByEmailAndPassword(String email, String password);

}