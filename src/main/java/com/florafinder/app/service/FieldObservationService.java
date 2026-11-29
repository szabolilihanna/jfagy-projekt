package com.florafinder.app.service;

import com.florafinder.app.dto.FieldObservationRequestDto;
import com.florafinder.app.dto.FieldObservationResponseDto;
import com.florafinder.app.model.FieldObservation;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling CRUD operations for {@link FieldObservation} entities.
 */
@Service
@RequiredArgsConstructor
public class FieldObservationService {

  private final FieldObservationRepository fieldObservationRepository;
  private final PlantSpeciesRepository plantSpeciesRepository;

  /**
   * Retrieves all recorded field observations.
   *
   * @return list of field observation DTOs
   */
  @Transactional(readOnly = true)
  public List<FieldObservationResponseDto> findAll() {
    return fieldObservationRepository.findAll().stream()
        .map(this::toResponseDto)
        .toList();
  }

  /**
   * Retrieves all field observations for a specific plant species.
   *
   * @param plantSpeciesId plant species identifier
   * @return list of observations referencing the given plant species
   * @throws NoSuchElementException if the plant species does not exist
   */
  @Transactional(readOnly = true)
  public List<FieldObservationResponseDto> findByPlantSpeciesId(Long plantSpeciesId) {
    if (!plantSpeciesRepository.existsById(plantSpeciesId)) {
      throw new NoSuchElementException(
          "A növényfaj nem található, azonosító: " + plantSpeciesId);
    }
    return fieldObservationRepository.findByPlantSpeciesId(plantSpeciesId).stream()
        .map(this::toResponseDto)
        .toList();
  }

  /**
   * Retrieves a single field observation by identifier.
   *
   * @param id observation identifier
   * @return matching field observation DTO
   * @throws NoSuchElementException if the observation does not exist
   */
  @Transactional(readOnly = true)
  public FieldObservationResponseDto findById(Long id) {
    FieldObservation observation = getEntityOrThrow(id);
    return toResponseDto(observation);
  }

  /**
   * Creates a new field observation linked to an existing plant species.
   *
   * @param request validated observation payload
   * @return created observation DTO
   * @throws NoSuchElementException if the referenced plant species does not exist
   */
  @Transactional
  public FieldObservationResponseDto create(FieldObservationRequestDto request) {
    PlantSpecies species = getPlantSpeciesOrThrow(request.getPlantSpeciesId());
    FieldObservation observation = FieldObservation.builder()
        .plantSpecies(species)
        .locationName(request.getLocationName())
        .observedDate(request.getObservedDate())
        .specimenCount(request.getSpecimenCount())
        .notes(request.getNotes())
        .build();
    FieldObservation saved = fieldObservationRepository.save(observation);
    return toResponseDto(saved);
  }

  /**
   * Updates an existing field observation.
   *
   * @param id observation identifier
   * @param request updated observation fields
   * @return updated observation DTO
   * @throws NoSuchElementException if the observation or referenced plant species does not exist
   */
  @Transactional
  public FieldObservationResponseDto update(Long id, FieldObservationRequestDto request) {
    FieldObservation existing = getEntityOrThrow(id);
    PlantSpecies species = getPlantSpeciesOrThrow(request.getPlantSpeciesId());

    existing.setPlantSpecies(species);
    existing.setLocationName(request.getLocationName());
    existing.setObservedDate(request.getObservedDate());
    existing.setSpecimenCount(request.getSpecimenCount());
    existing.setNotes(request.getNotes());

    FieldObservation saved = fieldObservationRepository.save(existing);
    return toResponseDto(saved);
  }

  /**
   * Deletes an existing field observation by identifier.
   *
   * @param id observation identifier
   * @throws NoSuchElementException if the observation does not exist
   */
  @Transactional
  public void delete(Long id) {
    FieldObservation existing = getEntityOrThrow(id);
    fieldObservationRepository.delete(existing);
  }

  private FieldObservation getEntityOrThrow(Long id) {
    return fieldObservationRepository.findById(id)
        .orElseThrow(() -> new NoSuchElementException(
            "A terepi észlelés nem található, azonosító: " + id));
  }

  private PlantSpecies getPlantSpeciesOrThrow(Long plantSpeciesId) {
    return plantSpeciesRepository.findById(plantSpeciesId)
        .orElseThrow(() -> new NoSuchElementException(
            "A megadott növényfaj nem található, azonosító: " + plantSpeciesId));
  }

  private FieldObservationResponseDto toResponseDto(FieldObservation observation) {
    PlantSpecies species = observation.getPlantSpecies();
    return FieldObservationResponseDto.builder()
        .id(observation.getId())
        .plantSpeciesId(species.getId())
        .plantCommonName(species.getCommonName())
        .plantLatinName(species.getLatinName())
        .toxicityLevel(species.getToxicityLevel())
        .locationName(observation.getLocationName())
        .observedDate(observation.getObservedDate())
        .specimenCount(observation.getSpecimenCount())
        .notes(observation.getNotes())
        .build();
  }
}
