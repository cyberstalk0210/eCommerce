package com.example.ecommerceordermanagementsystem.repository;

import com.example.ecommerceordermanagementsystem.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String username);
}
