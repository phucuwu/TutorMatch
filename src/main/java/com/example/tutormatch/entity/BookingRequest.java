package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class BookingRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private User student;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private TutorProfile tutor;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Level level;

    @Column(nullable = false, length = 500)
    private String preferredSchedule;

    @Column(length = 2000)
    private String message;

    /** Start of a one-hour trial lesson, in Vietnam local time. Null for free-text requests. */
    private LocalDateTime proposedStart;

    /** Set when the student confirms the accepted trial took place. */
    private LocalDateTime attendanceConfirmedAt;

    /** 1–5 stars, only after attendance is confirmed. */
    private Integer rating;

    @Column(length = 500)
    private String reviewComment;

    private LocalDateTime ratedAt;

    /** Tutor's private after-lesson recap, visible only to the two participants. */
    @Column(length = 1000)
    private String recapCovered;

    @Column(length = 1000)
    private String recapHomework;

    private LocalDateTime recapAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE);

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE);

    public LocalDateTime getProposedEnd() {
        return proposedStart == null ? null : proposedStart.plusHours(TRIAL_HOURS);
    }

    public static final int TRIAL_HOURS = 1;

    /** True once an accepted, dated trial has ended. */
    public boolean isFinishedBy(LocalDateTime now) {
        return status == BookingStatus.ACCEPTED && proposedStart != null && !getProposedEnd().isAfter(now);
    }

    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE);
    }
}
