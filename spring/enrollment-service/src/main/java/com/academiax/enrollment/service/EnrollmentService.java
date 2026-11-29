package com.academiax.enrollment.service;

import com.academiax.enrollment.dto.CreateEnrollmentRequest;
import com.academiax.enrollment.entity.Enrollment;
import com.academiax.enrollment.repository.EnrollmentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EnrollmentService {
    private final EnrollmentRepository repository;
    private final RestClient courseClient;
    private final String internalToken;

    public EnrollmentService(EnrollmentRepository repository, RestClient courseClient,
            @Value("${INTERNAL_SERVICE_TOKEN:local-demo-internal-token-change-me}") String internalToken) {
        this.repository = repository;
        this.courseClient = courseClient;
        this.internalToken = internalToken;
    }

    public synchronized Enrollment create(CreateEnrollmentRequest request, String studentId) {
        if (repository.existsByStudentIdAndCourseIdAndStatusNot(studentId, request.courseId(), "CANCELLED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have an active enrollment for this course");
        }

        Map<?, ?> course = getCourse(request.courseId());
        ensureEnrollmentOpen(course);
        boolean seatReserved = number(course.get("availableSeats")) > 0;
        if (seatReserved) {
            try {
                course = reserveCourse(request.courseId());
            } catch (RuntimeException reservationError) {
                course = getCourse(request.courseId());
                ensureEnrollmentOpen(course);
                if (number(course.get("availableSeats")) > 0) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not reserve a course seat", reservationError);
                }
                seatReserved = false;
            }
        }

        Enrollment enrollment = new Enrollment(UUID.randomUUID().toString(), studentId, request.courseId(),
                String.valueOf(course.get("title")), seatReserved ? "PENDING_PAYMENT" : "WAITLISTED",
                decimal(course.get("tuition")), Instant.now());
        try {
            return repository.save(enrollment);
        } catch (RuntimeException error) {
            if (seatReserved) releaseCourse(request.courseId());
            throw error;
        }
    }

    public List<Enrollment> mine(String studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<Enrollment> waitlist(String courseId) {
        return courseId == null || courseId.isBlank()
                ? repository.findByStatusOrderByPriorityDescCreatedAtAscIdAsc("WAITLISTED")
                : repository.findByCourseIdAndStatusOrderByPriorityDescCreatedAtAscIdAsc(courseId, "WAITLISTED");
    }

    @Transactional
    public Enrollment updatePriority(String id, int priority) {
        Enrollment current = lockById(id);
        if (!"WAITLISTED".equals(current.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Priority can only be changed while an enrollment is waitlisted");
        }
        Enrollment updated = copy(current, current.status(), priority);
        return repository.save(updated);
    }

    @Transactional
    public Enrollment allocateNextWaitlisted(String courseId) {
        List<Enrollment> queue = repository.lockWaitlistedForCourse(courseId, PageRequest.of(0, 1));
        if (queue.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No students are waitlisted for this course");
        }
        Enrollment candidate = queue.get(0);
        Map<?, ?> course = getCourse(courseId);
        ensureEnrollmentOpen(course);
        if (number(course.get("availableSeats")) <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No available seat to allocate");
        }
        try {
            reserveCourse(courseId);
        } catch (org.springframework.web.client.HttpClientErrorException.Conflict error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No available seat to allocate", error);
        } catch (RuntimeException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not reserve a course seat", error);
        }
        try {
            return repository.saveAndFlush(copy(candidate, "PENDING_PAYMENT", candidate.priority()));
        } catch (RuntimeException error) {
            releaseCourse(courseId);
            throw error;
        }
    }

    public Enrollment getOwned(String id, String studentId) {
        Enrollment enrollment = find(id);
        if (!enrollment.studentId().equalsIgnoreCase(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this enrollment");
        }
        return enrollment;
    }

    public Enrollment find(String id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    private Enrollment lockById(String id) {
        return repository.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    @Transactional
    public Enrollment paymentResult(String id, String studentId, String status) {
        Enrollment enrollment = lockById(id);
        if (!enrollment.studentId().equalsIgnoreCase(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Enrollment owner mismatch");
        }
        if ("CANCELLED".equals(enrollment.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancelled enrollment cannot be paid");
        }
        if ("SUCCESS".equals(status)) {
            if ("PAID".equals(enrollment.status())) return enrollment;
            if (!"PENDING_PAYMENT".equals(enrollment.status())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment is not awaiting payment");
            }
            return repository.save(copy(enrollment, "PAID", enrollment.priority()));
        }
        if ("FAILED".equals(status) && "PENDING_PAYMENT".equals(enrollment.status())) {
            return repository.save(copy(enrollment, "PAYMENT_FAILED", enrollment.priority()));
        }
        return enrollment;
    }

    @Transactional
    public synchronized Enrollment cancel(String id, String studentId) {
        Enrollment current = lockById(id);
        if (!current.studentId().equalsIgnoreCase(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this enrollment");
        }
        if ("CANCELLED".equals(current.status())) return current;
        if ("PAID".equals(current.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Paid enrollment cannot be cancelled in this demo; contact an administrator");
        }

        boolean heldSeat = "PENDING_PAYMENT".equals(current.status()) || "PAYMENT_FAILED".equals(current.status());
        Enrollment next = null;
        boolean transferSeat = false;
        if (heldSeat) {
            List<Enrollment> queue = repository.lockWaitlistedForCourse(current.courseId(), PageRequest.of(0, 1));
            if (!queue.isEmpty()) {
                next = queue.get(0);
                transferSeat = enrollmentOpen(getCourse(current.courseId()));
            }
        }
        Enrollment cancelled = repository.save(copy(current, "CANCELLED", current.priority()));
        if (heldSeat) {
            if (transferSeat) {
                repository.save(copy(next, "PENDING_PAYMENT", next.priority()));
            } else {
                releaseCourse(current.courseId());
            }
        }
        return cancelled;
    }

    private Map<?, ?> getCourse(String courseId) {
        try {
            Map<?, ?> course = courseClient.get().uri("/api/courses/" + courseId).retrieve().body(Map.class);
            if (course == null) throw new IllegalStateException("Course service returned an empty response");
            return course;
        } catch (RuntimeException error) {
            if (error instanceof org.springframework.web.client.HttpClientErrorException e) {
                throw new ResponseStatusException(HttpStatus.valueOf(e.getStatusCode().value()), e.getResponseBodyAsString(), error);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Course service is unavailable", error);
        }
    }

    private Map<?, ?> reserveCourse(String courseId) {
        return courseClient.post().uri("/api/courses/" + courseId + "/reserve")
                .header("X-Internal-Service-Token", internalToken).retrieve().body(Map.class);
    }

    private void releaseCourse(String courseId) {
        courseClient.post().uri("/api/courses/" + courseId + "/release")
                .header("X-Internal-Service-Token", internalToken).retrieve().toBodilessEntity();
    }

    private void ensureEnrollmentOpen(Map<?, ?> course) {
        if (!enrollmentOpen(course)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Course is inactive or enrollment deadline has passed");
    }

    private boolean enrollmentOpen(Map<?, ?> course) {
        if (!"ACTIVE".equals(String.valueOf(course.get("status")))) return false;
        try {
            return !LocalDate.parse(String.valueOf(course.get("deadline"))).isBefore(LocalDate.now());
        } catch (DateTimeException error) { return false; }
    }

    private int number(Object value) { return Integer.parseInt(String.valueOf(value)); }
    private BigDecimal decimal(Object value) { return new BigDecimal(String.valueOf(value == null ? "0.00" : value)); }
    private Enrollment copy(Enrollment enrollment, String status, int priority) {
        return new Enrollment(enrollment.id(), enrollment.studentId(), enrollment.courseId(), enrollment.courseTitle(),
                status, enrollment.tuition(), enrollment.createdAt(), priority);
    }
}
