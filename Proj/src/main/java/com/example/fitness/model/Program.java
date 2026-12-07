package com.example.fitness.model;

import com.example.fitness.visitor.TrainingNode;
import com.example.fitness.visitor.Visitor;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "programs")
@Getter
@Setter
@NoArgsConstructor
public class Program implements TrainingNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "numele programului este obligatoriu")
    private String name;

    @Column(length = 1000)
    private String description;

    private String goal;

    @Enumerated(EnumType.STRING)
    @Column(name = "program_level")
    private Level level;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number DESC")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Week> weeks = new ArrayList<>();

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void addWeek(Week week) {
        week.setProgram(this);
        weeks.add(week);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        weeks.forEach(child -> child.accept(visitor));
    }
}
