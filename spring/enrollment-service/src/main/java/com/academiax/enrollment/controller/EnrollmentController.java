package com.academiax.enrollment.controller;

import com.academiax.enrollment.dto.CreateEnrollmentRequest;
import com.academiax.enrollment.dto.UpdatePriorityRequest;
import com.academiax.enrollment.entity.Enrollment;
import com.academiax.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import java.util.Collection;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService enrollmentService; private final String internalToken;
    public EnrollmentController(EnrollmentService enrollmentService,@Value("${INTERNAL_SERVICE_TOKEN:local-demo-internal-token-change-me}") String internalToken){this.enrollmentService=enrollmentService;this.internalToken=internalToken;}
    @PostMapping public Enrollment create(@Valid @RequestBody CreateEnrollmentRequest request,@RequestHeader("X-User-Email") String studentId,@RequestHeader(value="X-User-Role",required=false) String role){requireStudent(role);return enrollmentService.create(request,studentId);}
    @GetMapping("/me") public Collection<Enrollment> mine(@RequestHeader("X-User-Email") String studentId,@RequestHeader(value="X-User-Role",required=false) String role){requireStudent(role);return enrollmentService.mine(studentId);}
    @GetMapping("/waitlist") public Collection<Enrollment> waitlist(@RequestParam(required=false) String courseId,@RequestHeader(value="X-User-Role",required=false) String role){requireStaff(role);return enrollmentService.waitlist(courseId);}
    @PutMapping("/{id}/priority") public Enrollment updatePriority(@PathVariable String id,@Valid @RequestBody UpdatePriorityRequest request,@RequestHeader(value="X-User-Role",required=false) String role){requireStaff(role);return enrollmentService.updatePriority(id,request.priority());}
    @PostMapping("/courses/{courseId}/allocate-next") public Enrollment allocateNext(@PathVariable String courseId,@RequestHeader(value="X-User-Role",required=false) String role){requireStaff(role);return enrollmentService.allocateNextWaitlisted(courseId);}
    @GetMapping("/{id}") public Enrollment get(@PathVariable String id,@RequestHeader("X-User-Email") String studentId){return enrollmentService.getOwned(id,studentId);}
    @PostMapping("/{id}/cancel") public Enrollment cancel(@PathVariable String id,@RequestHeader("X-User-Email") String studentId){return enrollmentService.cancel(id,studentId);}
    @GetMapping("/internal/{id}") public Map<String,Object> internalDetails(@PathVariable String id,@RequestHeader(value="X-Internal-Service-Token",required=false) String token){requireInternal(token); Enrollment e=enrollmentService.find(id); return Map.of("id",e.id(),"studentId",e.studentId(),"courseId",e.courseId(),"status",e.status(),"tuition",e.tuition()==null?java.math.BigDecimal.ZERO:e.tuition());}
    @PostMapping("/internal/{id}/payment-result") public Enrollment paymentResult(@PathVariable String id,@RequestBody Map<String,String> body,@RequestHeader(value="X-Internal-Service-Token",required=false) String token){requireInternal(token);return enrollmentService.paymentResult(id,body.get("studentId"),body.get("status"));}
    private void requireStudent(String role){if(!"STUDENT".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Student role required");}
    private void requireStaff(String role){if(!"INSTRUCTOR".equals(role)&&!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Instructor or administrator role required");}
    private void requireInternal(String token){if(token==null||!java.security.MessageDigest.isEqual(token.getBytes(java.nio.charset.StandardCharsets.UTF_8),internalToken.getBytes(java.nio.charset.StandardCharsets.UTF_8)))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Trusted service token required");}
}
