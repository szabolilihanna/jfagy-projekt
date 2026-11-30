package com.florafinder.app.repository;

import com.florafinder.app.model.FieldObservation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link FieldObservation} entities.
 */
public interface FieldObservationRepository extends JpaRepository<FieldObservation, Long> {

  /**
   * Finds all field observations recorded for a given plant species.
   *
   * @param plantSpeciesId identifier of the plant species
   * @return list of matching observations
   */
  List<FieldObservation> findByPlantSpeciesId(Long plantSpeciesId);

  /**
   * Counts how many observations exist for the given plant species.
   *
   * @param plantSpeciesId identifier of the plant species
   * @return number of observations referencing the species
   */
  long countByPlantSpeciesId(Long plantSpeciesId);

  /**
   * Checks whether any field observations reference the given plant species.
   *
   * @param plantSpeciesId identifier of the plant species
   * @return true if at least one observation exists for the species
   */
  boolean existsByPlantSpeciesId(Long plantSpeciesId);

  /**
   * Sums the total observed specimen count for a given plant species.
   *
   * @param plantSpeciesId identifier of the plant species
   * @return aggregated specimen count across all observations (0 if none exist)
   */
  @Query("SELECT COALESCE(SUM(o.specimenCount), 0) FROM FieldObservation o "
      + "WHERE o.plantSpecies.id = :plantSpeciesId")
  long sumSpecimenCountByPlantSpeciesId(@Param("plantSpeciesId") Long plantSpeciesId);
}
