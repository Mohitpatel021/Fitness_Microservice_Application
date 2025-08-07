package com.fitness.gateway.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserService {
    private final WebClient userWebClientService;

    public Mono<Boolean> validateUser(String userId) {
        return userWebClientService.get().uri("/api/users/{userId}/validate", userId).retrieve().bodyToMono(Boolean.class).onErrorResume(WebClientResponseException.class, e -> {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Mono.error(new RuntimeException("User not Found " + userId));
            } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                return Mono.error(new RuntimeException("Invalid Request " + userId));
            }
            return Mono.error(new RuntimeException("Unexpected Error " + userId));
        });
    }

    public Mono<UserResponse> registerUser(RegisterRequest request) {
        return userWebClientService.post().uri("/api/users/register").bodyValue(request).retrieve().bodyToMono(UserResponse.class).onErrorResume(WebClientResponseException.class, e -> {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                return Mono.error(new RuntimeException("Bad Request" + e.getMessage()));
            } else if (e.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                return Mono.error(new RuntimeException("Internal Server Error " + e.getMessage()));
            }
            return Mono.error(new RuntimeException("Unexpected Error " + e.getMessage()));
        });
    }
}
