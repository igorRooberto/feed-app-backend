package com.igor.feed_api.shared.exception.handler;

import com.igor.feed_api.shared.exception.response.ErrorResponse;
import com.igor.feed_api.shared.exception.response.FieldErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
@Order(2)
public class ValidationHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request){

        List<FieldErrorResponse> fieldsError = ex.getBindingResult().getFieldErrors()
                .stream().map(f -> new FieldErrorResponse(f.getField(), f.getDefaultMessage())).toList();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Validation failed for one or more fields")
                .pathURI(request.getRequestURI())
                .details(fieldsError)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handlerMethodValidation(HandlerMethodValidationException ex, HttpServletRequest request){

        List<FieldErrorResponse> fieldsError = ex.getParameterValidationResults().stream()
                .flatMap(result -> {
                    String paramName = result.getMethodParameter().getParameterName();
                    return result.getResolvableErrors().stream()
                            .map(err -> new FieldErrorResponse(
                                    paramName != null ? paramName : "parameter",
                                    err.getDefaultMessage() != null ? err.getDefaultMessage() : "Invalid value"
                            ));
                })
                .toList();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Validation failed for one or more request parameters")
                .pathURI(request.getRequestURI())
                .details(fieldsError)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handlerHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request){
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Malformed JSON request or invalid field format")
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handlerMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request){

        String expectedType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Parameter '" + ex.getName() + "' has an invalid value type, Expected Type: "+ expectedType)
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handlerMissingServletRequestParameter(MissingServletRequestParameterException ex, HttpServletRequest request){
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Required parameter '" + ex.getParameterName() + "' is missing")
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
