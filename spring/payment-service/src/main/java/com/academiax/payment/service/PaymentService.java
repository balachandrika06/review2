package com.academiax.payment.service;

import com.academiax.payment.dto.PaymentRequest;
import com.academiax.payment.entity.Payment;
import com.academiax.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {
    private final PaymentRepository repository; private final RestClient enrollmentClient; private final String internalToken;
    public PaymentService(PaymentRepository repository,RestClient enrollmentClient,@Value("${INTERNAL_SERVICE_TOKEN:local-demo-internal-token-change-me}") String internalToken){this.repository=repository;this.enrollmentClient=enrollmentClient;this.internalToken=internalToken;}
    public synchronized Payment pay(PaymentRequest request,String studentId){
        Map<?,?> enrollment;
        try { enrollment=enrollmentClient.get().uri("/api/enrollments/internal/"+request.enrollmentId()).header("X-Internal-Service-Token",internalToken).retrieve().body(Map.class); }
        catch(RuntimeException e){ if(e instanceof org.springframework.web.client.RestClientResponseException r) throw new ResponseStatusException(HttpStatus.valueOf(r.getStatusCode().value()),"Unable to validate enrollment: "+r.getResponseBodyAsString(),e); throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Enrollment service is unavailable",e); }
        if(!studentId.equalsIgnoreCase(String.valueOf(enrollment.get("studentId")))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot pay for another student's enrollment");
        String enrollmentStatus=String.valueOf(enrollment.get("status"));
        if("CANCELLED".equals(enrollmentStatus)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot pay for a cancelled enrollment");
        Optional<Payment> existing=repository.findByEnrollmentId(request.enrollmentId());
        if(existing.isPresent()) { if(!existing.get().studentId().equalsIgnoreCase(studentId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Enrollment payment belongs to another student"); syncEnrollmentStatus(existing.get()); return existing.get(); }
        if(!"PENDING_PAYMENT".equals(enrollmentStatus) && !"PAYMENT_FAILED".equals(enrollmentStatus)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Enrollment is not awaiting payment");
        BigDecimal amount=new BigDecimal(String.valueOf(enrollment.get("tuition")));
        if(amount.signum()<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid tuition amount configured for enrollment");
        String status="FAILURE".equalsIgnoreCase(request.demoOutcome())?"FAILED":"SUCCESS";
        Payment payment=repository.save(new Payment(UUID.randomUUID().toString(),request.enrollmentId(),studentId,amount,status,"SIM-"+UUID.randomUUID(),Instant.now()));
        syncEnrollmentStatus(payment);
        return payment;
    }
    private void syncEnrollmentStatus(Payment payment) {
        try { enrollmentClient.post().uri("/api/enrollments/internal/"+payment.enrollmentId()+"/payment-result").header("X-Internal-Service-Token",internalToken).body(Map.of("studentId",payment.studentId(),"status",payment.status())).retrieve().toBodilessEntity(); }
        catch(RuntimeException e){ throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Payment is recorded but enrollment status sync failed; retry the same payment request after restoring the Enrollment Service",e); }
    }
    public Collection<Payment> mine(String studentId){return repository.findByStudentId(studentId);}
    public Collection<Payment> all(String role){requireAdmin(role);return repository.findAll();}
    public Payment getOwned(String id,String studentId){Payment p=repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found"));if(!p.studentId().equalsIgnoreCase(studentId))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot access this payment");return p;}
    private void requireAdmin(String role){if(!"ADMIN".equals(role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator role required");}
}
