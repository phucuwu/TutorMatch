package com.example.tutormatch.service;

import com.example.tutormatch.entity.TutorAvailability;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.TutorAvailabilityRepository;
import java.time.DayOfWeek;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityService {
    public static final int MAX_SLOTS = 21;

    private final TutorAvailabilityRepository slots;
    private final TutorProfileService profiles;
    private final TutorAccountQueries accounts;

    @Transactional(readOnly = true)
    public List<TutorAvailability> forProfile(Long profileId) {
        return slots.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(profileId);
    }

    public void add(String email, DayOfWeek day, int startHour, int endHour) {
        TutorProfile profile = ownProfile(email);
        if (day == null || startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu, trong khoảng 0:00 đến 24:00.");
        }
        List<TutorAvailability> existing = forProfile(profile.getId());
        if (existing.size() >= MAX_SLOTS) {
            throw new IllegalArgumentException("Bạn chỉ có thể thêm tối đa " + MAX_SLOTS + " khung giờ.");
        }
        boolean overlaps = existing.stream().anyMatch(slot -> slot.getDayOfWeek() == day
                && startHour < slot.getEndHour() && slot.getStartHour() < endHour);
        if (overlaps) {
            throw new IllegalArgumentException("Khung giờ này trùng với một khung giờ đã có trong ngày.");
        }
        TutorAvailability slot = new TutorAvailability();
        slot.setTutorProfile(profile);
        slot.setDayOfWeek(day);
        slot.setStartHour(startHour);
        slot.setEndHour(endHour);
        slots.save(slot);
    }

    public void remove(String email, Long slotId) {
        TutorProfile profile = ownProfile(email);
        TutorAvailability slot = slots.findById(slotId)
                .filter(found -> found.getTutorProfile().getId().equals(profile.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        slots.delete(slot);
    }

    private TutorProfile ownProfile(String email) {
        // Serialize edits per tutor so two concurrent submissions cannot create overlapping hours.
        accounts.lockByEmail(email);
        TutorProfile profile = profiles.ownProfile(email);
        if (profile == null) {
            throw new IllegalArgumentException("Hãy tạo hồ sơ trước khi thêm giờ dạy.");
        }
        return profile;
    }
}
