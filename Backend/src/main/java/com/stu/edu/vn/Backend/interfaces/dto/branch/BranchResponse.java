package com.stu.edu.vn.Backend.interfaces.dto.branch;

import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BranchResponse {
    private String id;
    private String name;
    private String phoneNumber;
    private WarehouseResponse warehouse;
    private String detailedAddress;
    private Double lat;
    private Double lng;
    private Integer fromDistrictId;
    private String fromWardCode;
}
