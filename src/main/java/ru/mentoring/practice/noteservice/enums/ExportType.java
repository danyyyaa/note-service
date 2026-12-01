package ru.mentoring.practice.noteservice.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExportType {
    JSON("json"),
    CSV("csv"),
    XML("xml");

    private final String value;
}
