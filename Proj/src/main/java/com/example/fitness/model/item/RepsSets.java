package com.example.fitness.model.item;

import com.example.fitness.visitor.Visitor;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reps_sets")
@Getter
@Setter
@NoArgsConstructor
public class RepsSets extends Item {

    @NotBlank(message = "numele exercitiului este obligatoriu")
    private String exerciseName;

    @Min(value = 1, message = "seriile trebuie sa fie cel putin 1")
    private int sets;

    @Min(value = 1, message = "repetarile trebuie sa fie cel putin 1")
    private int reps;

    @PositiveOrZero(message = "greutatea nu poate fi negativa")
    private double weightKg;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
