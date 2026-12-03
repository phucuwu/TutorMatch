package com.example.tutormatch.classroom;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
interface ClassroomRepository<T extends ClassroomItem> extends JpaRepository<T, Long> {
    Optional<T> findByBookingIdAndId(long bookingId, long id);
}
