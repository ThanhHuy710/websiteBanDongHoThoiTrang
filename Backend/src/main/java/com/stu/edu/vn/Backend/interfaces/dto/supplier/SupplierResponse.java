package com.stu.edu.vn.Backend.interfaces.dto.supplier;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SupplierResponse {
    private String id;
    private String name;
    private String phoneNumber;
    private String email;
    private String address;
}
