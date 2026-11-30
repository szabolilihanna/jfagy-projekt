package com.florafinder.app.controller;

import com.florafinder.app.dto.ApiErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Global REST exception handler translating service and validation exceptions into structured HTTP
 * error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles bean validation errors triggered by {@code @Valid}.
   *
   * @param ex validation exception containing field errors
   * @param request current HTTP request
   * @return 400 Bad Request response with per-field validation details
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorDto> handleValidationException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> fieldErrors = new LinkedHashMap<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
    }
    return buildResponse(
        HttpStatus.BAD_REQUEST,
        "A beküldött adatok érvénytelenek.",
        request.getRequestURI(),
        fieldErrors);
  }

  /**
   * Handles missing entity lookups.
   *
   * @param ex not-found exception
   * @param request current HTTP request
   * @return 404 Not Found response
   */
  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<ApiErrorDto> handleNotFound(
      NoSuchElementException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
  }

  /**
   * Handles business rule conflicts such as duplicate Latin names or protected deletions.
   *
   * @param ex conflict exception
   * @param request current HTTP request
   * @return 409 Conflict response
   */
  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ApiErrorDto> handleConflict(
      IllegalStateException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), null);
  }

  /**
   * Handles invalid business arguments.
   *
   * @param ex invalid argument exception
   * @param request current HTTP request
   * @return 400 Bad Request response
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiErrorDto> handleBadRequest(
      IllegalArgumentException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), null);
  }

  /**
   * Handles unreadable request bodies or invalid enum/type conversions.
   *
   * @param ex parsing or type mismatch exception
   * @param request current HTTP request
   * @return 400 Bad Request response
   */
  @ExceptionHandler({
      HttpMessageNotReadableException.class,
      MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ApiErrorDto> handleUnreadableInput(
      Exception ex, HttpServletRequest request) {
    return buildResponse(
        HttpStatus.BAD_REQUEST,
        "Érvénytelen kérésformátum vagy paraméterérték.",
        request.getRequestURI(),
        null);
  }

  private ResponseEntity<ApiErrorDto> buildResponse(
      HttpStatus status, String message, String path, Map<String, String> fieldErrors) {
    ApiErrorDto body = ApiErrorDto.builder()
        .timestamp(Instant.now())
        .status(status.value())
        .error(status.getReasonPhrase())
        .message(message)
        .path(path)
        .fieldErrors(fieldErrors)
        .build();
    return ResponseEntity.status(status).body(body);
  }
}
