package com.stu.edu.vn.Backend.interfaces.dto.brand;

import com.stu.edu.vn.Backend.interfaces.dto.origin.OriginResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BrandResponse {
    private String id;
    private String name;
    private String slug;
    private OriginResponse origin;
}
