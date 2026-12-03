package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ClassMessage extends ClassroomItem {
    private boolean fromTutor;
    private LocalDateTime readAt;
    private LocalDateTime postedAt;
}
