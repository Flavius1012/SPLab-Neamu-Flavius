package com.example.fitness.dto;

import java.util.List;

public record ProgramSummary(
        int weeksCount,
        int sessionsCount,
        double avgSessionsPerWeek,
        double totalVolumeKg,
        int totalCalories,
        double avgCaloriesPerSession,
        List<WeekSummary> perWeek,
        List<ExerciseProgress> perExercise
) {
}
