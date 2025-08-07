package com.fitness.userservice.repository;

import com.fitness.userservice.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Boolean existsByEmail(@NotBlank(message = "Email is Required") @Email(message = "Invalid Email Address") String email);

    Boolean existsByKeyclockId(String userId);

    User findByEmail(@NotBlank(message = "Email is Required") @Email(message = "Invalid Email Address") String email);
}
