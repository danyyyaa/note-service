package ru.mentoring.practice.noteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ping")
public class PingController {

    @GetMapping
    public String ping() {
        return "ok " + LocalDateTime.now();
    }
}
