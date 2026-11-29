package com.florafinder.app.dto;

import com.florafinder.app.model.enums.ToxicityLevel;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload representing a recorded field observation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldObservationResponseDto {

  private Long id;
  private Long plantSpeciesId;
  private String plantCommonName;
  private String plantLatinName;
  private ToxicityLevel toxicityLevel;
  private String locationName;
  private LocalDate observedDate;
  private Integer specimenCount;
  private String notes;
}
