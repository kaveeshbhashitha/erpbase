package com.erp.erpbase.product;

import com.erp.erpbase.common.exception.InsufficientStockException;
import com.erp.erpbase.common.exception.ProductNotFoundException;
import com.erp.erpbase.config.ErpProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;
    private final ErpProperties erpProperties;

    public ProductService(ProductRepository repository, ErpProperties erpProperties) {
        this.repository = repository;
        this.erpProperties = erpProperties;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return repository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> searchForPos(String query) {
        String q = query == null ? "" : query.trim();
        return repository.searchAvailableForPos(q.isEmpty() ? null : q);
    }

    @Transactional(readOnly = true)
    public List<Product> findLowStock() {
        return repository.findLowStock(erpProperties.getLowStockThreshold());
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.countByActiveTrue();
    }

    public Product save(Product product) {
        return repository.save(product);
    }

    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Product getActiveById(Long id) {
        Product product = getById(id);
        if (!product.isActive()) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public void delete(Long id) {
        Product product = getById(id);
        product.setActive(false);
        repository.save(product);
    }

    public void reduceStock(Long productId, int quantity) {
        Product product = getById(productId);
        if (product.getQty() < quantity) {
            throw new InsufficientStockException(product.getName(), quantity, product.getQty());
        }
        product.setQty(product.getQty() - quantity);
        repository.save(product);
    }

    public void restoreStock(Long productId, int quantity) {
        Product product = getById(productId);
        product.setQty(product.getQty() + quantity);
        repository.save(product);
    }
}
