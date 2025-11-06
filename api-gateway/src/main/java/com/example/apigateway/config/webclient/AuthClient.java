package com.example.apigateway.config.webclient;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthClient {

    private final WebClient webClient;

    @Value("${services.auth.base-url:lb://auth-service}")
    private String authBaseUrl;

    public Mono<JsonNode> validate(String token) {
        return webClient.get()
                .uri(authBaseUrl + "/auth/validate")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }
}
