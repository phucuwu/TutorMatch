package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClassroomController {
    private final ClassroomService classroom;
    private final BookingService bookings;
    private final com.example.tutormatch.service.SubjectCatalog subjects;
    private final Lessons lessons;
    private final Goals goals;
    private final Assignments assignments;
    private final Messages messages;
    private final StudyEntries studyEntries;
    private final Flashcards flashcards;
    private final TutorReviews reviews;

    @GetMapping
    String agenda(Principal principal, HttpServletRequest request, @RequestParam(defaultValue = "0") int week, Model model) {
        String email = principal.getName();
        if (week < -104 || week > 104) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var start = classroom.today().plusWeeks(week);
        var end = start.plusDays(6);
        var scheduled = lessons.between(email, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        var due = assignments.dueBetween(email, start, end);
        var calendar = start.datesUntil(end.plusDays(1)).map(day -> new AgendaDay(day,
                scheduled.stream().filter(l -> l.getStartsAt().isBefore(day.plusDays(1).atStartOfDay())
                        && l.getEndsAt().isAfter(day.atStartOfDay())).toList(),
                due.stream().filter(h -> h.getDueDate().equals(day)).toList())).toList();
        model.addAttribute("calendar", calendar);
        model.addAttribute("week", week);
        boolean tutor = request.isUserInRole("TUTOR");
        var rooms = tutor ? bookings.forTutor(email) : bookings.forStudent(email);
        var active = rooms.stream().filter(b -> b.getStatus() == BookingStatus.ACCEPTED).toList();
        var ids = active.stream().map(com.example.tutormatch.entity.BookingRequest::getId).toList();
        model.addAttribute("rooms", active);
        model.addAttribute("unread", ids.isEmpty() ? java.util.Map.of() : RoomCount.byRoom(messages.unreadByRoom(ids, !tutor)));
        model.addAttribute("dueCards", tutor || ids.isEmpty() ? java.util.Map.of() : RoomCount.byRoom(flashcards.dueByRoom(ids, classroom.today())));
        model.addAttribute("lessons", lessons.upcoming(email, classroom.now()));
        model.addAttribute("work", assignments.awaitingAction(email));
        model.addAttribute("tutor", tutor);
        model.addAttribute("today", classroom.today());
        return "classroom/agenda";
    }

    public record AgendaDay(LocalDate date, List<Lesson> lessons, List<Homework> homework) {}

    @GetMapping("/{room}/attention")
    @ResponseBody
    ResponseEntity<ClassroomService.Attention> attention(@PathVariable long room, Principal principal) {
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(classroom.attention(room, principal.getName()));
    }

    @GetMapping("/{room}/conversation")
    String conversation(@PathVariable long room, Principal principal, Model model,
                        jakarta.servlet.http.HttpServletResponse response) {
        var booking = classroom.room(room, principal.getName());
        model.addAttribute("room", booking);
        model.addAttribute("tutor", ClassroomService.isTutor(booking, principal.getName()));
        model.addAttribute("messages", messages.findByBookingIdOrderByIdAsc(room));
        model.addAttribute("attention", classroom.attention(room, principal.getName()));
        response.setHeader(HttpHeaders.CACHE_CONTROL, "private, no-store");
        return "classroom/messages :: thread";
    }

    @PostMapping(value = "/{room}/messages/read", produces = "application/json", headers = "Accept=application/json")
    ResponseEntity<Void> acknowledge(@PathVariable long room, Principal principal, @RequestParam long through) {
        classroom.readMessages(room, principal.getName(), through);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{room}/messages/seen")
    ResponseEntity<Void> markSeen(@PathVariable long room, Principal principal, @RequestParam List<Long> ids) {
        classroom.markSeen(room, principal.getName(), ids);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{room}/messages/read")
    String readMessages(@PathVariable long room, Principal principal, @RequestParam long through) {
        classroom.readMessages(room, principal.getName(), through);
        return "redirect:/classes/" + room + "?tab=messages";
    }

    @GetMapping("/{room}")
    String room(@PathVariable long room, @RequestParam(defaultValue = "progress") String tab,
                Principal principal, Model model) {
        var booking = classroom.room(room, principal.getName());
        model.addAttribute("room", booking);
        model.addAttribute("tutor", ClassroomService.isTutor(booking, principal.getName()));
        model.addAttribute("today", classroom.today());
        model.addAttribute("now", classroom.now());
        model.addAttribute("tab", tab);
        model.addAttribute("attention", classroom.attention(room, principal.getName()));
        switch (tab) {
            case "progress" -> model.addAttribute("progress", classroom.progress(room));
            case "schedule" -> model.addAttribute("lessons", lessons.findByBookingIdOrderByStartsAt(room));
            case "goals" -> model.addAttribute("goals", goals.findByBookingIdOrderById(room));
            case "homework" -> model.addAttribute("work", assignments.findByBookingIdOrderByDueDateAscIdAsc(room));
            case "messages" -> model.addAttribute("messages", messages.findByBookingIdOrderByIdAsc(room));
            case "journal" -> model.addAttribute("entries", studyEntries.findByBookingIdOrderByStudiedOnDescIdDesc(room));
            case "cards" -> {
                var cards = flashcards.findByBookingIdOrderByDueDateAscIdAsc(room);
                model.addAttribute("cards", cards);
                model.addAttribute("ready", cards.stream().filter(c -> !c.getDueDate().isAfter(classroom.today())).toList());
            }
            case "review" -> {
                model.addAttribute("eligible", lessons.existsByBookingStudentIdAndBookingTutorIdAndCompletedTrue(
                booking.getStudent().getId(), booking.getTutor().getId()));
                model.addAttribute("review", reviews.findFirstByBookingStudentIdAndBookingTutorIdOrderByIdDesc(
                        booking.getStudent().getId(), booking.getTutor().getId()).orElse(null));
            }
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "classroom/room";
    }

    @GetMapping("/{room}/lessons/{id}.ics")
    ResponseEntity<String> calendar(@PathVariable long room, @PathVariable long id, Principal principal) {
        var booking = classroom.room(room, principal.getName());
        var lesson = lessons.findByBookingIdAndId(room, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "text/calendar;charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tutormatch-" + id + ".ics\"")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store").body(LessonCalendar.export(lesson, subjects.label(booking.getSubject().getName()),
                        booking.getTutor().getUser().getFullName(), booking.getStudent().getFullName()));
    }

    @PostMapping("/{room}/lessons")
    String schedule(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String topic, @RequestParam LocalDateTime start, @RequestParam int minutes) {
        try {
            classroom.schedule(room, principal.getName(), topic, start, minutes);
            flash.addFlashAttribute("success", "Đã thêm buổi học.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
            flash.addFlashAttribute("draftTopic", topic);
            flash.addFlashAttribute("draftStart", start.toString());
            flash.addFlashAttribute("draftMinutes", minutes);
        }
        return "redirect:/classes/" + room + "?tab=schedule";
    }

    @PostMapping("/{room}/lessons/{id}/cancel")
    String cancelLesson(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id) {
        return update(room, "schedule", flash, "Đã hủy buổi học.",
                () -> classroom.cancelLesson(room, principal.getName(), id));
    }

    @PostMapping("/{room}/lessons/{id}/complete")
    String completeLesson(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id) {
        return update(room, "schedule", flash, "Đã ghi nhận xác nhận của bạn.",
                () -> classroom.completeLesson(room, principal.getName(), id));
    }

    @PostMapping("/{room}/goals")
    String addGoal(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String title) {
        return update(room, "goals", flash, "Đã thêm mục tiêu.",
                () -> classroom.addGoal(room, principal.getName(), title));
    }

    @PostMapping("/{room}/goals/{id}")
    String markGoal(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id, @RequestParam boolean achieved) {
        return update(room, "goals", flash, "Đã cập nhật mục tiêu.",
                () -> classroom.markGoal(room, principal.getName(), id, achieved));
    }

    @PostMapping("/{room}/homework")
    String assign(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String title, @RequestParam LocalDate due) {
        return update(room, "homework", flash, "Đã giao bài tập.",
                () -> classroom.assign(room, principal.getName(), title, due));
    }

    @PostMapping("/{room}/homework/{id}/submit")
    String submit(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id, @RequestParam String answer) {
        return update(room, "homework", flash, "Đã lưu bài nộp.",
                () -> classroom.submit(room, principal.getName(), id, answer));
    }

    @PostMapping("/{room}/homework/{id}/feedback")
    String feedback(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id, @RequestParam String feedback) {
        return update(room, "homework", flash, "Đã lưu nhận xét.",
                () -> classroom.feedback(room, principal.getName(), id, feedback));
    }

    @PostMapping("/{room}/messages")
    String post(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String body) {
        return update(room, "messages", flash, "Đã gửi tin nhắn.",
                () -> classroom.post(room, principal.getName(), body));
    }

    @PostMapping("/{room}/journal")
    String study(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String topic, @RequestParam LocalDate date, @RequestParam int minutes) {
        return update(room, "journal", flash, "Đã ghi thời gian tự học.",
                () -> classroom.study(room, principal.getName(), topic, date, minutes));
    }

    @PostMapping("/{room}/cards/{id}/remove")
    String removeCard(@PathVariable long room, @PathVariable long id, Principal principal, RedirectAttributes flash) {
        return update(room, "cards", flash, "Đã xóa thẻ.", () -> classroom.removeCard(room, principal.getName(), id));
    }

    @PostMapping("/{room}/journal/{id}/remove")
    String removeStudy(@PathVariable long room, @PathVariable long id, Principal principal, RedirectAttributes flash) {
        return update(room, "journal", flash, "Đã xóa mục nhật ký.", () -> classroom.removeStudy(room, principal.getName(), id));
    }

    @PostMapping("/{room}/cards")
    String addCard(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam String question, @RequestParam String answer) {
        return update(room, "cards", flash, "Đã thêm thẻ ôn tập.",
                () -> classroom.addCard(room, principal.getName(), question, answer));
    }

    @PostMapping("/{room}/cards/{id}/rate")
    String rateCard(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @PathVariable long id, @RequestParam boolean recalled) {
        return update(room, "cards", flash, "Đã cập nhật ngày ôn tiếp theo.",
                () -> classroom.rateCard(room, principal.getName(), id, recalled));
    }

    @PostMapping("/{room}/reviews")
    String review(@PathVariable long room, Principal principal, RedirectAttributes flash,
                   @RequestParam int stars, @RequestParam String comment) {
        return update(room, "review", flash, "Đã đăng đánh giá trên hồ sơ gia sư.",
                () -> classroom.review(room, principal.getName(), stars, comment));
    }

    private String update(long room, String tab, RedirectAttributes flash, String success, Runnable change) {
        try {
            change.run();
            flash.addFlashAttribute("success", success);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/classes/" + room + "?tab=" + tab;
    }
}
