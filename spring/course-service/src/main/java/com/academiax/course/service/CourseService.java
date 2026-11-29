package com.academiax.course.service;

import com.academiax.course.dto.CreateCourseRequest;
import com.academiax.course.entity.Course;
import com.academiax.course.repository.CourseRepository;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository repository;
    public CourseService(CourseRepository repository) { this.repository = repository; }

    public List<Course> search(String search) {
        String query = search == null ? "" : search.toLowerCase();
        return repository.findAll().stream().filter(course -> query.isBlank() || course.title().toLowerCase().contains(query) || course.code().toLowerCase().contains(query)).toList();
    }
    public Course get(String id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found")); }
    public Course create(CreateCourseRequest request, String role) {
        requireStaff(role);
        if (repository.existsByCode(request.code())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Course code already exists");
        validateDates(request);
        Course course = new Course(UUID.randomUUID().toString(), request.code(), request.title(), request.description(), request.instructor(), request.capacity(), 0, request.capacity(), request.tuition(), request.deadline(), request.startDate(), request.endDate(), "ACTIVE");
        return repository.save(course);
    }
    public Course update(String id, CreateCourseRequest request, String role) {
        requireStaff(role);
        Course current = get(id);
        if (repository.existsByCodeAndIdNot(request.code(), id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Course code already exists");
        validateDates(request);
        if (request.capacity() < current.reserved()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacity cannot be less than the number of reserved seats");

        Course updated = new Course(id, request.code(), request.title(), request.description(), request.instructor(),
                request.capacity(), current.reserved(), request.capacity() - current.reserved(), request.tuition(),
                request.deadline(), request.startDate(), request.endDate(), current.status());
        return repository.save(updated);
    }
    public void delete(String id, String role) {
        requireAdmin(role);
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        repository.deleteById(id);
    }
    @Transactional
    public Course reserve(String id) {
        int changed = repository.reserveSeat(id, LocalDate.now());
        if (changed == 0) {
            Course course = get(id);
            if (!"ACTIVE".equals(course.status()) || course.deadline().isBefore(LocalDate.now())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment deadline has passed or course is inactive");
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No seats available");
        }
        return get(id);
    }
    @Transactional
    public Course release(String id) {
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        repository.releaseSeat(id);
        return get(id);
    }
    private void validateDates(CreateCourseRequest request) {
        if (request.endDate().isBefore(request.startDate())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be on or after start date");
    }
    private void requireStaff(String role) { if (!"INSTRUCTOR".equals(role) && !"ADMIN".equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Instructor or administrator role required"); }
    private void requireAdmin(String role) { if (!"ADMIN".equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role required"); }
}
