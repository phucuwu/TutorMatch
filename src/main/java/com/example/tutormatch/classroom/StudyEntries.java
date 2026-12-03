package com.example.tutormatch.classroom;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

interface StudyEntries extends ClassroomRepository<StudyEntry> {
    List<StudyEntry> findByBookingIdOrderByStudiedOnDescIdDesc(long bookingId);

    @Query("select distinct e.studiedOn from StudyEntry e where e.booking.id = :room and e.studiedOn <= :today order by e.studiedOn desc")
    List<LocalDate> studyDates(long room, LocalDate today);

    interface DailyMinutes {
        LocalDate getDate();
        Long getMinutes();
    }

    @Query("""
            select e.studiedOn as date, sum(e.minutes) as minutes from StudyEntry e
            where e.booking.id = :room and e.studiedOn between :start and :endDate group by e.studiedOn
            """)
    List<DailyMinutes> dailyTotals(long room, LocalDate start, LocalDate endDate);
}
