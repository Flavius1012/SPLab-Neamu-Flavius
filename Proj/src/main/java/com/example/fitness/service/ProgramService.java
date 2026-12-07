package com.example.fitness.service;

import com.example.fitness.dto.ProgramListItem;
import com.example.fitness.dto.ProgramSummary;
import com.example.fitness.exception.NotFoundException;
import com.example.fitness.model.Program;
import com.example.fitness.model.Session;
import com.example.fitness.model.Week;
import com.example.fitness.model.item.Item;
import com.example.fitness.repository.ItemRepository;
import com.example.fitness.repository.ProgramRepository;
import com.example.fitness.repository.SessionRepository;
import com.example.fitness.repository.WeekRepository;
import com.example.fitness.visitor.SummaryVisitor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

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

    @Transactional(readOnly = true)
    public List<ProgramListItem> getAllPrograms() {
        return programRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(program -> new ProgramListItem(
                        program.getId(),
                        program.getName(),
                        program.getGoal(),
                        program.getLevel(),
                        program.getWeeks().size(),
                        program.getWeeks().stream()
                                .mapToInt(week -> week.getSessions().size())
                                .sum()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Program getProgram(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Programul " + id + " nu exista"));
    }

    @Transactional(readOnly = true)
    public ProgramSummary getSummary(Long id) {
        Program program = getProgram(id);

        SummaryVisitor visitor = new SummaryVisitor();
        program.accept(visitor);
        return visitor.getResult();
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
