package com.erp.erpbase.pos;

import com.erp.erpbase.common.exception.BusinessException;
import com.erp.erpbase.common.exception.InsufficientStockException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = PosApiController.class)
public class PosRestExceptionHandler {

    @ExceptionHandler({BusinessException.class, InsufficientStockException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handle(RuntimeException ex) {
        return Map.of("error", ex.getMessage());
    }
}
