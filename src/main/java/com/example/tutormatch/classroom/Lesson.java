package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Lesson extends ClassroomItem {
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private boolean completed;
    private LocalDateTime tutorConfirmedAt;
    private LocalDateTime studentConfirmedAt;
}
