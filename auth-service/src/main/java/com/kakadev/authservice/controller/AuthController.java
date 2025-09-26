package com.kakadev.authservice.controller;

import com.kakadev.authservice.dto.request.LoginRequestDto;
import com.kakadev.authservice.dto.response.LoginResponseDto;
import com.kakadev.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Generate token on user login")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
        @RequestBody @Valid LoginRequestDto loginRequestDto
    ) {
        Optional<String> token = authService.authenticate(loginRequestDto);

        return token.map(s -> ResponseEntity.ok(new LoginResponseDto(s)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .build());
    }
}
