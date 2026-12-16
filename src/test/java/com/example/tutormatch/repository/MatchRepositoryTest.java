package com.example.tutormatch.repository;
import com.example.tutormatch.entity.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MatchRepositoryTest {
    @Autowired MatchRepository matches;
    @Autowired TestEntityManager db;

    @Test void searchRequiresVisibleProfileAndMatchingPairAndOrdersCompatibleRates() {
        Subject math = new Subject();
        math.setName("Math");
        db.persist(math);
        TutorProfile cheap = tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.BOTH, 90000);
        TutorProfile dear = tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.IN_PERSON, 120000);
        tutor(math, ApprovalStatus.PENDING, true, TeachingMode.BOTH, 80000);
        tutor(math, ApprovalStatus.APPROVED, false, TeachingMode.BOTH, 70000);
        tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.ONLINE, 95000);
        assertThat(matches.search(math.getId(), Level.SECONDARY, null, null, TeachingMode.IN_PERSON, "cầu giấy"))
            .containsExactly(cheap, dear);
        assertThat(matches.search(math.getId(), Level.SECONDARY, new BigDecimal("100000"), null, null, null))
            .containsExactly(dear);
        assertThat(matches.search(math.getId(), Level.HIGH_SCHOOL, null, null, null, null)).isEmpty();
    }

    @Test void countsEachVisibleTutorOnceAcrossMatchingLevels() {
        Subject math = new Subject();
        math.setName("Math");
        db.persist(math);
        TutorProfile tutor = tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.BOTH, 90000);
        TutorSubject secondLevel = new TutorSubject();
        secondLevel.setTutorProfile(tutor);
        secondLevel.setSubject(math);
        secondLevel.setLevel(Level.HIGH_SCHOOL);
        db.persist(secondLevel);
        tutor(math, ApprovalStatus.PENDING, true, TeachingMode.BOTH, 80000);
        tutor(math, ApprovalStatus.APPROVED, false, TeachingMode.BOTH, 70000);

        assertThat(matches.countMatches(math.getId(), null, null, null, TeachingMode.ONLINE, null)).isOne();
        assertThat(matches.countMatches(math.getId(), null, null, BigDecimal.valueOf(85000), null, null)).isZero();
    }

    private TutorProfile tutor(Subject subject, ApprovalStatus status, boolean enabled, TeachingMode mode, int rate) {
        User user = new User();
        user.setRole(Role.TUTOR);
        user.setEmail(rate + "@example.vn");
        user.setFullName("Nguyễn An");
        user.setPasswordHash("test");
        user.setEnabled(enabled);
        db.persist(user);
        TutorProfile tutor = new TutorProfile();
        tutor.setUser(user);
        tutor.setDistrict("Cầu Giấy");
        tutor.setApprovalStatus(status);
        tutor.setTeachingMode(mode);
        tutor.setHourlyRate(BigDecimal.valueOf(rate));
        db.persist(tutor);
        TutorSubject pair = new TutorSubject();
        pair.setTutorProfile(tutor);
        pair.setSubject(subject);
        pair.setLevel(Level.SECONDARY);
        db.persistAndFlush(pair);
        return tutor;
    }
}
