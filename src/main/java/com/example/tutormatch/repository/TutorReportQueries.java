package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface TutorReportQueries extends Repository<TutorProfile, Long> {
    @Query("""
            select t.id as tutorId, u.fullName as name, u.email as email, t.approvalStatus as approvalStatus,
                   count(b) as requests,
                   coalesce(sum(case when b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED then 1 else 0 end), 0) as accepted,
                   coalesce(sum(case when b.status = com.example.tutormatch.entity.BookingStatus.DECLINED then 1 else 0 end), 0) as declined,
                   coalesce(sum(case when b.attendanceConfirmedAt is not null then 1 else 0 end), 0) as attended,
                   avg(b.rating) as averageRating, count(b.rating) as ratings
            from TutorProfile t join t.user u left join BookingRequest b on b.tutor = t
            group by t.id, u.fullName, u.email, t.approvalStatus
            order by count(b) desc, t.id
            """)
    List<Row> performance();

    interface Row {
        Long getTutorId();
        String getName();
        String getEmail();
        com.example.tutormatch.entity.ApprovalStatus getApprovalStatus();
        Long getRequests();
        Long getAccepted();
        Long getDeclined();
        Long getAttended();
        Double getAverageRating();
        Long getRatings();

        /** Share of answered requests that were accepted, or null when none were answered. */
        default Integer getAcceptanceRate() {
            long answered = getAccepted() + getDeclined();
            return answered == 0 ? null : (int) Math.round(100.0 * getAccepted() / answered);
        }
    }
}
