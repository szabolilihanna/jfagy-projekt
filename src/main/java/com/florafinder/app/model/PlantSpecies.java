package com.florafinder.app.model;

import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a botanical plant species and its morphological traits.
 */
@Entity
@Table(name = "plant_species")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlantSpecies {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "common_name", nullable = false, length = 120)
  private String commonName;

  @Column(name = "latin_name", nullable = false, unique = true, length = 150)
  private String latinName;

  @Enumerated(EnumType.STRING)
  @Column(name = "flower_color", nullable = false, length = 30)
  private FlowerColor flowerColor;

  @Enumerated(EnumType.STRING)
  @Column(name = "leaf_shape", nullable = false, length = 30)
  private LeafShape leafShape;

  @Enumerated(EnumType.STRING)
  @Column(name = "habitat", nullable = false, length = 30)
  private Habitat habitat;

  @Enumerated(EnumType.STRING)
  @Column(name = "toxicity_level", nullable = false, length = 30)
  private ToxicityLevel toxicityLevel;
}
