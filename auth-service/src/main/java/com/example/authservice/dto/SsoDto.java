package com.example.authservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

public class SsoDto {
    @Builder
    public record SsoRequest(
        String eaiNo,
        String reqId,
        @JsonProperty("userID")
        String userId,
        @JsonProperty("passWord")
        String password
    ) { }



    @Builder
    public record SsoResponseWrapper(
            @JsonProperty("")
            List<SsoResponse> values
    ) {}

    @Builder
    public record SsoResponse(
            @JsonProperty("user_code")
            String userCode,
            @JsonProperty("dept_name")
            String deptName,
            @JsonProperty("name")
            String name,
            @JsonProperty("dept_code")
            String deptCode,
            @JsonProperty("position")
            String position,
            @JsonProperty("result_message")
            String resultMessage,
            @JsonProperty("result")
            boolean success
    ) {}

    @Builder
    public record SsoResult(
            boolean result,
            String resultMessage,
            String token
    ) {}

}
