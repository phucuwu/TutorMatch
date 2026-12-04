package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.service.BookingService;
import java.time.LocalDateTime;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("demo")
@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:classroom_flow;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class ClassroomFlowTest {
    @org.springframework.boot.test.context.TestConfiguration
    static class TimeConfig {
        @org.springframework.context.annotation.Bean
        @org.springframework.context.annotation.Primary
        java.time.Clock fixedClassTime() {
            return java.time.Clock.fixed(java.time.Instant.parse("2026-12-04T09:30:15Z"), ClassroomService.VIETNAM);
        }
    }

    private static final String LEARNER = "student1@tutormatch.vn";
    private static final String TEACHER = "tutor1@tutormatch.vn";
    private final RequestPostProcessor student = user(LEARNER).roles("STUDENT");
    private final RequestPostProcessor tutor = user(TEACHER).roles("TUTOR");
    private final RequestPostProcessor outsider = user("student2@tutormatch.vn").roles("STUDENT");
    @Autowired MockMvc mvc;
    @Autowired BookingService bookingService;
    @Autowired BookingRequestRepository bookings;
    @Autowired Lessons lessons;
    @Autowired Assignments assignments;
    @Autowired Goals goals;
    @Autowired Flashcards cards;
    @Autowired TutorReviews reviews;
    @Autowired Messages messages;
    BookingRequest room;
    String path;

    @BeforeEach
    void locateRoom() {
        room = bookingService.forTutor(TEACHER).get(0);
        path = "/classes/" + room.getId();
    }

    @Test
    void bothRolesCanOpenEveryTabAndTheAgenda() throws Exception {
        for (var actor : java.util.List.of(student, tutor)) {
            mvc.perform(get("/classes").with(actor)).andExpect(status().isOk())
                    .andExpect(content().string(containsString("Tìm đỉnh của parabol")));
            for (String tab : java.util.List.of("progress","schedule","goals","homework","messages","journal","cards","review")) {
                mvc.perform(get(path).param("tab", tab).with(actor)).andExpect(status().isOk())
                        .andExpect(content().string(containsString("aria-current=\"page\"")));
            }
        }
        mvc.perform(get("/classes").with(student)).andExpect(content().string(containsString("Kể chuyện bằng thì quá khứ")));
        mvc.perform(get(path).with(student)).andExpect(content().string(containsString("70 phút")));
    }

    @Test
    void schedulerRejectsOverlapAndExportsFoldedUtcCalendar() throws Exception {
        var start = classroom.today().plusDays(6).atTime(18, 30);
        String title = "Đồ thị, đạo hàm; ".repeat(7);
        send(tutor, "lessons", "topic", title, "start", start.toString(), "minutes", "60");
        var lesson = lessons.findByBookingIdOrderByStartsAt(room.getId()).stream()
                .filter(l -> l.getStartsAt().equals(start)).findFirst().orElseThrow();
        mvc.perform(post(path + "/lessons").with(tutor).with(csrf()).param("topic","Trùng giờ")
                .param("start", start.plusMinutes(30).toString()).param("minutes","60"))
                .andExpect(flash().attributeExists("error"));
        var result = mvc.perform(get(path + "/lessons/" + lesson.getId() + ".ics").with(student))
                .andExpect(status().isOk()).andExpect(content().string(containsString("T113000Z")))
                .andExpect(content().string(containsString("\\,"))).andReturn().getResponse().getContentAsString();
        String unfolded = result.replace("\r\n ", "");
        assertThat(unfolded).contains("DESCRIPTION:Toán học", room.getTutor().getUser().getFullName(), room.getStudent().getFullName());
        for (String line : result.split("\r\n")) assertThat(line.getBytes(java.nio.charset.StandardCharsets.UTF_8).length).isLessThanOrEqualTo(75);
        send(tutor, "lessons/" + lesson.getId() + "/cancel");
        assertThat(lessons.findById(lesson.getId())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void classroomLessonPreventsAcceptingAnOverlappingTrial(boolean sharedTutor) throws Exception {
        var start = classroom.today().plusDays(1).atTime(9, 0);
        var trial = requestTrialSharingOneParticipant(sharedTutor, start);
        send(tutor, "lessons", "topic", "Ôn tập", "start", start.plusMinutes(30).toString(), "minutes", "60");

        mvc.perform(post("/tutor/requests/" + trial.getId() + "/accept")
                        .with(user(trial.getTutor().getUser().getEmail()).roles("TUTOR")).with(csrf()))
                .andExpect(flash().attribute("error", sharedTutor ? "Bạn đã nhận một buổi học khác vào giờ này."
                        : "Học viên đã có buổi học khác vào giờ này."));
        assertThat(trial.getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void acceptedTrialPreventsAnOverlappingClassroomLessonButAllowsAnAdjacentOne(boolean sharedTutor) throws Exception {
        var start = classroom.today().plusDays(1).atTime(9, 0);
        var trial = requestTrialSharingOneParticipant(sharedTutor, start);
        bookingService.respond(trial.getTutor().getUser().getEmail(), trial.getId(), true);

        mvc.perform(post(path + "/lessons").with(tutor).with(csrf()).param("topic", "Trùng giờ")
                        .param("start", start.plusMinutes(30).toString()).param("minutes", "60"))
                .andExpect(flash().attribute("error", containsString("trùng giờ")));
        send(tutor, "lessons", "topic", "Ôn tập", "start", trial.getProposedEnd().toString(), "minutes", "60");
        assertThat(lessons.findByBookingIdOrderByStartsAt(room.getId()))
                .noneMatch(lesson -> lesson.getStartsAt().equals(start.plusMinutes(30)))
                .anyMatch(lesson -> lesson.getStartsAt().equals(trial.getProposedEnd()));
    }

    private BookingRequest requestTrialSharingOneParticipant(boolean sharedTutor, LocalDateTime start) {
        String teacher = sharedTutor ? TEACHER : "tutor2@tutormatch.vn";
        String learner = sharedTutor ? "student2@tutormatch.vn" : LEARNER;
        var classroomBooking = sharedTutor ? room : bookingService.forTutor(teacher).stream()
                .filter(booking -> booking.getProposedStart() == null).findFirst().orElseThrow();
        bookingService.create(learner, classroomBooking.getTutor().getId(), classroomBooking.getSubject().getId(),
                classroomBooking.getLevel(), null, null, start);
        return bookingService.forTutor(teacher).stream()
                .filter(booking -> start.equals(booking.getProposedStart())).findFirst().orElseThrow();
    }

    @Test
    void homeworkMovesBetweenRoleQueuesAndProgressTracksWork() throws Exception {
        send(tutor, "homework", "title","Đề chứng minh", "due", classroom.today().toString());
        var task = assignments.findByBookingIdOrderByDueDateAscIdAsc(room.getId()).stream()
                .filter(a -> a.getText().equals("Đề chứng minh")).findFirst().orElseThrow();
        send(student, "homework/" + task.getId() + "/submit", "answer","Lời giải của em");
        mvc.perform(get("/classes").with(tutor)).andExpect(content().string(containsString("Đề chứng minh")));
        send(tutor, "homework/" + task.getId() + "/feedback", "feedback","Đúng cách giải");
        mvc.perform(get("/classes").with(tutor)).andExpect(model().attribute("work",empty()));
        mvc.perform(get(path).param("tab","homework").with(student)).andExpect(content().string(containsString("Đúng cách giải")));
        send(student, "goals", "title", "Nắm định lý");
        var goal = goals.findByBookingIdOrderById(room.getId()).stream().filter(g -> g.getText().equals("Nắm định lý")).findFirst().orElseThrow();
        send(student, "goals/" + goal.getId(), "achieved","true");
        send(student, "journal","topic","Ôn tập","date",classroom.today().toString(),"minutes","30");
        mvc.perform(get(path).with(tutor)).andExpect(content().string(containsString("100 phút")))
                .andExpect(content().string(containsString("2/3"))).andExpect(content().string(containsString("1/2")));
    }

    @Test
    void learningToolsAndVerifiedReviewRoundTrip() throws Exception {
        send(student, "messages", "body", "Em đã chuẩn bị xong <b>!");
        mvc.perform(get(path).param("tab","messages").with(tutor))
                .andExpect(content().string(containsString("Em đã chuẩn bị xong &lt;b&gt;!")));
        send(tutor, "cards","question","Một cộng một?","answer","Hai");
        var card = cards.findByBookingIdOrderByDueDateAscIdAsc(room.getId()).stream()
                .filter(c -> c.getText().equals("Một cộng một?")).findFirst().orElseThrow();
        send(student, "cards/" + card.getId() + "/rate","recalled","true");
        assertThat(card.getDueDate()).isEqualTo(classroom.today().plusDays(2));
        mvc.perform(post(path + "/cards/" + card.getId() + "/rate").with(student).with(csrf()).param("recalled","true"))
                .andExpect(flash().attributeExists("error"));
        send(student, "reviews","stars","5","comment","Giải thích dễ hiểu.");
        send(student, "reviews","stars","4","comment","Nhiều ví dụ hay.");
        mvc.perform(get("/tutors/" + room.getTutor().getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nhiều ví dụ hay.")))
                .andExpect(content().string(not(containsString(LEARNER))));
        assertThat(reviews.published(room.getTutor().getId())).hasSize(1);
    }

    @Test
    void membershipRoleCsrfAndVerifiedAttendanceAreEnforced() throws Exception {
        mvc.perform(get(path).with(outsider)).andExpect(status().isNotFound());
        mvc.perform(post(path + "/messages").with(outsider).with(csrf()).param("body","x")).andExpect(status().isNotFound());
        mvc.perform(post(path + "/messages").with(tutor).param("body","x")).andExpect(status().isForbidden());
        mvc.perform(post(path + "/homework").with(student).with(csrf()).param("title","x")
                .param("due", classroom.today().toString())).andExpect(status().isForbidden());
        var english = bookingService.forTutor("tutor2@tutormatch.vn").get(0);
        var otherLesson = lessons.findByBookingIdOrderByStartsAt(english.getId()).get(0);
        mvc.perform(get(path + "/lessons/" + otherLesson.getId() + ".ics").with(student)).andExpect(status().isNotFound());
        mvc.perform(post("/classes/" + english.getId() + "/reviews").with(student).with(csrf())
                .param("stars","5").param("comment","test")).andExpect(flash().attributeExists("error"));
        room.setStatus(BookingStatus.PENDING);
        bookings.saveAndFlush(room);
        mvc.perform(get(path).with(tutor)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentSchedulingAcrossTwoClassesReservesTheStudentsTimeOnce() throws Exception {
        var otherRoom = bookingService.forTutor("tutor2@tutormatch.vn").get(0);
        var start = classroom.today().plusDays(8).atTime(16, 0);
        var gate = new CyclicBarrier(2);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> trySchedule(gate, room.getId(), TEACHER, start));
            var second = pool.submit(() -> trySchedule(gate, otherRoom.getId(), "tutor2@tutormatch.vn", start));
            assertThat(java.util.List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            pool.shutdownNow();
            for (var booking : java.util.List.of(room, otherRoom)) {
                lessons.findByBookingIdOrderByStartsAt(booking.getId()).stream()
                        .filter(l -> l.getStartsAt().equals(start)).forEach(lessons::delete);
            }
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentTrialAcceptanceAndClassroomSchedulingReserveTheStudentsTimeOnce() throws Exception {
        var start = classroom.today().plusDays(1).atTime(9, 0);
        var trial = requestTrialSharingOneParticipant(false, start);
        var gate = new CyclicBarrier(2);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var lesson = pool.submit(() -> trySchedule(gate, room.getId(), TEACHER, start.plusMinutes(30)));
            var acceptance = pool.submit(() -> {
                gate.await(5, TimeUnit.SECONDS);
                try {
                    bookingService.respond(trial.getTutor().getUser().getEmail(), trial.getId(), true);
                    return true;
                } catch (IllegalArgumentException conflict) {
                    assertThat(conflict).hasMessage("Học viên đã có buổi học khác vào giờ này.");
                    return false;
                }
            });
            assertThat(java.util.List.of(lesson.get(15, TimeUnit.SECONDS), acceptance.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            pool.shutdownNow();
            bookings.deleteById(trial.getId());
            lessons.findByBookingIdOrderByStartsAt(room.getId()).stream()
                    .filter(lesson -> lesson.getStartsAt().equals(start.plusMinutes(30))).forEach(lessons::delete);
        }
    }

    @Autowired ClassroomService classroom;

    private boolean trySchedule(CyclicBarrier gate, long id, String email, LocalDateTime start) throws Exception {
        gate.await(5, TimeUnit.SECONDS);
        try {
            classroom.schedule(id, email, "Ôn tập", start, 60);
            return true;
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage()).contains("trùng giờ");
            return false;
        }
    }

    @Test
    void inboxReceiptOnlyClearsMessagesThatWereDisplayed() throws Exception {
        var first = messages.findByBookingIdOrderByIdAsc(room.getId()).get(0);
        send(tutor, "messages", "body", "Tin nhắn đến sau");
        mvc.perform(get(path + "/attention").with(student)).andExpect(jsonPath("$.messages").value(2))
                .andExpect(jsonPath("$.homework").value(1)).andExpect(jsonPath("$.cards").value(2));
        mvc.perform(post(path + "/messages/read").with(student).with(csrf()).param("through", first.getId().toString())
                .accept("application/json")).andExpect(status().isNoContent());
        mvc.perform(get(path + "/attention").with(student)).andExpect(jsonPath("$.messages").value(1));
        mvc.perform(get(path + "/attention").with(tutor)).andExpect(jsonPath("$.messages").value(0))
                .andExpect(jsonPath("$.cards").value(0));
        mvc.perform(get(path + "/attention").with(outsider)).andExpect(status().isNotFound());
    }

    @Test
    void studentConfirmsPastAttendanceAndRatingsReachDiscovery() throws Exception {
        var english = bookingService.forTutor("tutor2@tutormatch.vn").get(0);
        path = "/classes/" + english.getId();
        var history = lessons.findByBookingIdOrderByStartsAt(english.getId());
        mvc.perform(post(path + "/lessons/" + history.get(1).getId() + "/complete").with(student).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        send(student,"lessons/" + history.get(0).getId() + "/complete");
        send(student,"reviews","stars","5","comment","Hướng dẫn dễ hiểu.");
        mvc.perform(get("/tutors")).andExpect(content().string(containsString("1 đánh giá")));
        mvc.perform(post("/student/saved/" + english.getTutor().getId()).with(student).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/student/saved").with(student)).andExpect(content().string(containsString("1 đánh giá")));
    }

    @Test
    void calendarIsScopedAndSupportsWeekNavigation() throws Exception {
        mvc.perform(get("/classes").with(student)).andExpect(model().attribute("calendar",hasSize(7)))
                .andExpect(content().string(containsString("due-event")));
        mvc.perform(get("/classes").with(outsider)).andExpect(content().string(not(containsString("week-event"))));
        mvc.perform(get("/classes").with(student).param("week","1")).andExpect(content().string(not(containsString("week-event"))));
        mvc.perform(get("/classes").with(student).param("week","105")).andExpect(status().isBadRequest());
    }

    @Test
    void repeatedRecallDoublesTheIntervalAndARecallMissResetsIt() throws Exception {
        var card = cards.findByBookingIdOrderByDueDateAscIdAsc(room.getId()).get(0);
        String rate = "cards/" + card.getId() + "/rate";
        card.setIntervalDays(2);
        send(student, rate, "recalled", "true");
        assertThat(card.getDueDate()).isEqualTo(classroom.today().plusDays(4));
        card.setDueDate(classroom.today());
        card.setIntervalDays(16);
        send(student, rate, "recalled", "true");
        assertThat(card.getIntervalDays()).isEqualTo(30);
        card.setDueDate(classroom.today());
        send(student, rate, "recalled", "false");
        assertThat(card.getDueDate()).isEqualTo(classroom.today().plusDays(1));
    }

    @Test
    void inactiveReviewsDisappearAndReviewOrderIsSelectable() throws Exception {
        send(student, "reviews", "stars","5","comment","Giảng rõ");
        mvc.perform(get("/tutors").param("sort","rating")).andExpect(content().string(
                stringContainsInOrder(room.getTutor().getUser().getFullName(),"Phạm Đức Huy")));
        room.getStudent().setEnabled(false);
        mvc.perform(get("/tutors/" + room.getTutor().getId())).andExpect(content().string(not(containsString("Giảng rõ"))));
        mvc.perform(get("/tutors").param("sort","rating"))
                .andExpect(model().attribute("ratings", anEmptyMap()));
    }

    @Test
    void deadlinesRolesAndRequestErrorsProtectExistingRecords() throws Exception {
        var lesson = lessons.findByBookingIdOrderByStartsAt(room.getId()).get(0);
        mvc.perform(post(path + "/lessons/" + lesson.getId() + "/cancel").with(tutor).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        mvc.perform(get(path).param("tab","unknown").with(student)).andExpect(status().isNotFound());
        mvc.perform(post(path + "/messages").with(student).with(csrf())).andExpect(status().isBadRequest());
        var h = assignments.findByBookingIdOrderByDueDateAscIdAsc(room.getId()).get(0);
        String action = "homework/" + h.getId();
        mvc.perform(post(path + "/" + action + "/feedback").with(tutor).with(csrf()).param("feedback","Nhận xét"))
                .andExpect(flash().attributeExists("error"));
        send(student, action + "/submit","answer","Lời giải");
        send(tutor, action + "/feedback","feedback","Đúng");
        mvc.perform(post(path + "/" + action + "/submit").with(student).with(csrf()).param("answer","Đổi"))
                .andExpect(flash().attributeExists("error"));
        assertThat(h.getSubmission()).isEqualTo("Lời giải");
    }

    @Test
    void conflictKeepsDraftAndOvernightLessonsShowBothDates() throws Exception {
        var start = classroom.today().plusDays(2).atTime(19,0);
        mvc.perform(post(path + "/lessons").with(tutor).with(csrf()).param("topic","Giữ nội dung")
                .param("start",start.toString()).param("minutes","45")).andExpect(flash().attribute("draftTopic","Giữ nội dung"))
                .andExpect(flash().attribute("draftStart",start.toString())).andExpect(flash().attribute("draftMinutes",45));
        send(tutor,"lessons","topic","Buổi khuya","start",start.withHour(23).withMinute(30).toString(),"minutes","60");
        mvc.perform(get(path).param("tab","schedule").with(student))
                .andExpect(content().string(containsString("06/12/2026 23:30 – 07/12/2026 00:30")));
    }

    @Autowired StudyEntries studyEntries;
    @Autowired jakarta.persistence.EntityManager entityManager;

    @Test
    void conversationReceiptAndAgendaCountsAreVisibleToTheCorrectParticipant() throws Exception {
        mvc.perform(get("/classes").with(student))
                .andExpect(content().string(containsString("Toán học · 1 tin chưa đọc")))
                .andExpect(content().string(containsString("Toán học · 2 thẻ đến hạn")));
        mvc.perform(get(path + "/conversation").with(outsider)).andExpect(status().isNotFound());
        mvc.perform(get(path + "/conversation").with(tutor)).andExpect(content().string(containsString("Đã gửi")));
        long last = messages.findByBookingIdOrderByIdAsc(room.getId()).get(0).getId();
        mvc.perform(post(path + "/messages/read").with(student).with(csrf()).param("through",Long.toString(last))
                .accept("application/json")).andExpect(status().isNoContent());
        entityManager.clear();
        mvc.perform(get(path + "/conversation").with(tutor)).andExpect(content().string(containsString("Đã xem 16:30")));
        mvc.perform(get("/classes").with(student)).andExpect(content().string(not(containsString("tin chưa đọc"))));
    }

    @Test
    void inactiveClassReleasesTimeAndEditsAreLabelled() throws Exception {
        var english = bookingService.forTutor("tutor2@tutormatch.vn").get(0);
        english.setStatus(BookingStatus.CANCELLED);
        bookings.saveAndFlush(english);
        send(tutor,"lessons","topic","Ôn tập","start",classroom.today().plusDays(2).atTime(19,0).toString(),"minutes","60");
        send(student,"reviews","stars","5","comment","Dễ hiểu");
        send(student,"reviews","stars","5","comment","Dễ hiểu");
        assertThat(reviews.findByBookingId(room.getId()).orElseThrow().getEditedAt()).isNull();
        send(student,"reviews","stars","4","comment","Ví dụ dễ hiểu");
        mvc.perform(get("/tutors/" + room.getTutor().getId())).andExpect(content().string(containsString("Đã sửa 04/12/2026")));
    }

    @Test
    void removingJournalAndFlashcardUpdatesChartAndQueue() throws Exception {
        var entry = studyEntries.findByBookingIdOrderByStudiedOnDescIdDesc(room.getId()).get(0);
        var card = cards.findByBookingIdOrderByDueDateAscIdAsc(room.getId()).get(0);
        mvc.perform(post(path + "/journal/" + entry.getId() + "/remove").with(tutor).with(csrf())).andExpect(status().isForbidden());
        send(student,"journal/" + entry.getId() + "/remove");
        send(student,"cards/" + card.getId() + "/remove");
        mvc.perform(get(path).with(student)).andExpect(content().string(containsString("25 phút")));
        mvc.perform(get("/classes").with(student)).andExpect(content().string(containsString("1 thẻ đến hạn")));
    }

    @Test
    void repeatBookingsRequireMutualAttendanceAndKeepOnePublicVote() throws Exception {
        send(student,"reviews","stars","4","comment","Buổi đầu");
        bookingService.create(LEARNER, room.getTutor().getId(), room.getSubject().getId(), room.getLevel(), "Thứ bảy", "");
        var repeat = bookingService.forTutor(TEACHER).stream().filter(b -> b.getStatus() == BookingStatus.PENDING)
                .findFirst().orElseThrow();
        bookingService.respond(TEACHER, repeat.getId(), true);
        path = "/classes/" + repeat.getId();
        var lesson = ClassroomService.item(new Lesson(), repeat, "Ôn tập", 160);
        lesson.setStartsAt(classroom.now().minusHours(2));
        lesson.setEndsAt(classroom.now().minusHours(1));
        lessons.saveAndFlush(lesson);
        send(student,"lessons/" + lesson.getId() + "/complete");
        assertThat(lesson.isCompleted()).isFalse();
        send(student,"reviews","stars","4","comment","Cập nhật nhận xét từ lớp trước");
        send(tutor,"lessons/" + lesson.getId() + "/complete");
        send(student,"reviews","stars","5","comment","Sau hai buổi");
        var votes = reviews.published(room.getTutor().getId());
        assertThat(votes).singleElement().satisfies(r -> assertThat(r.getStars()).isEqualTo(5));
        mvc.perform(get("/tutors")).andExpect(content().string(containsString("1 đánh giá")));
    }

    @Test
    void historicCompletionStillQualifiesWithoutInventingAttendanceTimes() throws Exception {
        var historic = lessons.findByBookingIdOrderByStartsAt(room.getId()).get(0);
        historic.setTutorConfirmedAt(null);
        historic.setStudentConfirmedAt(null);
        send(student,"reviews","stars","4","comment","Buổi học trước khi nâng cấp");
        assertThat(historic.getTutorConfirmedAt()).isNull();
        assertThat(historic.getStudentConfirmedAt()).isNull();
    }

    @Test
    void weightedOrderingDistinguishesAnEstablishedRatingFromOneVote() {
        var established = new TutorRatings.Rating(4.9, 30);
        var newcomer = new TutorRatings.Rating(5.0, 1);
        assertThat(established.weightedScore()).isGreaterThan(newcomer.weightedScore());
        assertThat(established.average()).isLessThan(newcomer.average());
    }

    @Test
    void viewportReceiptSkipsOlderMessagesOutsideTheViewport() throws Exception {
        send(tutor, "messages", "body", "Tin ở cuối màn hình");
        var thread = messages.findByBookingIdOrderByIdAsc(room.getId());
        long visible = thread.get(thread.size()-1).getId();
        mvc.perform(post(path + "/messages/seen").with(student).with(csrf()).param("ids", Long.toString(visible)))
                .andExpect(status().isNoContent());
        entityManager.clear();
        var refreshed = messages.findByBookingIdOrderByIdAsc(room.getId());
        assertThat(refreshed.get(0).getReadAt()).isNull();
        assertThat(refreshed.get(refreshed.size()-1).getReadAt()).isNotNull();
    }

    private void send(RequestPostProcessor actor, String action, String... params) throws Exception {
        var request = post(path + "/" + action).with(actor).with(csrf());
        for (int i = 0; i < params.length; i += 2) request.param(params[i], params[i + 1]);
        mvc.perform(request).andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("success"));
    }
}
