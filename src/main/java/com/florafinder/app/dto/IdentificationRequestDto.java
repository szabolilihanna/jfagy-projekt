package com.florafinder.app.dto;

import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload containing observed morphological traits for botanical identification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdentificationRequestDto {

  private FlowerColor flowerColor;
  private LeafShape leafShape;
  private Habitat habitat;

  @Min(value = 0, message = "A minimális egyezési küszöb 0 és 100 között lehet.")
  @Max(value = 100, message = "A minimális egyezési küszöb 0 és 100 között lehet.")
  private Integer minScore;
}
