package com.stu.edu.vn.Backend.interfaces.dto.branch;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NearestBranchResponse {
    private String id;
    private String name;
    private String address;
    private Double distance;
}
