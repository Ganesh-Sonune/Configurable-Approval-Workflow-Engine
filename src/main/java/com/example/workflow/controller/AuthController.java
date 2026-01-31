package com.example.workflow.controller;

import com.example.workflow.config.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;

    @PostMapping("/token")
    public Map<String, String> token(
            @RequestParam String username,
            @RequestParam String role
    ) {
        String token = jwtUtil.generateToken(username, List.of(role));
        return Map.of("token", token);
    }
}
