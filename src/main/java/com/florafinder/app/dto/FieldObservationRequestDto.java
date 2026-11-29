package com.florafinder.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating or updating a field observation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldObservationRequestDto {

  @NotNull(message = "A növényfaj azonosítója kötelező.")
  private Long plantSpeciesId;

  @NotBlank(message = "A helyszín megadása kötelező.")
  @Size(max = 150, message = "A helyszín legfeljebb 150 karakter lehet.")
  private String locationName;

  @NotNull(message = "Az észlelés dátuma kötelező.")
  private LocalDate observedDate;

  @NotNull(message = "A példányszám megadása kötelező.")
  @Min(value = 1, message = "A példányszám legalább 1 kell legyen.")
  private Integer specimenCount;

  @Size(max = 1000, message = "A megjegyzés legfeljebb 1000 karakter lehet.")
  private String notes;
}
