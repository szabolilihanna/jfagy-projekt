package com.florafinder.app.dto;

import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload representing a scored botanical identification match with safety and rarity
 * metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdentificationResultDto {

  private Long speciesId;
  private String commonName;
  private String latinName;
  private FlowerColor flowerColor;
  private LeafShape leafShape;
  private Habitat habitat;
  private ToxicityLevel toxicityLevel;
  private int matchPercentage;
  private List<String> matchedCriteria;
  private boolean poisonWarning;
  private String warningMessage;
  private long observationCount;
  private String rarityStatus;
  private int rarityIndex;
}
