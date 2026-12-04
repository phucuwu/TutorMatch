package com.example.tutormatch.service;
import com.example.tutormatch.classroom.ParticipantSchedule;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.BookingQueries;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    @Mock private BookingRequestRepository bookings;
    @Mock private BookingQueries bookingQueries;
    @Mock private TutorAccountQueries accounts;
    @Mock private UserRepository users;
    @Mock private TutorProfileQueries profiles;
    @Mock private TutorSubjectQueries subjects;
    @Mock private com.example.tutormatch.repository.TutorAvailabilityRepository availability;
    @Mock private ParticipantSchedule schedule;
    private BookingService service;

    private final User student = user(1L, "student@example.com", Role.STUDENT);
    private final User tutor = user(2L, "tutor@example.com", Role.TUTOR);
    private final TutorProfile profile = new TutorProfile();
    private final Subject subject = new Subject();
    private final TutorSubject offering = new TutorSubject();

    @BeforeEach
    void fixtures() {
        service = new BookingService(bookings, bookingQueries, accounts, users, profiles, subjects, availability, schedule,
                java.time.Clock.systemDefaultZone());
        profile.setId(5L);
        profile.setUser(tutor);
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        subject.setId(9L);
        offering.setSubject(subject);
        offering.setLevel(Level.HIGH_SCHOOL);
    }

    @Test
    void createsPendingBookingForAnOfferedSubjectAndLevel() {
        givenPublicOffering();

        create();

        ArgumentCaptor<BookingRequest> booking = ArgumentCaptor.forClass(BookingRequest.class);
        verify(bookings).save(booking.capture());
        assertThat(booking.getValue().getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getValue().getStudent()).isSameAs(student);
        assertThat(booking.getValue().getTutor()).isSameAs(profile);
        assertThat(booking.getValue().getSubject()).isSameAs(subject);
        assertThat(booking.getValue().getLevel()).isEqualTo(Level.HIGH_SCHOOL);
        assertThat(booking.getValue().getPreferredSchedule()).isEqualTo("Monday at 18:00");
    }

    @Test
    void rejectsSecondPendingBookingForTheSameTutor() {
        givenPublicOffering();
        when(bookingQueries.existsByStudentIdAndTutorIdAndStatus(student.getId(), profile.getId(), BookingStatus.PENDING))
                .thenReturn(true);

        assertThatThrownBy(this::create).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(bookings);
    }

    @Test
    void rejectsRequestsForUnavailableProfile() {
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findPublicById(profile.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(this::create).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verifyNoInteractions(bookings, subjects);
    }

    @Test
    void rejectsSubjectAndLevelNotOfferedByTutor() {
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findPublicById(profile.getId())).thenReturn(Optional.of(profile));

        assertThatThrownBy(this::create).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(bookings);
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"ACCEPTED", "DECLINED", "CANCELLED"})
    void ownerCanMovePendingBookingToFinalState(BookingStatus status) {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        if (status == BookingStatus.CANCELLED) {
            when(users.findByEmail(student.getEmail())).thenReturn(Optional.of(student));
            service.cancel(student.getEmail(), booking.getId());
        } else {
            when(users.findByEmail(tutor.getEmail())).thenReturn(Optional.of(tutor));
            service.respond(tutor.getEmail(), booking.getId(), status == BookingStatus.ACCEPTED);
        }

        assertThat(booking.getStatus()).isEqualTo(status);
        verify(bookings).save(booking);
    }

    @Test
    void rejectsTutorRespondingToAnotherTutorsRequest() {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        User otherTutor = user(20L, "other@example.com", Role.TUTOR);
        when(users.findByEmail(otherTutor.getEmail())).thenReturn(Optional.of(otherTutor));

        assertThatThrownBy(() -> service.respond(otherTutor.getEmail(), booking.getId(), true))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(bookings);
    }

    @Test
    void rejectsStudentCancellingAnotherStudentsRequest() {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        User otherStudent = user(20L, "other@example.com", Role.STUDENT);
        when(users.findByEmail(otherStudent.getEmail())).thenReturn(Optional.of(otherStudent));

        assertThatThrownBy(() -> service.cancel(otherStudent.getEmail(), booking.getId()))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(bookings);
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"ACCEPTED", "DECLINED", "CANCELLED"})
    void preventsReopeningTerminalBooking(BookingStatus status) {
        BookingRequest booking = givenBooking(status);
        when(users.findByEmail(tutor.getEmail())).thenReturn(Optional.of(tutor));

        assertThatThrownBy(() -> service.respond(tutor.getEmail(), booking.getId(), true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(booking.getStatus()).isEqualTo(status);
        verifyNoInteractions(bookings);
    }

    private void givenPublicOffering() {
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findPublicById(profile.getId())).thenReturn(Optional.of(profile));
        when(subjects.findByTutorProfileIdAndSubjectIdAndLevel(profile.getId(), subject.getId(), Level.HIGH_SCHOOL))
                .thenReturn(Optional.of(offering));
    }

    private void create() {
        service.create(student.getEmail(), profile.getId(), subject.getId(), Level.HIGH_SCHOOL, " Monday at 18:00 ", "");
    }

    private BookingRequest givenBooking(BookingStatus status) {
        BookingRequest booking = new BookingRequest();
        booking.setId(13L);
        booking.setStudent(student);
        booking.setTutor(profile);
        booking.setStatus(status);
        when(bookingQueries.lockById(booking.getId())).thenReturn(Optional.of(booking));
        return booking;
    }

    private static User user(Long id, String email, Role role) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }
}
