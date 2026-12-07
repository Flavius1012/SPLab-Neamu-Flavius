package com.example.fitness.controller;

import com.example.fitness.dto.ProgramListItem;
import com.example.fitness.dto.ProgramSummary;
import com.example.fitness.model.Program;
import com.example.fitness.model.Session;
import com.example.fitness.model.Week;
import com.example.fitness.model.item.Item;
import com.example.fitness.service.ProgramService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;

    @GetMapping("/programs")
    public List<ProgramListItem> getAllPrograms() {
        return programService.getAllPrograms();
    }

    @GetMapping("/programs/{id}")
    public Program getProgram(@PathVariable Long id) {
        return programService.getProgram(id);
    }

    @GetMapping("/programs/{id}/summary")
    public ProgramSummary getSummary(@PathVariable Long id) {
        return programService.getSummary(id);
    }

    @PostMapping("/programs")
    @ResponseStatus(HttpStatus.CREATED)
    public Program createProgram(@Valid @RequestBody Program program) {
        return programService.createProgram(program);
    }

    @PostMapping("/programs/{id}/weeks")
    @ResponseStatus(HttpStatus.CREATED)
    public Week addWeek(@PathVariable Long id, @Valid @RequestBody(required = false) Week week) {
        return programService.addWeek(id, week != null ? week : new Week());
    }

    @PostMapping("/weeks/{id}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public Session addSession(@PathVariable Long id, @Valid @RequestBody Session session) {
        return programService.addSession(id, session);
    }

    @PostMapping("/sessions/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public Item addItem(@PathVariable Long id, @Valid @RequestBody Item item) {
        return programService.addItem(id, item);
    }
}
