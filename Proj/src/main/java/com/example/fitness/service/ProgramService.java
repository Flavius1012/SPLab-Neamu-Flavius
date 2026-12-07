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
import java.util.Comparator;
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

        item.setPosition(session.getItems().size());

        session.addItem(item);
        return itemRepository.save(item);
    }


    public Program updateProgram(Long id, Program changes) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Programul " + id + " nu exista"));

        program.setName(changes.getName());
        program.setGoal(changes.getGoal());
        program.setLevel(changes.getLevel());
        program.setDescription(changes.getDescription());
        return programRepository.save(program);
    }

    public Week updateWeek(Long id, Week changes) {
        Week week = weekRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Saptamana " + id + " nu exista"));

        if (changes.getStartDate() != null) {
            week.setStartDate(changes.getStartDate());
        }
        week.setFocus(changes.getFocus());
        return weekRepository.save(week);
    }

    public Session updateSession(Long id, Session changes) {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sesiunea " + id + " nu exista"));

        session.setName(changes.getName());
        if (changes.getDate() != null) {
            session.setDate(changes.getDate());
        }
        return sessionRepository.save(session);
    }


    public void deleteProgram(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Programul " + id + " nu exista"));

        programRepository.delete(program);
    }

    public void deleteWeek(Long id) {
        Week week = weekRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Saptamana " + id + " nu exista"));

        Program program = week.getProgram();
        program.getWeeks().remove(week);

        List<Week> remaining = program.getWeeks().stream()
                .sorted(Comparator.comparingInt(Week::getNumber))
                .toList();
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).setNumber(i + 1);
        }
    }

    public void deleteSession(Long id) {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sesiunea " + id + " nu exista"));

        session.getWeek().getSessions().remove(session);
    }

    public void deleteItem(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Itemul " + id + " nu exista"));

        List<Item> items = item.getSession().getItems();
        items.remove(item);

        for (int i = 0; i < items.size(); i++) {
            items.get(i).setPosition(i);
        }
    }
}
