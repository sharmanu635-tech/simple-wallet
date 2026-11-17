package com.as.simplewallet.exception;

import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.util.MessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WalletException.class)
    public ResponseEntity<WalletResponse<Object>> handleWalletException(WalletException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse(ex.getCode(), ex.getArgs());
        return ResponseEntity.status(ex.getStatus()).body(response);
    }

    // a field in the request body broke a validation rule (for example a blank name)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<WalletResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        WalletResponse<Object> response = WalletResponse.<Object>builder()
                .success(false)
                .message(MessageUtil.getErrorMessage("GEN001"))
                .data(fieldErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<WalletResponse<Object>> handleUnreadableBody(Exception ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN004");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<WalletResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN008", ex.getName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<WalletResponse<Object>> handleMissingParameter(
            MissingServletRequestParameterException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN008", ex.getParameterName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<WalletResponse<Object>> handleMissingHeader(MissingRequestHeaderException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN008", ex.getHeaderName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // the user is logged in but does not have the permission for this endpoint
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<WalletResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN003");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    // a URL that does not exist
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<WalletResponse<Object>> handleNotFound(NoResourceFoundException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN012");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // a URL that exists, but not for this HTTP method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<WalletResponse<Object>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex) {
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN013");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    // two requests changed the same row at the same moment. Nothing was saved, so the
    // user can safely try again.
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<WalletResponse<Object>> handleConcurrency(ConcurrencyFailureException ex) {
        log.warn("A concurrent change made a request fail: {}", ex.getClass().getSimpleName());
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN014");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<WalletResponse<Object>> handleGenericException(Exception ex) {
        // the user only sees GEN002, the real cause stays in the log
        log.error("Unexpected error", ex);
        WalletResponse<Object> response = WalletResponse.errorResponse("GEN002");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}