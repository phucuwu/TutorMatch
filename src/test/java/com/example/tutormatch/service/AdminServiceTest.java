package com.example.tutormatch.service;
import com.example.tutormatch.repository.AdminUserQueries;
import com.example.tutormatch.repository.AdminTutorQueries;
import com.example.tutormatch.repository.AdminSubjectQueries;
import com.example.tutormatch.exception.AdminRuleException;
import com.example.tutormatch.repository.AdminBookingQueries;

import java.util.Optional;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.repository.TutorSubjectQueries;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {
    @Mock UserRepository users;
    @Mock SubjectRepository subjects;
    @Mock AdminUserQueries userQueries;
    @Mock AdminTutorQueries tutorQueries;
    @Mock AdminSubjectQueries subjectQueries;
    @Mock AdminBookingQueries bookingQueries;
    @Mock TutorSubjectQueries tutorSubjects;
    @Mock com.example.tutormatch.repository.ProfileReviewRepository reviews;
    @InjectMocks AdminService service;

    @Test
    void approvesPendingProfileAndRecordsReviewTime() {
        TutorProfile profile = new TutorProfile();
        profile.setRejectionReason("Lý do cũ");
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        service.approve(1L, "admin@example.com");

        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(profile.getRejectionReason()).isNull();
        assertThat(profile.getReviewedAt()).isNotNull();
    }

    @Test
    void rejectsWithTrimmedReason() {
        TutorProfile profile = new TutorProfile();
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        service.reject(1L, "  Thiếu thông tin học vấn.  ", "admin@example.com");

        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.REJECTED);
        assertThat(profile.getRejectionReason()).isEqualTo("Thiếu thông tin học vấn.");
        assertThat(profile.getReviewedAt()).isNotNull();
    }

    @Test
    void rejectsBlankReasonBeforeReviewing() {
        assertThatThrownBy(() -> service.reject(1L, "   ", "admin@example.com"))
                .isInstanceOf(AdminRuleException.class);
        verifyNoInteractions(tutorQueries);
    }

    @Test
    void preventsReviewingAnAlreadyReviewedProfile() {
        TutorProfile profile = new TutorProfile();
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> service.reject(1L, "Thiếu thông tin.", "admin@example.com"))
                .isInstanceOf(AdminRuleException.class);
        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);
    }

    @Test
    void preventsAdminFromDisablingTheirOwnAccount() {
        User admin = new User();
        admin.setEmail("admin@example.com");
        when(users.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.setEnabled(1L, false, "ADMIN@example.com"))
                .isInstanceOf(AdminRuleException.class);
        assertThat(admin.isEnabled()).isTrue();
    }

    @Test
    void changesAnotherAccountsEnabledState() {
        User account = new User();
        account.setEmail("student@example.com");
        when(users.findById(2L)).thenReturn(Optional.of(account));

        service.setEnabled(2L, false, "admin@example.com");
        assertThat(account.isEnabled()).isFalse();

        service.setEnabled(2L, true, "admin@example.com");
        assertThat(account.isEnabled()).isTrue();
    }

    @Test
    void preventsDeletingUsedSubject() {
        when(subjects.findById(1L)).thenReturn(Optional.of(new Subject()));
        when(subjectQueries.isUsed(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteSubject(1L))
                .isInstanceOf(AdminRuleException.class);
        verify(subjects).findById(1L);
        verifyNoMoreInteractions(subjects);
    }

    @Test
    void deletesUnusedSubject() {
        Subject subject = new Subject();
        when(subjects.findById(1L)).thenReturn(Optional.of(subject));

        service.deleteSubject(1L);

        verify(subjects).delete(subject);
    }
}
