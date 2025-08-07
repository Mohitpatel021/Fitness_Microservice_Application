package com.fitness.gateway;

import com.fitness.gateway.service.RegisterRequest;
import com.fitness.gateway.service.UserService;
import com.nimbusds.jwt.JWTClaimNames;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeyclockUserSyncFilter implements WebFilter {

    private final UserService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (userId != null && token != null) {
            return userService.validateUser(userId)
                    .flatMap(valid -> {
                        if (!valid) {
                            RegisterRequest request=getUserDetails(token);
                            if(request!=null){
                                return userService.registerUser(request).then(Mono.empty());
                            }else{
                                return Mono.empty();
                            }
                        } else {
                            log.info("User with id {} is valid", userId);
                            return Mono.empty();
                        }
                    }).then(Mono.defer(() -> {
                        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                                .header("X-User-ID", userId)
                                .build();
                        return chain.filter(exchange.mutate().request(mutatedRequest).build());
                    }));
        } else {
            return chain.filter(exchange);
        }

    }

    private RegisterRequest getUserDetails(String token) {
        try{
           String tokenWithoutBearer=token.replace("Bearer ","");
            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);

            JWTClaimsSet claimNames=signedJWT.getJWTClaimsSet();
            RegisterRequest registerRequest=new RegisterRequest();
            registerRequest.setEmail(claimNames.getStringClaim("email"));
            registerRequest.setPassword("dummy@123123");
            registerRequest.setKeyclockId(claimNames.getStringClaim("sub"));
            registerRequest.setFirstName(claimNames.getStringClaim("given_name"));
            registerRequest.setLastName(claimNames.getStringClaim("family_name"));
            return registerRequest;
        }catch(Exception e){
            e.printStackTrace();;
            return null;
        }
    }
}

