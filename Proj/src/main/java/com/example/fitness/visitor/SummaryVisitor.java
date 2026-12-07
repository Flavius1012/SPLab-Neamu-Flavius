package com.example.fitness.visitor;

import com.example.fitness.dto.ExerciseProgress;
import com.example.fitness.dto.ProgramSummary;
import com.example.fitness.dto.WeekSummary;
import com.example.fitness.model.Program;
import com.example.fitness.model.Session;
import com.example.fitness.model.Week;
import com.example.fitness.model.item.Calories;
import com.example.fitness.model.item.ExerciseNote;
import com.example.fitness.model.item.FormImage;
import com.example.fitness.model.item.RepsSets;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parcurge arborele unui program si aduna statisticile pentru summary.
 * Parcurgerea e in adancime: Program -> Week -> Session -> itemii sesiunii,
 * deci cand vizitam un item stim deja in ce saptamana si sesiune suntem
 */
public class SummaryVisitor implements Visitor {

   //totaluri
    private int weeksCount;
    private int sessionsCount;
    private double totalVolumeKg;
    private int totalCalories;

    // statistici
    private final List<WeekStats> weeks = new ArrayList<>();

    // statistici pe fiecare exercitiu
    private final Map<String, List<ExerciseInSession>> exercises = new LinkedHashMap<>();

    private WeekStats currentWeek;
    private Session currentSession;

    @Override
    public void visit(Program program) {
    }

    @Override
    public void visit(Week week) {
        weeksCount++;
        currentWeek = new WeekStats(week.getNumber(), week.getStartDate());
        weeks.add(currentWeek);
    }

    @Override
    public void visit(Session session) {
        sessionsCount++;
        currentWeek.sessions++;
        currentSession = session;
    }

    @Override
    public void visit(ExerciseNote note) {
    }

    @Override
    public void visit(FormImage image) {
    }

    @Override
    public void visit(RepsSets repsSets) {
        double volume = repsSets.getSets() * repsSets.getReps() * repsSets.getWeightKg();
        totalVolumeKg += volume;
        currentWeek.volumeKg += volume;

        String key = repsSets.getExerciseName().trim().toLowerCase();
        List<ExerciseInSession> history = exercises.computeIfAbsent(key, k -> new ArrayList<>());

        ExerciseInSession last = history.isEmpty() ? null : history.get(history.size() - 1);
        if (last != null && last.session == currentSession) {
            last.maxWeightKg = Math.max(last.maxWeightKg, repsSets.getWeightKg());
        } else {
            history.add(new ExerciseInSession(
                    currentSession,
                    currentWeek.number,
                    repsSets.getExerciseName().trim(),
                    repsSets.getWeightKg()));
        }
    }

    @Override
    public void visit(Calories calories) {
        totalCalories += calories.getKcal();
        currentWeek.calories += calories.getKcal();
    }

    public ProgramSummary getResult() {
        double avgSessionsPerWeek = weeksCount == 0 ? 0 : round1((double) sessionsCount / weeksCount);
        double avgCaloriesPerSession = sessionsCount == 0 ? 0 : round1((double) totalCalories / sessionsCount);

        List<WeekSummary> perWeek = weeks.stream()
                .sorted(Comparator.comparingInt(w -> w.number))
                .map(w -> new WeekSummary(w.number, w.startDate, w.sessions, round1(w.volumeKg), w.calories))
                .toList();

        List<ExerciseProgress> perExercise = exercises.values().stream()
                .map(this::toProgress)
                .sorted(Comparator.comparing(ExerciseProgress::exerciseName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new ProgramSummary(
                weeksCount,
                sessionsCount,
                avgSessionsPerWeek,
                round1(totalVolumeKg),
                totalCalories,
                avgCaloriesPerSession,
                perWeek,
                perExercise);
    }

    private ExerciseProgress toProgress(List<ExerciseInSession> history) {
        List<ExerciseInSession> chronological = history.stream()
                .sorted(Comparator
                        .comparing((ExerciseInSession e) -> e.session.getDate())
                        .thenComparingInt(e -> e.weekNumber))
                .toList();

        ExerciseInSession first = chronological.get(0);
        ExerciseInSession last = chronological.get(chronological.size() - 1);

        Double changePercent = null;
        if (chronological.size() > 1 && first.maxWeightKg > 0) {
            changePercent = round1((last.maxWeightKg - first.maxWeightKg) / first.maxWeightKg * 100);
        }

        return new ExerciseProgress(first.name, first.maxWeightKg, last.maxWeightKg, changePercent);
    }

    private static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }


    private static class WeekStats {
        final int number;
        final LocalDate startDate;
        int sessions;
        double volumeKg;
        int calories;

        WeekStats(int number, LocalDate startDate) {
            this.number = number;
            this.startDate = startDate;
        }
    }

    private static class ExerciseInSession {
        final Session session;
        final int weekNumber;
        final String name;      // numele asa cum a fost scris
        double maxWeightKg;     // cea mai mare greutate din sesiunea asta

        ExerciseInSession(Session session, int weekNumber, String name, double maxWeightKg) {
            this.session = session;
            this.weekNumber = weekNumber;
            this.name = name;
            this.maxWeightKg = maxWeightKg;
        }
    }
}
