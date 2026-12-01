package ru.mentoring.practice.noteservice.config;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.UUID;

@Getter
@Component
@RequestScope
public class RequestId {

    private final String id = UUID.randomUUID().toString();

}