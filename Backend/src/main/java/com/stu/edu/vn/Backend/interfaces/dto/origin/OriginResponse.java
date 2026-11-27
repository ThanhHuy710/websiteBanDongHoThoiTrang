package com.stu.edu.vn.Backend.interfaces.dto.origin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO returned to the client for Origin resources.
 * This is a read-only projection of the domain model; never expose the JPA
 * entity or domain model directly to the presentation layer.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OriginResponse {

    private String id;
    private String countryName;
}
