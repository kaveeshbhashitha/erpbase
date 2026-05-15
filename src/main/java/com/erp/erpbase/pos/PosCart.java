package com.erp.erpbase.pos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class PosCart implements Serializable {

    private final Map<Long, PosCartLine> lines = new LinkedHashMap<>();
    private Long customerId;
    private BigDecimal discountAmount = BigDecimal.ZERO;

    public Map<Long, PosCartLine> getLines() {
        return lines;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount != null ? discountAmount : BigDecimal.ZERO;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public void clear() {
        lines.clear();
        customerId = null;
        discountAmount = BigDecimal.ZERO;
    }

    public static class PosCartLine implements Serializable {
        private Long productId;
        private String name;
        private String sku;
        private BigDecimal unitPrice;
        private int quantity;
        private int availableQty;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSku() {
            return sku;
        }

        public void setSku(String sku) {
            this.sku = sku;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public int getAvailableQty() {
            return availableQty;
        }

        public void setAvailableQty(int availableQty) {
            this.availableQty = availableQty;
        }

        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
