package com.example.fitness.model;

import com.example.fitness.visitor.TrainingNode;
import com.example.fitness.visitor.Visitor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "weeks")
@Getter
@Setter
@NoArgsConstructor
public class Week implements TrainingNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(name = "week_number", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int number;

    private LocalDate startDate;

    private String focus;

    @ManyToOne(optional = false)
    @JoinColumn(name = "program_id")
    @JsonIgnore
    private Program program;

    @OneToMany(mappedBy = "week", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date ASC, id ASC")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Session> sessions = new ArrayList<>();

    public LocalDate getEndDate() {
        return startDate == null ? null : startDate.plusDays(6);
    }

    public void addSession(Session session) {
        session.setWeek(this);
        sessions.add(session);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        sessions.forEach(child -> child.accept(visitor));
    }
}
