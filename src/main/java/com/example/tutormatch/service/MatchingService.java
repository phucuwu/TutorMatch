package com.example.tutormatch.service;

import com.example.tutormatch.classroom.ClassroomService;
import com.example.tutormatch.classroom.ClassroomService.Rating;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatchingService {
    private final MatchRepository matches;

    private final ClassroomService classroom;
    private static final Rating UNRATED = new Rating(0, 0);

    public record SearchResults(Map<TutorProfile,List<TutorSubject>> tutors, Map<Long,Rating> ratings) {}

    public SearchResults search(SearchForm form) {
        String city = form.getMode() == TeachingMode.IN_PERSON ? form.getCity() : null;
        List<TutorProfile> profiles = matches.search(form.getSubjectId(), form.getLevel(),
                form.getMinRate(), form.getMaxRate(), form.getMode(),
                city == null || city.isBlank() ? null : city.strip());
        var ratings = classroom.ratings(profiles);
        boolean weighted = "weighted".equals(form.getSort());
        if (weighted || "rating".equals(form.getSort())) {
            profiles = new ArrayList<>(profiles);
            Comparator<TutorProfile> byScore = Comparator.comparingDouble(profile -> {
                var rating = ratings.getOrDefault(profile.getId(), UNRATED);
                return weighted ? rating.weightedScore() : rating.average();
            });
            profiles.sort(byScore.reversed());
        }
        return new SearchResults(withOfferings(profiles), ratings);
    }

    public Set<Long> savedIds(String email) {
        return matches.savedIds(email);
    }

    public Map<TutorProfile,List<TutorSubject>> saved(String email) {
        return withOfferings(matches.savedProfiles(email));
    }

    private Map<TutorProfile,List<TutorSubject>> withOfferings(List<TutorProfile> profiles) {
        Map<TutorProfile,List<TutorSubject>> results = new LinkedHashMap<>();
        for (TutorProfile profile : profiles) results.put(profile, new ArrayList<>());
        if (!profiles.isEmpty()) {
            for (TutorSubject pair : matches.subjectsFor(profiles)) {
                results.get(pair.getTutorProfile()).add(pair);
            }
        }
        return results;
    }
}
