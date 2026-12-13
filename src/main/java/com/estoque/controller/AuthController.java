package com.estoque.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

    // Usado pelo front-end para validar o login e saber o perfil do usuário
    @GetMapping("/api/me")
    public Map<String, Object> me(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return Map.of("username", authentication.getName(), "admin", admin);
    }
}