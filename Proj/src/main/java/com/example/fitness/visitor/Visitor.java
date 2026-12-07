package com.example.fitness.visitor;

import com.example.fitness.model.Program;
import com.example.fitness.model.Session;
import com.example.fitness.model.Week;
import com.example.fitness.model.item.Calories;
import com.example.fitness.model.item.ExerciseNote;
import com.example.fitness.model.item.FormImage;
import com.example.fitness.model.item.RepsSets;

public interface Visitor {
    void visit(Program program);
    void visit(Week week);
    void visit(Session session);
    void visit(ExerciseNote note);
    void visit(FormImage image);
    void visit(RepsSets repsSets);
    void visit(Calories calories);
}
