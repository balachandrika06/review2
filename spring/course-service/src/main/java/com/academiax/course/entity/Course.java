package com.academiax.course.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "courses")
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class Course {
    @Id private String id;
    @Column(nullable = false, unique = true) private String code;
    @Column(nullable = false) private String title;
    @Column(length = 4000) private String description;
    private String instructor;
    private int capacity;
    private int reserved;
    private int availableSeats;
    @Column(precision = 12, scale = 2) private BigDecimal tuition;
    private LocalDate deadline;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    protected Course() {}

    public Course(String id, String code, String title, String description, String instructor,
                  int capacity, int reserved, int availableSeats, BigDecimal tuition,
                  LocalDate deadline, LocalDate startDate, LocalDate endDate, String status) {
        this.id = id; this.code = code; this.title = title; this.description = description;
        this.instructor = instructor; this.capacity = capacity; this.reserved = reserved;
        this.availableSeats = availableSeats; this.tuition = tuition; this.deadline = deadline;
        this.startDate = startDate; this.endDate = endDate; this.status = status;
    }

    public String id() { return id; }
    public String code() { return code; }
    public String title() { return title; }
    public String description() { return description; }
    public String instructor() { return instructor; }
    public int capacity() { return capacity; }
    public int reserved() { return reserved; }
    public int availableSeats() { return availableSeats; }
    public BigDecimal tuition() { return tuition; }
    public LocalDate deadline() { return deadline; }
    public LocalDate startDate() { return startDate; }
    public LocalDate endDate() { return endDate; }
    public String status() { return status; }
}
