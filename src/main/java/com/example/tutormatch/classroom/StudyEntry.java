package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class StudyEntry extends ClassroomItem {
    private LocalDate studiedOn;
    private int minutes;
}
