package com.example.authservice.service;

import com.example.authservice.dvo.SessionDvo;
import jakarta.ws.rs.NotAuthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final TokenService tokenService;
    @Override
    public Optional<SessionDvo> validate(String token) throws Exception {
        return tokenService.getUserByToken(token);
    }
}
