package com.erp.erpbase.pos;

import com.erp.erpbase.common.exception.BusinessException;
import com.erp.erpbase.config.ErpProperties;
import com.erp.erpbase.pos.dto.PosCartDto;
import com.erp.erpbase.pos.dto.PosCartItemDto;
import com.erp.erpbase.product.Product;
import com.erp.erpbase.product.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PosCartService {

    private static final String SESSION_KEY = "POS_CART";

    private final ProductService productService;
    private final ErpProperties erpProperties;

    public PosCartService(ProductService productService, ErpProperties erpProperties) {
        this.productService = productService;
        this.erpProperties = erpProperties;
    }

    public PosCart getCart(HttpSession session) {
        PosCart cart = (PosCart) session.getAttribute(SESSION_KEY);
        if (cart == null) {
            cart = new PosCart();
            session.setAttribute(SESSION_KEY, cart);
        }
        return cart;
    }

    public PosCartDto getCartDto(HttpSession session) {
        return toDto(getCart(session));
    }

    public PosCartDto addItem(HttpSession session, Long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("Quantity must be at least 1.");
        }

        Product product = productService.getActiveById(productId);
        if (product.getQty() < 1) {
            throw new BusinessException("Product is out of stock: " + product.getName());
        }

        PosCart cart = getCart(session);
        PosCart.PosCartLine line = cart.getLines().get(productId);

        int newQty = quantity;
        if (line != null) {
            newQty = line.getQuantity() + quantity;
        }

        if (newQty > product.getQty()) {
            throw new BusinessException(
                    "Cannot add more than available stock (%d) for %s.".formatted(product.getQty(), product.getName()));
        }

        if (line == null) {
            line = new PosCart.PosCartLine();
            line.setProductId(product.getId());
            line.setName(product.getName());
            line.setSku(product.getSku());
            line.setUnitPrice(product.getPrice());
            cart.getLines().put(productId, line);
        }

        line.setQuantity(newQty);
        line.setAvailableQty(product.getQty());

        return toDto(cart);
    }

    public PosCartDto updateQuantity(HttpSession session, Long productId, int quantity) {
        PosCart cart = getCart(session);
        PosCart.PosCartLine line = cart.getLines().get(productId);
        if (line == null) {
            throw new BusinessException("Product not in cart.");
        }

        if (quantity < 1) {
            cart.getLines().remove(productId);
            return toDto(cart);
        }

        Product product = productService.getActiveById(productId);
        if (quantity > product.getQty()) {
            throw new BusinessException(
                    "Cannot exceed available stock (%d) for %s.".formatted(product.getQty(), product.getName()));
        }

        line.setQuantity(quantity);
        line.setAvailableQty(product.getQty());
        return toDto(cart);
    }

    public PosCartDto removeItem(HttpSession session, Long productId) {
        getCart(session).getLines().remove(productId);
        return toDto(getCart(session));
    }

    public PosCartDto setCustomer(HttpSession session, Long customerId) {
        PosCart cart = getCart(session);
        cart.setCustomerId(customerId);
        return toDto(cart);
    }

    public PosCartDto setDiscount(HttpSession session, BigDecimal discount) {
        PosCart cart = getCart(session);
        cart.setDiscountAmount(discount != null ? discount.max(BigDecimal.ZERO) : BigDecimal.ZERO);
        return toDto(cart);
    }

    public void clear(HttpSession session) {
        getCart(session).clear();
    }

    public PosCartDto toDto(PosCart cart) {
        PosCartDto dto = new PosCartDto();
        dto.setCustomerId(cart.getCustomerId());
        dto.setDiscountAmount(cart.getDiscountAmount());

        BigDecimal subtotal = BigDecimal.ZERO;
        int itemCount = 0;

        for (PosCart.PosCartLine line : cart.getLines().values()) {
            PosCartItemDto item = new PosCartItemDto();
            item.setProductId(line.getProductId());
            item.setName(line.getName());
            item.setSku(line.getSku());
            item.setUnitPrice(line.getUnitPrice());
            item.setQuantity(line.getQuantity());
            item.setAvailableQty(line.getAvailableQty());
            item.setLineTotal(line.getLineTotal());
            dto.getItems().add(item);

            subtotal = subtotal.add(line.getLineTotal());
            itemCount += line.getQuantity();
        }

        BigDecimal discount = cart.getDiscountAmount();
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = taxable.multiply(erpProperties.getTaxRate())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = taxable.add(tax);

        dto.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        dto.setTaxAmount(tax);
        dto.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));
        dto.setItemCount(itemCount);

        return dto;
    }
}
