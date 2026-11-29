package com.academiax.enrollment.repository;

import com.academiax.enrollment.entity.Enrollment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, String> {
    List<Enrollment> findByStudentId(String studentId);
    boolean existsByStudentIdAndCourseIdAndStatusNot(String studentId, String courseId, String status);
    List<Enrollment> findByStatusOrderByPriorityDescCreatedAtAscIdAsc(String status);
    List<Enrollment> findByCourseIdAndStatusOrderByPriorityDescCreatedAtAscIdAsc(String courseId, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Enrollment e where e.id = :id")
    Optional<Enrollment> lockById(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Enrollment e where e.courseId = :courseId and e.status = 'WAITLISTED' order by e.priority desc, e.createdAt asc, e.id asc")
    List<Enrollment> lockWaitlistedForCourse(@Param("courseId") String courseId, org.springframework.data.domain.Pageable pageable);
}
