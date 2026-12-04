package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Homework extends ClassroomItem {
    private LocalDate dueDate;
    @Column(length = 2000)
    private String submission;
    @Column(length = 2000)
    private String feedback;
}
