package com.academiax.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentRequest(@NotBlank String enrollmentId, @NotBlank String demoOutcome) {}

