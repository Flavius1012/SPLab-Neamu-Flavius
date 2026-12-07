package com.example.fitness.model.item;

import com.example.fitness.visitor.Visitor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise_notes")
@Getter
@Setter
@NoArgsConstructor
public class ExerciseNote extends Item {

    @NotBlank(message = "textul notitei este obligatoriu")
    @Column(name = "note_text", length = 1000)
    private String text;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
