package ru.mentoring.practice.noteservice.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class InMemoryUserService implements UserDetailsService {

    private final Map<String, UserDetails> users;

    public InMemoryUserService(PasswordEncoder encoder) {
        users = Map.of(
                "danil", User.builder()
                        .username("danil")
                        .password(encoder.encode("password1"))
                        .roles("USER")
                        .build(),

                "alex", User.builder()
                        .username("alex")
                        .password(encoder.encode("password2"))
                        .roles("USER")
                        .build()
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserDetails user = users.get(username);

        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        return user;
    }
}