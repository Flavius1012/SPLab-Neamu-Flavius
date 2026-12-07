package com.example.fitness.dto;

import java.time.LocalDate;

public record WeekSummary(
        int number,
        LocalDate startDate,
        int sessions,
        double volumeKg,
        int calories
) {
}
