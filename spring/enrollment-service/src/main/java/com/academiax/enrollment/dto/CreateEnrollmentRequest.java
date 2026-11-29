package com.academiax.enrollment.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateEnrollmentRequest(@NotBlank String courseId) {}

