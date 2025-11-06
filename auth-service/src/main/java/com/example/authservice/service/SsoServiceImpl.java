package com.example.authservice.service;

import com.example.authservice.dto.SsoDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 추후 쿠키 세팅 및 interceptor 처리 필요.
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class SsoServiceImpl implements SsoService {
    private final TokenService tokenService;

    private final WebClient ssoWebClient;

    private final ObjectMapper objectMapper;

    @Value("${webClient.sso.eaiNo:12119}")
    String ssoEaiNo;

    @Value("${webClient.sso.reqId:test}")
    String reqId;

    /**
     * SSO 로그인 처리
     * @param userId
     * @param password
     * @return SsoDto.SsoResult
     * @throws Exception
     */
    public SsoDto.SsoResult login(String userId, String password) throws Exception {
        //비밀번호 암호화
        byte[] encodedBytes = Base64.encodeBase64(password.getBytes(), false);
        String encodedPW = new String(encodedBytes);

        // SSO 요청 정보
        SsoDto.SsoRequest ssoRequest = SsoDto.SsoRequest.builder()
                .eaiNo(ssoEaiNo)
                .reqId(reqId)
                .userId(userId)
                .password(encodedPW)
                .build();

        // SSO 호출
        String body = ssoWebClient.post()
                .bodyValue(ssoRequest)
                .retrieve()
                .bodyToMono(String.class)
                .blockOptional().orElseThrow();

        // 응답 처리
        JsonNode jsonNode = objectMapper.readTree(body).path("").path(0);

        SsoDto.SsoResult.SsoResultBuilder ssoResult = SsoDto.SsoResult.builder();

        if (jsonNode.isObject() && jsonNode.get("result").asBoolean()) {
            SsoDto.SsoResponse resp = objectMapper.treeToValue(jsonNode, SsoDto.SsoResponse.class);
            String token = tokenService.createToken(resp);

            ssoResult.result(true)
                    .resultMessage("SSO Authentication Successful")
                    .token("Bearer " + token);
        } else {
            log.error("SSO Authentication Failed: id=>{}, result=>{}", userId, jsonNode);

            ssoResult.result(false)
                    .resultMessage("SSO Authentication Failed")
                    .token(null);
        }

        return ssoResult.build();
    }

    @Override
    public boolean logout(String token) {
        log.info("User logged out for token={}", token);
        return tokenService.deleteToken(token);
    }

}
