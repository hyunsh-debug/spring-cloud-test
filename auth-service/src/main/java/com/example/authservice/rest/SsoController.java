package com.example.authservice.rest;


import com.example.authservice.service.SsoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/sso")
public class SsoController {

    private final SsoService ssoService;

    @GetMapping("/test")
    public void test() {
        log.info("SSO Controller Test");
    }

    @PostMapping("/login")
    public Object login(@RequestParam String userId,
                         @RequestParam String password) throws Exception{
        return ssoService.login(userId, password);
    }

    @PostMapping("/logout")
    public boolean logout(@RequestParam String token) {
        return ssoService.logout(token);
    }
}
