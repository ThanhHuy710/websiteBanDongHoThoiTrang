package com.stu.edu.vn.Backend.interfaces.dto.category;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryResponse {

    private String id;
    private String name;
    private String parentId;
}
