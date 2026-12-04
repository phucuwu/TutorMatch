package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class LearningGoal extends ClassroomItem {
    private boolean achieved;
}
