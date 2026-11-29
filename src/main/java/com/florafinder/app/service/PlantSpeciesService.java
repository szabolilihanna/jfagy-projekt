package com.florafinder.app.service;

import com.florafinder.app.dto.PlantSpeciesRequestDto;
import com.florafinder.app.dto.PlantSpeciesResponseDto;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling CRUD operations and business validations for {@link PlantSpecies}.
 */
@Service
@RequiredArgsConstructor
public class PlantSpeciesService {

  private final PlantSpeciesRepository plantSpeciesRepository;
  private final FieldObservationRepository fieldObservationRepository;

  /**
   * Retrieves all plant species with their observation counts.
   *
   * @return list of plant species DTOs
   */
  @Transactional(readOnly = true)
  public List<PlantSpeciesResponseDto> findAll() {
    return plantSpeciesRepository.findAll().stream()
        .map(this::toResponseDto)
        .toList();
  }

  /**
   * Retrieves a single plant species by identifier.
   *
   * @param id plant species identifier
   * @return matching plant species DTO
   * @throws NoSuchElementException if the plant species does not exist
   */
  @Transactional(readOnly = true)
  public PlantSpeciesResponseDto findById(Long id) {
    PlantSpecies species = getEntityOrThrow(id);
    return toResponseDto(species);
  }

  /**
   * Creates a new plant species after enforcing Latin name uniqueness.
   *
   * @param request validated plant species request payload
   * @return created plant species DTO
   * @throws IllegalStateException if a species with the same Latin name already exists
   */
  @Transactional
  public PlantSpeciesResponseDto create(PlantSpeciesRequestDto request) {
    if (plantSpeciesRepository.existsByLatinNameIgnoreCase(request.getLatinName())) {
      throw new IllegalStateException(
          "Már létezik növényfaj ezzel a latin névvel: " + request.getLatinName());
    }
    PlantSpecies species = PlantSpecies.builder()
        .commonName(request.getCommonName())
        .latinName(request.getLatinName())
        .flowerColor(request.getFlowerColor())
        .leafShape(request.getLeafShape())
        .habitat(request.getHabitat())
        .toxicityLevel(request.getToxicityLevel())
        .build();
    PlantSpecies saved = plantSpeciesRepository.save(species);
    return toResponseDto(saved);
  }

  /**
   * Updates an existing plant species by identifier.
   *
   * @param id plant species identifier
   * @param request updated fields
   * @return updated plant species DTO
   * @throws NoSuchElementException if the plant species does not exist
   * @throws IllegalStateException if the new Latin name collides with another species
   */
  @Transactional
  public PlantSpeciesResponseDto update(Long id, PlantSpeciesRequestDto request) {
    PlantSpecies existing = getEntityOrThrow(id);
    plantSpeciesRepository.findByLatinNameIgnoreCase(request.getLatinName())
        .ifPresent(other -> {
          if (!other.getId().equals(id)) {
            throw new IllegalStateException(
                "Másik növényfaj már használja ezt a latin nevet: "
                    + request.getLatinName());
          }
        });

    existing.setCommonName(request.getCommonName());
    existing.setLatinName(request.getLatinName());
    existing.setFlowerColor(request.getFlowerColor());
    existing.setLeafShape(request.getLeafShape());
    existing.setHabitat(request.getHabitat());
    existing.setToxicityLevel(request.getToxicityLevel());

    PlantSpecies saved = plantSpeciesRepository.save(existing);
    return toResponseDto(saved);
  }

  /**
   * Deletes a plant species if it has no associated field observations (no cascade delete).
   *
   * @param id plant species identifier
   * @throws NoSuchElementException if the plant species does not exist
   * @throws IllegalStateException if one or more field observations reference the species
   */
  @Transactional
  public void delete(Long id) {
    PlantSpecies existing = getEntityOrThrow(id);
    long linkedObservations = fieldObservationRepository.countByPlantSpeciesId(id);
    if (linkedObservations > 0) {
      throw new IllegalStateException(
          "A növényfaj nem törölhető, mert " + linkedObservations
              + " terepi észlelés hivatkozik rá.");
    }
    plantSpeciesRepository.delete(existing);
  }

  private PlantSpecies getEntityOrThrow(Long id) {
    return plantSpeciesRepository.findById(id)
        .orElseThrow(() -> new NoSuchElementException(
            "A növényfaj nem található, azonosító: " + id));
  }

  private PlantSpeciesResponseDto toResponseDto(PlantSpecies species) {
    long count = fieldObservationRepository.countByPlantSpeciesId(species.getId());
    return PlantSpeciesResponseDto.builder()
        .id(species.getId())
        .commonName(species.getCommonName())
        .latinName(species.getLatinName())
        .flowerColor(species.getFlowerColor())
        .leafShape(species.getLeafShape())
        .habitat(species.getHabitat())
        .toxicityLevel(species.getToxicityLevel())
        .observationCount(count)
        .build();
  }
}
