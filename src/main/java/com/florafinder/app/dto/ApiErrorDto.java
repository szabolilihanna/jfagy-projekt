package com.florafinder.app.dto;

import java.time.Instant;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standardized error response payload returned by the REST API exception handler.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorDto {

  private Instant timestamp;
  private int status;
  private String error;
  private String message;
  private String path;
  private Map<String, String> fieldErrors;
}
