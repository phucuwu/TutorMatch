package com.example.tutormatch.service;

import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortlistService {
    private final TutorAccountQueries accounts;
    private final TutorProfileService profiles;

    private final MatchRepository matches;

    @Transactional(readOnly = true)
    public boolean isSaved(String email, Long id) {
        return matches.isSaved(email, id);
    }

    @Transactional(readOnly = true)
    public long unavailableCount(String email) {
        return matches.unavailableIds(email).size();
    }

    public void clearUnavailable(String email) {
        User student = accounts.lockByEmail(email).orElseThrow();
        var unavailable = matches.unavailableIds(email);
        student.getSavedTutors().removeIf(profile -> unavailable.contains(profile.getId()));
    }

    public void save(String email, Long id) {
        User student = accounts.lockByEmail(email).orElseThrow();
        student.getSavedTutors().add(profiles.viewProfile(id, false));
    }

    public void remove(String email, Long id) {
        User student = accounts.lockByEmail(email).orElseThrow();
        student.getSavedTutors().removeIf(profile -> profile.getId().equals(id));
    }
}
