package com.example.fitness.service;

import com.example.fitness.exception.NotFoundException;
import com.example.fitness.model.Program;
import com.example.fitness.model.Session;
import com.example.fitness.model.Week;
import com.example.fitness.model.item.Item;
import com.example.fitness.repository.ItemRepository;
import com.example.fitness.repository.ProgramRepository;
import com.example.fitness.repository.SessionRepository;
import com.example.fitness.repository.WeekRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;
    private final WeekRepository weekRepository;
    private final SessionRepository sessionRepository;
    private final ItemRepository itemRepository;

    public Program createProgram(Program program) {
        return programRepository.save(program);
    }

    public Week addWeek(Long programId, Week week) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new NotFoundException("Programul " + programId + " nu exista"));

        // numarul saptamanii: cel mai mare numar existent + 1 (prima saptamana are 1)
        int nextNumber = program.getWeeks().stream()
                .mapToInt(Week::getNumber)
                .max()
                .orElse(0) + 1;
        week.setNumber(nextNumber);

        if (week.getStartDate() == null) {
            week.setStartDate(LocalDate.now());
        }

        program.addWeek(week);
        return weekRepository.save(week);
    }

    public Session addSession(Long weekId, Session session) {
        Week week = weekRepository.findById(weekId)
                .orElseThrow(() -> new NotFoundException("Saptamana " + weekId + " nu exista"));

        if (session.getDate() == null) {
            session.setDate(LocalDate.now());
        }

        week.addSession(session);
        return sessionRepository.save(session);
    }

    public Item addItem(Long sessionId, Item item) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Sesiunea " + sessionId + " nu exista"));

        // pozitia = cati itemi are deja sesiunea (0, 1, 2, ...)
        item.setPosition(session.getItems().size());

        session.addItem(item);
        return itemRepository.save(item);
    }
}
