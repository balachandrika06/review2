package com.academiax.course.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.academiax.course.dto.CreateCourseRequest;
import com.academiax.course.entity.Course;
import com.academiax.course.repository.CourseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock
    private CourseRepository repository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void updatePreservesReservedSeatsAndRecalculatesAvailability() {
        Course current = new Course("course-1", "CS-101", "Old title", "Old description", "Instructor",
                10, 4, 6, new BigDecimal("100.00"), futureDate(20), futureDate(30), futureDate(60), "ACTIVE");
        CreateCourseRequest request = request("CS-102", 12);
        when(repository.findById("course-1")).thenReturn(Optional.of(current));
        when(repository.existsByCodeAndIdNot("CS-102", "course-1")).thenReturn(false);
        when(repository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Course updated = courseService.update("course-1", request, "INSTRUCTOR");

        assertEquals("CS-102", updated.code());
        assertEquals(4, updated.reserved());
        assertEquals(8, updated.availableSeats());
        verify(repository).save(updated);
    }

    @Test
    void updateRejectsCapacityBelowReservedSeats() {
        Course current = new Course("course-1", "CS-101", "Title", "Description", "Instructor",
                10, 4, 6, new BigDecimal("100.00"), futureDate(20), futureDate(30), futureDate(60), "ACTIVE");
        when(repository.findById("course-1")).thenReturn(Optional.of(current));
        when(repository.existsByCodeAndIdNot("CS-102", "course-1")).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> courseService.update("course-1", request("CS-102", 3), "ADMIN"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repository, never()).save(any(Course.class));
    }

    @Test
    void deleteRequiresAdministratorRole() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> courseService.delete("course-1", "INSTRUCTOR"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(repository, never()).deleteById("course-1");
    }

    private CreateCourseRequest request(String code, int capacity) {
        return new CreateCourseRequest(code, "Updated title", "Updated description", "Instructor",
                capacity, new BigDecimal("120.00"), futureDate(20), futureDate(30), futureDate(60));
    }

    private LocalDate futureDate(long days) {
        return LocalDate.now().plusDays(days);
    }
}
