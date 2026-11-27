package com.stu.edu.vn.Backend.interfaces.dto.origin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for creating a new Origin.
 * Carries Bean Validation constraints so the controller can use {@code @Valid}.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateOriginRequest {

    @NotBlank(message = "Country name must not be blank")
    @Size(max = 100, message = "Country name must not exceed 100 characters")
    private String countryName;
}
