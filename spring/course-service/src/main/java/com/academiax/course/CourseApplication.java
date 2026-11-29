package com.academiax.course;

import com.academiax.course.entity.Course;
import com.academiax.course.repository.CourseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CourseApplication {
    public static void main(String[] args) { SpringApplication.run(CourseApplication.class, args); }

    @Bean
    CommandLineRunner seedCourses(CourseRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                LocalDate now = LocalDate.now();
                repository.save(new Course("course-1", "CS-101", "Foundations of Software Engineering",
                        "Build reliable systems through practical engineering.", "Dr. Maya Chen",
                        30, 0, 30, new BigDecimal("499.00"),
                        now.plusDays(45), now.plusDays(60), now.plusDays(150), "ACTIVE"));
            }
        };
    }
}
