package com.example.fitness.model.item;

import com.example.fitness.model.Session;
import com.example.fitness.visitor.TrainingNode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ExerciseNote.class, name = "NOTE"),
        @JsonSubTypes.Type(value = FormImage.class, name = "IMAGE"),
        @JsonSubTypes.Type(value = RepsSets.class, name = "REPS_SETS"),
        @JsonSubTypes.Type(value = Calories.class, name = "CALORIES")
})
@Getter
@Setter
@NoArgsConstructor
public abstract class Item implements TrainingNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(name = "item_position", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int position;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id")
    @JsonIgnore
    private Session session;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
