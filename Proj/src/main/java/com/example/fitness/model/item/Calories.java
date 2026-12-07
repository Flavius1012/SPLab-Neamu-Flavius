package com.example.fitness.model.item;

import com.example.fitness.visitor.Visitor;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "calories")
@Getter
@Setter
@NoArgsConstructor
public class Calories extends Item {

    @PositiveOrZero(message = "caloriile nu pot fi negative")
    private int kcal;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
