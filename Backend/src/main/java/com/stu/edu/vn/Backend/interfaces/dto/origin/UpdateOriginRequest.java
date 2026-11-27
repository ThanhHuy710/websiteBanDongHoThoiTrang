package com.stu.edu.vn.Backend.interfaces.dto.origin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for updating an existing Origin.
 * All fields are required (PUT semantics); use a separate PATCH DTO if partial
 * updates are needed in the future.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateOriginRequest {

    @NotBlank(message = "Country name must not be blank")
    @Size(max = 100, message = "Country name must not exceed 100 characters")
    private String countryName;
}
