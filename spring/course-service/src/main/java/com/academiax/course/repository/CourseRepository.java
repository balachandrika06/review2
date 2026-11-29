package com.academiax.course.repository;

import com.academiax.course.entity.Course;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CourseRepository extends JpaRepository<Course, String> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, String id);

    @Modifying
    @Transactional
    @Query("update Course c set c.reserved = c.reserved + 1, c.availableSeats = c.availableSeats - 1 where c.id = :id and c.status = 'ACTIVE' and c.availableSeats > 0 and c.deadline >= :today")
    int reserveSeat(@Param("id") String id, @Param("today") LocalDate today);

    @Modifying
    @Transactional
    @Query("update Course c set c.reserved = case when c.reserved > 0 then c.reserved - 1 else 0 end, c.availableSeats = case when c.availableSeats < c.capacity then c.availableSeats + 1 else c.capacity end where c.id = :id and c.availableSeats < c.capacity")
    int releaseSeat(@Param("id") String id);
}
