package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

public interface LowStockAlertProjection {

    String getVariantId();

    String getSku();

    String getProductName();

    Long getTotalStock();

    Integer getLowStockThreshold();
}
