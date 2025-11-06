package com.example.authservice.service;

import com.example.authservice.dvo.SessionDvo;

import java.util.Optional;

public interface AuthService {
    Optional<SessionDvo> validate(String token) throws Exception;
}
