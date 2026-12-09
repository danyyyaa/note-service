package ru.mentoring.practice.noteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mentoring.practice.noteservice.dto.AuthRequest;
import ru.mentoring.practice.noteservice.dto.AuthResponse;
import ru.mentoring.practice.noteservice.security.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/token")
    public AuthResponse generateToken(@RequestBody @Valid AuthRequest request) {
        return new AuthResponse(
                authService.authenticate(
                        request.username(),
                        request.password()
                )
        );
    }
}