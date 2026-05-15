package com.erp.erpbase.web;

import com.erp.erpbase.customer.CustomerService;
import com.erp.erpbase.product.ProductService;
import com.erp.erpbase.sale.SaleService;
import com.erp.erpbase.web.dto.DashboardStats;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ProductService productService;
    private final CustomerService customerService;
    private final SaleService saleService;

    public DashboardService(ProductService productService,
                            CustomerService customerService,
                            SaleService saleService) {
        this.productService = productService;
        this.customerService = customerService;
        this.saleService = saleService;
    }

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();
        stats.setProductCount(productService.count());
        stats.setCustomerCount(customerService.countActive());
        stats.setSalesTodayCount(saleService.salesCountToday());
        stats.setRevenueToday(saleService.revenueToday());
        stats.setLowStockProducts(productService.findLowStock());
        stats.setRecentSales(saleService.findRecent(5));
        return stats;
    }
}
