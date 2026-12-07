package com.example.fitness.dto;

import com.example.fitness.model.Level;

public record ProgramListItem(
        Long id,
        String name,
        String goal,
        Level level,
        int weekCount,
        int sessionCount
) {
}
