package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/** One admin decision on a tutor profile. Kept after the tutor resubmits so feedback is never lost. */
@Entity
@Getter
@Setter
public class ProfileReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private TutorProfile tutorProfile;

    @ManyToOne
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus decision;

    @Column(length = 2000)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime decidedAt = LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE);
}
