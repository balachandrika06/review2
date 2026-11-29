package com.academiax.payment.controller;
import com.academiax.payment.dto.PaymentRequest; import com.academiax.payment.entity.Payment; import com.academiax.payment.service.PaymentService; import jakarta.validation.Valid; import java.util.Collection; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/payments") public class PaymentController {
 private final PaymentService paymentService; public PaymentController(PaymentService paymentService){this.paymentService=paymentService;}
 @PostMapping public ResponseEntity<Payment> pay(@Valid @RequestBody PaymentRequest request,@RequestHeader("X-User-Email") String studentId,@RequestHeader(value="X-User-Role",required=false) String role){if(!"STUDENT".equals(role))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Student role required");return ResponseEntity.status(201).body(paymentService.pay(request,studentId));}
 @GetMapping("/me") public Collection<Payment> mine(@RequestHeader("X-User-Email") String studentId,@RequestHeader(value="X-User-Role",required=false) String role){if(!"STUDENT".equals(role))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Student role required");return paymentService.mine(studentId);}
 @GetMapping("/all") public Collection<Payment> all(@RequestHeader("X-User-Role") String role){return paymentService.all(role);}
 @GetMapping("/{id}") public Payment get(@PathVariable String id,@RequestHeader("X-User-Email") String studentId){return paymentService.getOwned(id,studentId);}
}
