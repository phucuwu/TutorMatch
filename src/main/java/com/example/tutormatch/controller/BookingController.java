package com.example.tutormatch.controller;
import com.example.tutormatch.service.BookingService;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.service.CalendarExport;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

@Controller
public class BookingController {
    private final BookingService bookings;
    private final CalendarExport calendar;

    public BookingController(BookingService bookings, CalendarExport calendar) {
        this.bookings = bookings;
        this.calendar = calendar;
    }

    @GetMapping("/bookings/{id}/calendar.ics")
    ResponseEntity<String> calendar(@PathVariable Long id, Principal principal) {
        String ics = calendar.icsFor(bookings.participantTrial(principal.getName(), id));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("hoc-thu-" + id + ".ics").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(new MediaType("text", "calendar", java.nio.charset.StandardCharsets.UTF_8))
                .body(ics);
    }

    @GetMapping("/student/requests")
    String studentRequests(Principal principal, Model model) {
        model.addAttribute("bookings", bookings.forStudent(principal.getName()));
        model.addAttribute("now", bookings.now());
        return "student/requests";
    }

    @PostMapping("/student/requests")
    String request(@RequestParam Long tutorId, @RequestParam String offering,
                   @RequestParam(defaultValue = "") String preferredSchedule,
                   @RequestParam(defaultValue = "") String message,
                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate proposedDate,
                   @RequestParam(required = false) Integer proposedHour,
                   Principal principal, RedirectAttributes flash) {
        try {
            String[] parts = offering.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Hãy chọn môn học và cấp học.");
            }
            Long subjectId;
            Level level;
            try {
                subjectId = Long.valueOf(parts[0]);
                level = Level.valueOf(parts[1]);
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Hãy chọn môn học và cấp học.");
            }
            LocalDateTime proposedStart = null;
            if (proposedDate != null || proposedHour != null) {
                if (proposedDate == null || proposedHour == null || proposedHour < 0 || proposedHour > 23) {
                    throw new IllegalArgumentException("Hãy chọn cả ngày và giờ học thử.");
                }
                proposedStart = LocalDateTime.of(proposedDate, LocalTime.of(proposedHour, 0));
            }
            bookings.create(principal.getName(), tutorId, subjectId, level, preferredSchedule, message, proposedStart);
            flash.addFlashAttribute("success", "Đã gửi yêu cầu học.");
            return "redirect:/student/requests";
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
            return "redirect:/tutors/" + tutorId;
        }
    }

    @PostMapping("/student/requests/{id}/cancel")
    String cancel(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            bookings.cancel(principal.getName(), id);
            flash.addFlashAttribute("success", "Đã hủy yêu cầu.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/student/requests";
    }

    @PostMapping("/student/requests/{id}/attended")
    String attended(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return studentAction(flash, "Đã xác nhận buổi học. Bạn có thể đánh giá gia sư.",
                () -> bookings.confirmAttendance(principal.getName(), id));
    }

    @PostMapping("/student/requests/{id}/review")
    String review(@PathVariable Long id, @RequestParam int rating, @RequestParam(defaultValue = "") String comment,
                  Principal principal, RedirectAttributes flash) {
        return studentAction(flash, "Cảm ơn bạn đã đánh giá.",
                () -> bookings.review(principal.getName(), id, rating, comment));
    }

    private String studentAction(RedirectAttributes flash, String message, Runnable action) {
        try {
            action.run();
            flash.addFlashAttribute("success", message);
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/student/requests";
    }

    @PostMapping("/tutor/requests/{id}/recap")
    String recap(@PathVariable Long id, @RequestParam String covered, @RequestParam(defaultValue = "") String homework,
                 Principal principal, RedirectAttributes flash) {
        try {
            bookings.recap(principal.getName(), id, covered, homework);
            flash.addFlashAttribute("success", "Đã lưu tóm tắt buổi học.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard";
    }

    @PostMapping("/tutor/requests/{id}/accept")
    String accept(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return respond(id, principal, flash, true, "Đã chấp nhận yêu cầu.");
    }

    @PostMapping("/tutor/requests/{id}/decline")
    String decline(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return respond(id, principal, flash, false, "Đã từ chối yêu cầu.");
    }

    private String respond(Long id, Principal principal, RedirectAttributes flash, boolean accept, String message) {
        try {
            bookings.respond(principal.getName(), id, accept);
            flash.addFlashAttribute("success", message);
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard";
    }
}
