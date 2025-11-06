package com.example.authservice.service;

import com.example.authservice.dto.SsoDto;
import com.example.authservice.dvo.SessionDvo;

import java.util.Optional;

public interface TokenService {
    String createToken(SsoDto.SsoResponse ssoResponse);
    Optional<SessionDvo> getUserByToken(String token);
    boolean deleteToken(String token);
}
