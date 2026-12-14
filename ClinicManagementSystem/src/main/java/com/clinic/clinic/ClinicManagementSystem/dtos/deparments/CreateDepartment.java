package com.clinic.clinic.ClinicManagementSystem.dtos.deparments;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;

public record CreateDepartment(
                   @NotBlank
                   String name,

                   @NotBlank
                   String slug,

                   @NotBlank
                   String description
) {
}
