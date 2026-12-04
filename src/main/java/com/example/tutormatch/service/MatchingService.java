package com.example.tutormatch.service;

import com.example.tutormatch.classroom.TutorRatings;
import com.example.tutormatch.classroom.TutorRatings.Rating;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatchingService {
    private final MatchRepository matches;

    private final TutorRatings tutorRatings;
    private static final Rating UNRATED = new Rating(0, 0);

    public record SearchResults(Map<TutorProfile,List<TutorSubject>> tutors, Map<Long,Rating> ratings) {}

    public SearchResults search(SearchForm form) {
        String city = form.getMode() == TeachingMode.IN_PERSON ? form.getCity() : null;
        List<TutorProfile> profiles = matches.search(form.getSubjectId(), form.getLevel(),
                form.getMinRate(), form.getMaxRate(), form.getMode(),
                city == null || city.isBlank() ? null : city.strip());
        var ratings = tutorRatings.ratings(profiles);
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

    /**
     * For a search with no results, tries removing one filter at a time and reports each change that
     * would produce matches. Subject is never dropped because it is the student's core intent.
     */
    public List<Alternative> alternatives(SearchForm form) {
        List<Alternative> alternatives = new ArrayList<>();
        tryWithout(form, "Bỏ mức học phí tối đa", f -> f.setMaxRate(null), form.getMaxRate() != null, alternatives);
        tryWithout(form, "Bỏ mức học phí tối thiểu", f -> f.setMinRate(null), form.getMinRate() != null, alternatives);
        boolean cityApplies = form.getMode() == TeachingMode.IN_PERSON && form.getCity() != null && !form.getCity().isBlank();
        tryWithout(form, "Bỏ lọc thành phố", f -> f.setCity(null), cityApplies, alternatives);
        tryWithout(form, "Học trực tuyến thay vì trực tiếp", f -> { f.setMode(TeachingMode.ONLINE); f.setCity(null); },
                form.getMode() == TeachingMode.IN_PERSON, alternatives);
        tryWithout(form, "Bỏ lọc hình thức học", f -> { f.setMode(null); f.setCity(null); },
                form.getMode() == TeachingMode.ONLINE, alternatives);
        tryWithout(form, "Xem mọi cấp học", f -> f.setLevel(null), form.getLevel() != null, alternatives);
        return alternatives;
    }

    private void tryWithout(SearchForm original, String label, Consumer<SearchForm> change, boolean applies,
                            List<Alternative> into) {
        if (!applies) return;
        SearchForm relaxed = copy(original);
        change.accept(relaxed);
        int count = search(relaxed).tutors().size();
        if (count > 0) into.add(new Alternative(label, count, query(relaxed)));
    }

    private static SearchForm copy(SearchForm form) {
        SearchForm copy = new SearchForm();
        copy.setSubjectId(form.getSubjectId());
        copy.setLevel(form.getLevel());
        copy.setMinRate(form.getMinRate());
        copy.setMaxRate(form.getMaxRate());
        copy.setMode(form.getMode());
        copy.setCity(form.getCity());
        copy.setSort(form.getSort());
        return copy;
    }

    /** Form-encodes each value, so a literal "+" in a city survives as %2B. */
    public static String query(SearchForm form) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("subjectId", form.getSubjectId());
        values.put("level", form.getLevel());
        values.put("mode", form.getMode());
        values.put("minRate", form.getMinRate() == null ? null : form.getMinRate().toPlainString());
        values.put("maxRate", form.getMaxRate() == null ? null : form.getMaxRate().toPlainString());
        values.put("city", form.getCity() == null || form.getCity().isBlank() ? null : form.getCity().strip());
        values.put("sort", form.getSort());
        StringJoiner params = new StringJoiner("&");
        values.forEach((key, value) -> {
            if (value != null) {
                params.add(key + "=" + URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
            }
        });
        return params.toString();
    }

    public record Alternative(String label, int count, String query) {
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
