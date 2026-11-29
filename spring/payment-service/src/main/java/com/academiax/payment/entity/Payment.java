package com.academiax.payment.entity;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class Payment {
    @Id private String id;
    @Column(nullable = false, unique = true) private String enrollmentId;
    private String studentId;
    @Column(precision = 12, scale = 2) private BigDecimal amount;
    private String status;
    private String reference;
    private Instant createdAt;

    protected Payment() {}

    public Payment(String id, String enrollmentId, String studentId, BigDecimal amount,
                   String status, String reference, Instant createdAt) {
        this.id = id; this.enrollmentId = enrollmentId; this.studentId = studentId;
        this.amount = amount; this.status = status; this.reference = reference; this.createdAt = createdAt;
    }

    public String id() { return id; }
    public String enrollmentId() { return enrollmentId; }
    public String studentId() { return studentId; }
    public BigDecimal amount() { return amount; }
    public String status() { return status; }
    public String reference() { return reference; }
    public Instant createdAt() { return createdAt; }
}
