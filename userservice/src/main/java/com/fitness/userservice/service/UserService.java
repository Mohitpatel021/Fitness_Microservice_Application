package com.fitness.userservice.service;

import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository repository;

    public UserResponse getUserProfile(String userId) {
        User user = repository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        UserResponse userResponse= new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setEmail(user.getEmail());
        userResponse.setPassword(user.getPassword());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setCreatedAt(user.getCreatedAt());
        userResponse.setUpdatedAt(user.getUpdatedAt());
        return userResponse;
    }

    public UserResponse register(@Valid RegisterRequest registerRequest) {
        if(repository.existsByEmail(registerRequest.getEmail())){
            User exisitngUser= repository.findByEmail(registerRequest.getEmail());
            UserResponse userResponse= new UserResponse();
            userResponse.setId(exisitngUser.getId());
            userResponse.setKeyclockId(exisitngUser.getKeyclockId());
            userResponse.setEmail(exisitngUser.getEmail());
            userResponse.setPassword(exisitngUser.getPassword());
            userResponse.setFirstName(exisitngUser.getFirstName());
            userResponse.setLastName(exisitngUser.getLastName());
            userResponse.setCreatedAt(exisitngUser.getCreatedAt());
            userResponse.setCreatedAt(exisitngUser.getCreatedAt());
            return userResponse;
        }
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword());
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user= repository.save(user);
        UserResponse userResponse= new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setEmail(user.getEmail());
        userResponse.setPassword(user.getPassword());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setCreatedAt(user.getCreatedAt());
        userResponse.setUpdatedAt(user.getUpdatedAt());
        userResponse.setKeyclockId(user.getKeyclockId());
        return userResponse;
    }

    public Boolean existsByUserId(String userId) {
        log.info("Checking if user with id {} exists", userId);
        return repository.existsByKeyclockId(userId);
    }
}
