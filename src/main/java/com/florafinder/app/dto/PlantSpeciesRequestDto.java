package com.florafinder.app.dto;

import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating or updating a plant species.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlantSpeciesRequestDto {

  @NotBlank(message = "A magyar közönséges név megadása kötelező.")
  @Size(max = 120, message = "A név legfeljebb 120 karakter lehet.")
  private String commonName;

  @NotBlank(message = "A latin név megadása kötelező.")
  @Size(max = 150, message = "A latin név legfeljebb 150 karakter lehet.")
  private String latinName;

  @NotNull(message = "A virágszín megadása kötelező.")
  private FlowerColor flowerColor;

  @NotNull(message = "A levélforma megadása kötelező.")
  private LeafShape leafShape;

  @NotNull(message = "Az élőhely megadása kötelező.")
  private Habitat habitat;

  @NotNull(message = "A mérgezőségi szint megadása kötelező.")
  private ToxicityLevel toxicityLevel;
}
