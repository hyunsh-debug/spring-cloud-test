package com.example.authservice.dvo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionDvo {
    private String userCode;
    private String deptName;
    private String name;
    private String position;
    private String role;

}
