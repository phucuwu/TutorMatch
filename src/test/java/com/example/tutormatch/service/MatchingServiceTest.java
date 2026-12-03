package com.example.tutormatch.service;
import com.example.tutormatch.classroom.ClassroomService;
import com.example.tutormatch.dto.SearchForm;
import java.util.List;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class MatchingServiceTest {
    @Test void onlyInPersonSearchUsesCity() {
        MatchRepository repo = mock(MatchRepository.class);
        MatchingService service = new MatchingService(repo, mock(ClassroomService.class));
        SearchForm form = new SearchForm();
        form.setSubjectId(3L);
        form.setLevel(Level.UNIVERSITY);
        form.setCity("  Hà Nội ");
        form.setMode(TeachingMode.ONLINE);
        service.search(form);
        verify(repo).search(3L, Level.UNIVERSITY, null, null, TeachingMode.ONLINE, null);
        form.setMode(TeachingMode.IN_PERSON);
        service.search(form);
        verify(repo).search(3L, Level.UNIVERSITY, null, null, TeachingMode.IN_PERSON, "Hà Nội");
    }

    @Test void unratedProfileStartsAtNeutralOnlyInWeightedRanking() {
        var repo = mock(MatchRepository.class);
        var classroom = mock(ClassroomService.class);
        var service = new MatchingService(repo, classroom);
        var poorlyRated = new TutorProfile();
        poorlyRated.setId(1L);
        var unrated = new TutorProfile();
        unrated.setId(2L);
        var profiles = List.of(poorlyRated, unrated);
        when(repo.search(null, null, null, null, null, null)).thenReturn(profiles);
        when(classroom.ratings(profiles)).thenReturn(Map.of(1L, new ClassroomService.Rating(1, 1)));
        var form = new SearchForm();
        form.setSort("weighted");
        assertThat(service.search(form).tutors().keySet()).containsExactly(unrated, poorlyRated);
        form.setSort("rating");
        assertThat(service.search(form).tutors().keySet()).containsExactly(poorlyRated, unrated);
    }
}
