package com.academiax.enrollment.entity;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "enrollments")
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class Enrollment {
    @Id private String id;
    @Column(nullable=false) private String studentId;
    @Column(nullable=false) private String courseId;
    private String courseTitle;
    private String status;
    @Column(nullable=false, columnDefinition="integer default 0")
    private int priority;
    @Column(precision=12, scale=2) private BigDecimal tuition;
    private Instant createdAt;
    protected Enrollment() {}
    public Enrollment(String id, String studentId, String courseId, String courseTitle, String status, BigDecimal tuition, Instant createdAt) { this(id,studentId,courseId,courseTitle,status,tuition,createdAt,0); }
    public Enrollment(String id, String studentId, String courseId, String courseTitle, String status, BigDecimal tuition, Instant createdAt, int priority) { this.id=id; this.studentId=studentId; this.courseId=courseId; this.courseTitle=courseTitle; this.status=status; this.tuition=tuition; this.createdAt=createdAt; this.priority=priority; }
    public String id(){return id;} public String studentId(){return studentId;} public String courseId(){return courseId;} public String courseTitle(){return courseTitle;} public String status(){return status;} public BigDecimal tuition(){return tuition;} public Instant createdAt(){return createdAt;} public int priority(){return priority;}
}
