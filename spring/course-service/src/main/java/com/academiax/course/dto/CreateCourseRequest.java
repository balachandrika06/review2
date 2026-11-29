package com.academiax.course.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCourseRequest(
        @NotBlank String code, @NotBlank String title, @NotBlank String description,
        @NotBlank String instructor, @Min(1) int capacity,
        @NotNull @DecimalMin("0.0") BigDecimal tuition,
        @NotNull @Future LocalDate deadline, @NotNull @Future LocalDate startDate, @NotNull @Future LocalDate endDate) {}
