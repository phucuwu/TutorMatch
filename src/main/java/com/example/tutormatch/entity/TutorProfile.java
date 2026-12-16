package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Only changed columns are written, so pausing intake cannot overwrite a concurrent admin decision.
@org.hibernate.annotations.DynamicUpdate
@Entity
@Getter
@Setter
public class TutorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(nullable = false, unique = true)
    private User user;

    @Column(length = 3000)
    private String bio;

    @Column(length = 1500)
    private String education;

    @Column(length = 2000)
    private String experience;

    private Integer yearsExperience;

    @Column(precision = 12, scale = 2)
    private BigDecimal hourlyRate;

    @Enumerated(EnumType.STRING)
    private TeachingMode teachingMode;

    private String district;
    private String cvFilePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @Column(length = 2000)
    private String rejectionReason;

    private LocalDateTime reviewedAt;

    /** When set, the tutor is not taking new students; existing bookings are unaffected. */
    private LocalDateTime requestsPausedAt;

    public boolean isAcceptingRequests() {
        return requestsPausedAt == null;
    }
}
