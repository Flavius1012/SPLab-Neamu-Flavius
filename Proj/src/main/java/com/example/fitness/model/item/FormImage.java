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
@Table(name = "form_images")
@Getter
@Setter
@NoArgsConstructor
public class FormImage extends Item {

    @NotBlank(message = "url-ul imaginii este obligatoriu")
    @Column(length = 1000)
    private String url;

    private String caption;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
