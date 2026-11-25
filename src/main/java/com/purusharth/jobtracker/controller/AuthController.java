package com.purusharth.jobtracker.controller;

import com.purusharth.jobtracker.dto.AuthResponse;
import com.purusharth.jobtracker.dto.LoginRequest;
import com.purusharth.jobtracker.dto.RegisterRequest;
import com.purusharth.jobtracker.dto.UserResponse;
import com.purusharth.jobtracker.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
