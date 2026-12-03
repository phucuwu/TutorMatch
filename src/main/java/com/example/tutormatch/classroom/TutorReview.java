package com.example.tutormatch.classroom;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "booking_id"))
@Getter
@Setter
public class TutorReview extends ClassroomItem {
    private int stars;
    private java.time.LocalDateTime editedAt;
}
