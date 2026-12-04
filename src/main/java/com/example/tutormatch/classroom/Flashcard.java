package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Flashcard extends ClassroomItem {
    @Column(nullable = false, length = 1000)
    private String answer;
    private LocalDate dueDate;
    private int intervalDays;
}
