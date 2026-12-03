package com.example.tutormatch.service;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class MatchingServiceTest {
    @Test void onlyInPersonSearchUsesCity() {
        MatchRepository repo = mock(MatchRepository.class);
        MatchingService service = new MatchingService(repo);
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
}
