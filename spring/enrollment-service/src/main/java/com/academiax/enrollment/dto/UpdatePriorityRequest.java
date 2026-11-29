package com.academiax.enrollment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdatePriorityRequest(@Min(0) @Max(100) int priority) {}
