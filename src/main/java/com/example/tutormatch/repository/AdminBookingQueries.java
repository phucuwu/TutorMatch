package com.example.tutormatch.repository;

import java.util.List;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminBookingQueries extends Repository<BookingRequest, Long> {
    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    @Query("select b from BookingRequest b where (:status is null or b.status = :status)")
    Page<BookingRequest> list(@Param("status") BookingStatus status, Pageable pageable);

    @Query("select b.status as status, count(b) as total from BookingRequest b group by b.status")
    List<StatusCount> countByStatus();

    interface StatusCount {
        BookingStatus getStatus();
        long getTotal();
    }
}
