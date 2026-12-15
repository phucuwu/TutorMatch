package com.example.tutormatch.service;

import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.repository.SubjectRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubjectCatalog {
    private static final Locale VI = Locale.forLanguageTag("vi");
    private static final List<String> DEFAULT_SUBJECTS = List.of(
            "Math", "Physics", "Chemistry", "Biology", "English", "Literature", "History", "Computer Science");
    private final SubjectRepository subjects;
    private final MessageSource messages;

    public List<Subject> ensureDefaultSubjects() {
        return DEFAULT_SUBJECTS.stream().map(name -> subjects.findByName(name).orElseGet(() -> {
            Subject subject = new Subject();
            subject.setName(name);
            return subjects.save(subject);
        })).toList();
    }

    public List<Subject> all() {
        var catalog = subjects.findAll();
        catalog.sort(Comparator.comparing(s -> label(s.getName()), Collator.getInstance(VI)));
        return catalog;
    }

    public String label(String name) {
        return messages.getMessage("subject." + name, null, name, VI);
    }
}
