package com.erp.erpbase.pos;

import com.erp.erpbase.pos.dto.PosCartDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/pos/api")
public class PosApiController {

    private final PosCartService posCartService;

    public PosApiController(PosCartService posCartService) {
        this.posCartService = posCartService;
    }

    @GetMapping("/cart")
    public PosCartDto getCart(HttpSession session) {
        return posCartService.getCartDto(session);
    }

    @PostMapping("/cart/add")
    public PosCartDto add(@RequestParam Long productId,
                          @RequestParam(defaultValue = "1") int quantity,
                          HttpSession session) {
        return posCartService.addItem(session, productId, quantity);
    }

    @PutMapping("/cart/items/{productId}")
    public PosCartDto update(@PathVariable Long productId,
                             @RequestParam int quantity,
                             HttpSession session) {
        return posCartService.updateQuantity(session, productId, quantity);
    }

    @DeleteMapping("/cart/items/{productId}")
    public PosCartDto remove(@PathVariable Long productId, HttpSession session) {
        return posCartService.removeItem(session, productId);
    }

    @PostMapping("/cart/customer")
    public PosCartDto setCustomer(@RequestBody(required = false) Map<String, Long> body,
                                 @RequestParam(required = false) Long customerId,
                                 HttpSession session) {
        Long id = customerId;
        if (body != null && body.containsKey("customerId")) {
            id = body.get("customerId");
        }
        return posCartService.setCustomer(session, id);
    }

    @PostMapping("/cart/discount")
    public PosCartDto setDiscount(@RequestParam BigDecimal amount, HttpSession session) {
        return posCartService.setDiscount(session, amount);
    }

    @PostMapping("/cart/clear")
    public PosCartDto clear(HttpSession session) {
        posCartService.clear(session);
        return posCartService.getCartDto(session);
    }
}
