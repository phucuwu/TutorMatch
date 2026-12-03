package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Subject;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminSubjectQueries extends Repository<Subject, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            select case when exists (select ts.id from TutorSubject ts where ts.subject.id = :id)
                         or exists (select b.id from BookingRequest b where b.subject.id = :id)
                   then true else false end
            from Subject s where s.id = :id
            """)
    boolean isUsed(@Param("id") Long id);
}
