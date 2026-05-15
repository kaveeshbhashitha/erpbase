package com.erp.erpbase.web.dto;

import com.erp.erpbase.product.Product;
import com.erp.erpbase.sale.Sale;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStats {

    private long productCount;
    private long customerCount;
    private long salesTodayCount;
    private BigDecimal revenueToday;
    private List<Product> lowStockProducts;
    private List<Sale> recentSales;

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }

    public long getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(long customerCount) {
        this.customerCount = customerCount;
    }

    public long getSalesTodayCount() {
        return salesTodayCount;
    }

    public void setSalesTodayCount(long salesTodayCount) {
        this.salesTodayCount = salesTodayCount;
    }

    public BigDecimal getRevenueToday() {
        return revenueToday;
    }

    public void setRevenueToday(BigDecimal revenueToday) {
        this.revenueToday = revenueToday;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<Sale> getRecentSales() {
        return recentSales;
    }

    public void setRecentSales(List<Sale> recentSales) {
        this.recentSales = recentSales;
    }
}
