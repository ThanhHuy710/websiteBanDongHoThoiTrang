package com.stu.edu.vn.Backend.interfaces.dto.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class OrderSummaryResponse {
    private String id;
    private String status;
    private LocalDateTime createdAt;
}
