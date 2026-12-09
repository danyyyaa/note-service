package ru.mentoring.practice.noteservice.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final InMemoryUserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String authenticate(String username, String password) {
        var user = userService.loadUserByUsername(username);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        return jwtService.generateToken(user.getUsername());
    }
}