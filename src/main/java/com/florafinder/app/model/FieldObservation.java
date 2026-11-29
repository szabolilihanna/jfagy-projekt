package com.florafinder.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a field observation linked to a specific plant species.
 */
@Entity
@Table(name = "field_observations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldObservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "location_name", nullable = false, length = 150)
  private String locationName;

  @Column(name = "observed_date", nullable = false)
  private LocalDate observedDate;

  @Column(name = "specimen_count", nullable = false)
  private Integer specimenCount;

  @Column(name = "notes", length = 1000)
  private String notes;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "plant_species_id", nullable = false)
  private PlantSpecies plantSpecies;
}
