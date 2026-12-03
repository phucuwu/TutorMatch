package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminUserQueries extends Repository<User, Long> {
    long countByRole(Role role);

    @Query("""
            select u from User u
            where (:role is null or u.role = :role)
            and (lower(u.fullName) like :pattern escape '!' or lower(u.email) like :pattern escape '!')
            """)
    Page<User> search(@Param("pattern") String pattern, @Param("role") Role role, Pageable pageable);
}
