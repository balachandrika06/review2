package com.academiax.course.controller;

import com.academiax.course.dto.CreateCourseRequest;
import com.academiax.course.entity.Course;
import com.academiax.course.service.CourseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;
    private final String internalToken;
    public CourseController(CourseService courseService, @Value("${INTERNAL_SERVICE_TOKEN:local-demo-internal-token-change-me}") String internalToken) { this.courseService = courseService; this.internalToken = internalToken; }
    @GetMapping public List<Course> list(@RequestParam(required = false) String search) { return courseService.search(search); }
    @GetMapping("/{id}") public Course get(@PathVariable String id) { return courseService.get(id); }
    @PostMapping public ResponseEntity<Course> create(@Valid @RequestBody CreateCourseRequest request, @RequestHeader(value = "X-User-Role", required = false) String role) { return ResponseEntity.status(201).body(courseService.create(request, role)); }
    @PutMapping("/{id}") public Course update(@PathVariable String id, @Valid @RequestBody CreateCourseRequest request, @RequestHeader(value = "X-User-Role", required = false) String role) { return courseService.update(id, request, role); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id, @RequestHeader(value = "X-User-Role", required = false) String role) { courseService.delete(id, role); return ResponseEntity.noContent().build(); }
    @PostMapping("/{id}/reserve") public Course reserve(@PathVariable String id, @RequestHeader(value="X-Internal-Service-Token", required=false) String token) { requireInternal(token); return courseService.reserve(id); }
    @PostMapping("/{id}/release") public Course release(@PathVariable String id, @RequestHeader(value="X-Internal-Service-Token", required=false) String token) { requireInternal(token); return courseService.release(id); }
    private void requireInternal(String token) { if (token == null || !java.security.MessageDigest.isEqual(token.getBytes(java.nio.charset.StandardCharsets.UTF_8), internalToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Trusted service token required"); }
}
