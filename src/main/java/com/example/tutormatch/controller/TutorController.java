package com.example.tutormatch.controller;
import com.example.tutormatch.classroom.ClassroomService;
import com.example.tutormatch.service.TutorProfileService;
import com.example.tutormatch.dto.TutorProfileForm;
import com.example.tutormatch.service.CvStorage;
import com.example.tutormatch.service.BookingService;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorProfile;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.DayOfWeek;
import com.example.tutormatch.service.AvailabilityService;
import com.example.tutormatch.service.RatingService;
import com.example.tutormatch.service.ShortlistService;

@Controller
public class TutorController {
    private final TutorProfileService profiles;
    private final BookingService bookings;
    private final CvStorage cvStorage;

    private final ShortlistService shortlist;
    private final AvailabilityService availability;
    private final RatingService ratings;
    private final ClassroomService classroom;

    public TutorController(TutorProfileService profiles, BookingService bookings, CvStorage cvStorage,
                           ShortlistService shortlist, AvailabilityService availability, RatingService ratings,
                           ClassroomService classroom) {
        this.classroom = classroom;
        this.ratings = ratings;
        this.shortlist = shortlist;
        this.availability = availability;
        this.profiles = profiles;
        this.bookings = bookings;
        this.cvStorage = cvStorage;
    }

    @GetMapping("/tutor/dashboard")
    String dashboard(Principal principal, Model model) {
        TutorProfile profile = profiles.ownProfile(principal.getName());
        model.addAttribute("profile", profile);
        model.addAttribute("bookings", bookings.forTutor(principal.getName()));
        model.addAttribute("availability", profile == null ? java.util.List.of() : availability.forProfile(profile.getId()));
        model.addAttribute("days", DayOfWeek.values());
        model.addAttribute("now", bookings.now());
        model.addAttribute("reviewHistory", profiles.ownReviewHistory(principal.getName()));
        model.addAttribute("rating", profile == null ? RatingService.Summary.NONE : ratings.summary(profile.getId()));
        return "tutor/dashboard";
    }

    @PostMapping("/tutor/intake")
    String setIntake(@RequestParam boolean accepting, Principal principal, RedirectAttributes flash) {
        try {
            profiles.setAcceptingRequests(principal.getName(), accepting);
            flash.addFlashAttribute("success", accepting ? "Đã mở lại nhận học viên mới." : "Đã tạm ngừng nhận học viên mới.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard";
    }

    @PostMapping("/tutor/availability")
    String addAvailability(@RequestParam DayOfWeek dayOfWeek, @RequestParam int startHour, @RequestParam int endHour,
                           Principal principal, RedirectAttributes flash) {
        try {
            availability.add(principal.getName(), dayOfWeek, startHour, endHour);
            flash.addFlashAttribute("success", "Đã thêm giờ dạy.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard#gio-day";
    }

    @PostMapping("/tutor/availability/{id}/delete")
    String removeAvailability(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            availability.remove(principal.getName(), id);
            flash.addFlashAttribute("success", "Đã xóa giờ dạy.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard#gio-day";
    }

    @GetMapping("/tutor/profile")
    String edit(Principal principal, Model model) {
        TutorProfile profile = profiles.ownProfile(principal.getName());
        TutorProfileForm form = new TutorProfileForm();
        if (profile != null) {
            form.setBio(profile.getBio());
            form.setEducation(profile.getEducation());
            form.setExperience(profile.getExperience());
            form.setYearsExperience(profile.getYearsExperience());
            form.setHourlyRate(profile.getHourlyRate());
            form.setTeachingMode(profile.getTeachingMode());
            form.setDistrict(profile.getDistrict());
            profiles.offerings(profile.getId()).forEach(offering -> {
                TutorProfileForm.OfferingRow row = new TutorProfileForm.OfferingRow();
                row.setSubjectId(offering.getSubject().getId());
                row.setLevel(offering.getLevel());
                form.getOfferings().add(row);
            });
        }
        model.addAttribute("profileForm", form);
        return editPage(form, model, profile);
    }

    @PostMapping("/tutor/profile")
    String save(@Valid @ModelAttribute("profileForm") TutorProfileForm form, BindingResult validation,
                @RequestParam(required = false) MultipartFile cv, Principal principal,
                Model model, RedirectAttributes flash) {
        if (validation.hasErrors()) {
            return editPage(form, model, profiles.ownProfile(principal.getName()));
        }
        try {
            profiles.save(principal.getName(), form, cv);
        } catch (IllegalArgumentException error) {
            validation.reject("profile.invalid", error.getMessage());
            return editPage(form, model, profiles.ownProfile(principal.getName()));
        }
        flash.addFlashAttribute("success", "Đã gửi hồ sơ để quản trị viên duyệt.");
        return "redirect:/tutor/dashboard";
    }

    @GetMapping({"/tutors/{id}", "/student/book/{id}"})
    String show(@PathVariable Long id, @RequestParam(required = false) String offering, HttpServletRequest request, Model model) {
        boolean saved = request.isUserInRole("STUDENT") && shortlist.isSaved(request.getUserPrincipal().getName(), id);
        model.addAttribute("saved", saved);
        model.addAttribute("selectedOffering", offering);
        TutorProfile profile = profiles.viewProfile(id, false);
        model.addAttribute("profile", profile);
        var reviews = classroom.publicReviews(id);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageStars", reviews.stream().mapToInt(r -> r.getStars()).average().orElse(0));
        model.addAttribute("offerings", profiles.offerings(id));
        model.addAttribute("availability", availability.forProfile(id));
        model.addAttribute("rating", ratings.summary(id));
        java.time.LocalDateTime now = bookings.now();
        model.addAttribute("trialMinDate", now.toLocalDate());
        model.addAttribute("trialMaxDate", now.plusDays(BookingService.MAX_DAYS_AHEAD).toLocalDate());
        model.addAttribute("trialReviews", ratings.recentReviews(id));
        return "tutor/public-profile";
    }

    @GetMapping("/tutor/profile/cv")
    ResponseEntity<Resource> ownCv(Principal principal) {
        var profile = profiles.ownProfile(principal.getName());
        return profile == null ? ResponseEntity.notFound().build() : downloadCv(profile);
    }

    @GetMapping("/tutors/{id}/cv")
    ResponseEntity<Resource> download(@PathVariable Long id, HttpServletRequest request) {
        return downloadCv(profiles.viewProfile(id, request.isUserInRole("ADMIN")));
    }

    private ResponseEntity<Resource> downloadCv(TutorProfile profile) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("cv.pdf").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.APPLICATION_PDF)
                .body(cvStorage.load(profile.getCvFilePath()));
    }

    private String editPage(TutorProfileForm form, Model model, TutorProfile profile) {
        model.addAttribute("hasCv", profile != null && profile.getCvFilePath() != null);
        if (form.getOfferings().isEmpty()) {
            form.getOfferings().add(new TutorProfileForm.OfferingRow());
        }
        model.addAttribute("subjects", profiles.catalog());
        model.addAttribute("levels", Level.values());
        model.addAttribute("modes", TeachingMode.values());
        return "tutor/profile-form";
    }
}
