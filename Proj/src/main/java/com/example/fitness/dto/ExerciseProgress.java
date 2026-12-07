package com.example.fitness.dto;

public record ExerciseProgress(
        String exerciseName,
        double firstMaxWeightKg,
        double lastMaxWeightKg,
        Double changePercent
) {
}
