package com.example.apigateway.config.filter;

import com.example.apigateway.config.webclient.AuthClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Locale;


@Component
@Slf4j
public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {

    private final AuthClient authClient; // auth-service 호출용

    public AuthFilter(AuthClient authClient) {
        super(Config.class);
        this.authClient = authClient;
    }


    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // 1) 로그인 체크 스킵 경로
            if (!config.isAuthRequired()) {
                return chain.filter(exchange);
            }

            // 2) 토큰 추출
            String token = extractBearer(exchange);
            if (!StringUtils.hasText(token)) {
                return reject(exchange, HttpStatus.UNAUTHORIZED, "Missing token");
            }

            // 3) 토큰 검증
            return authClient.validate(token)
                    .flatMap(json -> {
                        boolean success = json.path("success").asBoolean(false);
                        if (!success) {
                            return reject(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized");
                        }

                        String userId   = json.get("userId").asText();
                        String userName = json.get("userName").asText();
                        String userRole     = json.get("role").asText();

                        // requiredRole 설정 시 권한 체크
                        if (StringUtils.hasText(config.getRequiredRole())) {
                            String r = config.getRequiredRole().trim().toUpperCase(Locale.ROOT);
                            String u = userRole.trim().toUpperCase(Locale.ROOT);

                            if (!r.equals(u)) {
                                return reject(exchange, HttpStatus.FORBIDDEN, "Forbidden");
                            }
                        }

                        // 다운스트림에 안전하게 헤더 주입 (동일명 헤더는 제거 후 다시 추가)
                        ServerWebExchange mutated = exchange.mutate().request(
                                exchange.getRequest().mutate()
                                        .headers(h -> {
                                            h.remove(config.getUserIdHeader());
                                            h.remove(config.getUserNameHeader());
                                            h.remove(config.getUserRoleHeader());

                                            if (StringUtils.hasText(userId)) {
                                                h.add(config.getUserIdHeader(), userId);
                                            }
                                            if (StringUtils.hasText(userName)) {
                                                h.add(config.getUserNameHeader(), userName);
                                            }
                                            if (StringUtils.hasText(userRole)) {
                                                h.add(config.getUserRoleHeader(), userRole);
                                            }
                                        })
                                        .build()
                        ).build();

                        return chain.filter(mutated);
                    })
                    .onErrorResume(e -> {
                        log.warn("Auth error: {}", e.toString());
                        return reject(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized");
                    });
        };
    }

    private String extractBearer(ServerWebExchange exchange) {
        String h = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        return (h != null && h.startsWith("Bearer ")) ? h.substring(7) : null;
    }


    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String msg) {
        var res = exchange.getResponse();
        res.setStatusCode(status);
        res.getHeaders().set(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8");
        byte[] body = ("{\"success\":false,\"message\":\"" + msg + "\"}").getBytes(StandardCharsets.UTF_8);
        return res.writeWith(Mono.just(res.bufferFactory().wrap(body)));
    }

    private boolean hasRequiredRole(String userRole, String required) {
        String r = required.trim().toUpperCase(Locale.ROOT);
        String u = userRole.trim().toUpperCase(Locale.ROOT);

        // ADMIN == ADMIN, ROLE_ADMIN 도 허용
        return u.equals(r);
    }

    @Data
    public static class Config {
        private boolean authRequired = true;
        private String requiredRole;
        private String userIdHeader = "X-User-Id";
        private String userNameHeader = "X-User-Name";
        private String userRoleHeader = "X-User-Role";
    }
}
