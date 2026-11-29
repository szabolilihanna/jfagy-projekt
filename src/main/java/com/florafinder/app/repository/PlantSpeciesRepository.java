package com.florafinder.app.repository;

import com.florafinder.app.model.PlantSpecies;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link PlantSpecies} entities.
 */
public interface PlantSpeciesRepository extends JpaRepository<PlantSpecies, Long> {

  /**
   * Finds a plant species by its Latin name ignoring case.
   *
   * @param latinName Latin name to search for
   * @return optional matching plant species
   */
  Optional<PlantSpecies> findByLatinNameIgnoreCase(String latinName);

  /**
   * Checks whether a plant species exists with the given Latin name ignoring case.
   *
   * @param latinName Latin name to check
   * @return true if a matching species exists
   */
  boolean existsByLatinNameIgnoreCase(String latinName);
}
