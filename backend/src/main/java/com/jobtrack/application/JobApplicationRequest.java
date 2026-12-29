package com.jobtrack.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record JobApplicationRequest(
        @NotBlank @Size(max = 120) String company,
        @NotBlank @Size(max = 120) String role,
        @Size(max = 120) String location,
        @NotNull ApplicationStatus status,
        @NotNull LocalDate appliedDate,
        @Size(max = 1000) String notes
) {}
