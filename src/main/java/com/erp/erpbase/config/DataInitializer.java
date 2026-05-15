package com.erp.erpbase.config;

import com.erp.erpbase.category.Category;
import com.erp.erpbase.category.CategoryRepository;
import com.erp.erpbase.customer.Customer;
import com.erp.erpbase.customer.CustomerRepository;
import com.erp.erpbase.product.Product;
import com.erp.erpbase.product.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DataInitializer(CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           CustomerRepository customerRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category electronics = saveCategory("Electronics", "Devices and gadgets");
        Category grocery = saveCategory("Grocery", "Food and beverages");
        Category stationery = saveCategory("Stationery", "Office supplies");

        saveProduct("Wireless Mouse", "WM-001", "8901001001001", electronics, new BigDecimal("25.99"), 50);
        saveProduct("USB Keyboard", "KB-002", "8901001001002", electronics, new BigDecimal("45.00"), 30);
        saveProduct("Notebook A5", "NB-101", "8901001002001", stationery, new BigDecimal("3.50"), 100);
        saveProduct("Ballpoint Pen Pack", "PN-102", "8901001002002", stationery, new BigDecimal("5.99"), 80);
        saveProduct("Mineral Water 1L", "BW-201", "8901001003001", grocery, new BigDecimal("1.25"), 200);
        saveProduct("Instant Coffee 100g", "CF-202", "8901001003002", grocery, new BigDecimal("8.75"), 60);

        if (customerRepository.findByNameIgnoreCase("Walk-in Customer").isEmpty()) {
            Customer walkIn = new Customer();
            walkIn.setName("Walk-in Customer");
            walkIn.setPhone("-");
            walkIn.setActive(true);
            customerRepository.save(walkIn);
        }
    }

    private Category saveCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private void saveProduct(String name, String sku, String barcode, Category category,
                             BigDecimal price, int qty) {
        Product product = new Product();
        product.setName(name);
        product.setSku(sku);
        product.setBarcode(barcode);
        product.setCategory(category);
        product.setPrice(price);
        product.setQty(qty);
        product.setActive(true);
        productRepository.save(product);
    }
}
