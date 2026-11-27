package com.stu.edu.vn.Backend.domain.model;

public class LowStockAlert {

    private String variantId;
    private String sku;
    private String productName;
    private long totalStock;
    private int lowStockThreshold;

    public LowStockAlert() {
    }

    public LowStockAlert(String variantId, String sku, String productName, long totalStock, int lowStockThreshold) {
        this.variantId = variantId;
        this.sku = sku;
        this.productName = productName;
        this.totalStock = totalStock;
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getVariantId() { return variantId; }
    public void setVariantId(String variantId) { this.variantId = variantId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public long getTotalStock() { return totalStock; }
    public void setTotalStock(long totalStock) { this.totalStock = totalStock; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
}
