package com.example.fitness.model;

import com.example.fitness.model.item.Item;
import com.example.fitness.visitor.TrainingNode;
import com.example.fitness.visitor.Visitor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sessions")
@Getter
@Setter
@NoArgsConstructor
public class Session implements TrainingNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "numele sesiunii este obligatoriu")
    private String name;

    @Column(name = "session_date")
    private LocalDate date;

    @ManyToOne(optional = false)
    @JoinColumn(name = "week_id")
    @JsonIgnore
    private Week week;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        item.setSession(this);
        items.add(item);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        items.forEach(child -> child.accept(visitor));
    }
}
