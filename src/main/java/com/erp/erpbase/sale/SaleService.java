package com.erp.erpbase.sale;

import com.erp.erpbase.common.exception.BusinessException;
import com.erp.erpbase.config.ErpProperties;
import com.erp.erpbase.customer.Customer;
import com.erp.erpbase.customer.CustomerService;
import com.erp.erpbase.pos.PosCart;
import com.erp.erpbase.product.Product;
import com.erp.erpbase.product.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductService productService;
    private final CustomerService customerService;
    private final ErpProperties erpProperties;

    public SaleService(SaleRepository saleRepository,
                       ProductService productService,
                       CustomerService customerService,
                       ErpProperties erpProperties) {
        this.saleRepository = saleRepository;
        this.productService = productService;
        this.customerService = customerService;
        this.erpProperties = erpProperties;
    }

    @Transactional(readOnly = true)
    public List<Sale> findRecent() {
        return saleRepository.findTop50ByStatusOrderBySaleDateDesc(SaleStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public List<Sale> findRecent(int limit) {
        return saleRepository.findRecentWithCustomer(SaleStatus.COMPLETED, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public Sale getById(Long id) {
        return saleRepository.findDetailedById(id)
                .orElseThrow(() -> new BusinessException("Sale not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public BigDecimal revenueToday() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return saleRepository.sumTotalBetween(SaleStatus.COMPLETED, start, end);
    }

    @Transactional(readOnly = true)
    public long salesCountToday() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return saleRepository.countBetween(SaleStatus.COMPLETED, start, end);
    }

    public Sale completePosSale(PosCart cart, PaymentMethod paymentMethod) {
        if (cart.isEmpty()) {
            throw new BusinessException("Cart is empty. Add products before checkout.");
        }

        for (PosCart.PosCartLine line : cart.getLines().values()) {
            Product product = productService.getActiveById(line.getProductId());
            if (product.getQty() < line.getQuantity()) {
                throw new com.erp.erpbase.common.exception.InsufficientStockException(
                        product.getName(), line.getQuantity(), product.getQty());
            }
        }

        BigDecimal subtotal = cart.getLines().values().stream()
                .map(PosCart.PosCartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = cart.getDiscountAmount().max(BigDecimal.ZERO);
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = taxable.multiply(erpProperties.getTaxRate())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = taxable.add(tax);

        Sale sale = new Sale();
        sale.setOrderNumber(generateOrderNumber());
        sale.setSaleDate(LocalDateTime.now());
        sale.setStatus(SaleStatus.COMPLETED);
        sale.setPaymentMethod(paymentMethod);
        sale.setSubtotal(subtotal);
        sale.setDiscountAmount(discount);
        sale.setTaxAmount(tax);
        sale.setTotalAmount(total);

        if (cart.getCustomerId() != null) {
            Customer customer = customerService.getById(cart.getCustomerId());
            sale.setCustomer(customer);
        }

        for (PosCart.PosCartLine line : cart.getLines().values()) {
            Product product = productService.getActiveById(line.getProductId());

            SaleItem item = new SaleItem();
            item.setProduct(product);
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(line.getUnitPrice());
            item.setLineTotal(line.getLineTotal());
            sale.addItem(item);

            productService.reduceStock(product.getId(), line.getQuantity());
        }

        return saleRepository.save(sale);
    }

    public void cancelSale(Long id) {
        Sale sale = getById(id);
        if (sale.getStatus() == SaleStatus.CANCELLED) {
            throw new BusinessException("Sale is already cancelled.");
        }

        for (SaleItem item : sale.getItems()) {
            productService.restoreStock(item.getProduct().getId(), item.getQuantity());
        }

        sale.setStatus(SaleStatus.CANCELLED);
        saleRepository.save(sale);
    }

    private String generateOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        long seq = saleRepository.count() + 1;
        return "INV-" + date + "-" + String.format("%05d", seq);
    }
}
