package com.example.foodorderingapp.repository;

import com.example.foodorderingapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndPassword(String email, String password);

    boolean existsByEmail(String email);

    default boolean existsByEmailTrimmed(String email) {
        return existsByEmail(email == null ? null : email.trim());
    }
}