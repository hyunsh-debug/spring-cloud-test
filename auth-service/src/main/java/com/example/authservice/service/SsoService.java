package com.example.authservice.service;

public interface SsoService {
    Object login(String userId, String password) throws Exception;
    boolean logout(String token);
}
