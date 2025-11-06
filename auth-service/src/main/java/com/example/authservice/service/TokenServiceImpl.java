package com.example.authservice.service;

import com.example.authservice.dto.SsoDto;
import com.example.authservice.dvo.SessionDvo;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final RedisService redisService;
    private final ObjectMapper objectMapper; // ← 필드 주입으로 받기 (생성자 X)


    @Override
    public String createToken(SsoDto.SsoResponse ssoResponse) {
        String token;
        SecureRandom secRandom = new SecureRandom();
        byte[] result = new byte[50];
        secRandom.nextBytes(result);
        token = Hex.encodeHexString(result);

        SessionDvo sessionDvo = SessionDvo.builder()
                .userCode(ssoResponse.userCode())
                .deptName(ssoResponse.deptName())
                .name(ssoResponse.name())
                .position(ssoResponse.position())
                .role("ADMIN") //추후 DB 연동
                .build();

        //redis 저장
        if (redisService.set(token, sessionDvo)){
            log.info("Token created for userId={}", sessionDvo.getUserCode());
        }

        //예외처리 추가

        return token;
    }

    @Override
    public Optional<SessionDvo> getUserByToken(String token) {
        //redis 조회
        Object obj = redisService.get(token);

        if(obj != null){
            log.info("User found for token={}", token);
            redisService.expire(token); //redis 연장
            SessionDvo sessionDvo = objectMapper.convertValue(obj, SessionDvo.class);
            return Optional.of(sessionDvo);
        } else {
            log.warn("No user found for token={}", token);
            return Optional.empty();
        }
    }

    @Override
    public boolean deleteToken(String token) {
        return redisService.delete(token);
    }
}
