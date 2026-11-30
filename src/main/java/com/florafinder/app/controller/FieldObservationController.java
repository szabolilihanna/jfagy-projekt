package com.florafinder.app.controller;

import com.florafinder.app.dto.FieldObservationRequestDto;
import com.florafinder.app.dto.FieldObservationResponseDto;
import com.florafinder.app.service.FieldObservationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing CRUD endpoints for field observations.
 */
@RestController
@RequestMapping("/api/observations")
@RequiredArgsConstructor
public class FieldObservationController {

  private final FieldObservationService fieldObservationService;

  /**
   * Lists field observations, optionally filtered by plant species.
   *
   * @param plantSpeciesId optional plant species identifier filter
   * @return list of observations
   */
  @GetMapping
  public List<FieldObservationResponseDto> getAll(
      @RequestParam(required = false) Long plantSpeciesId) {
    if (plantSpeciesId != null) {
      return fieldObservationService.findByPlantSpeciesId(plantSpeciesId);
    }
    return fieldObservationService.findAll();
  }

  /**
   * Retrieves a field observation by identifier.
   *
   * @param id observation identifier
   * @return matching observation
   */
  @GetMapping("/{id}")
  public FieldObservationResponseDto getById(@PathVariable Long id) {
    return fieldObservationService.findById(id);
  }

  /**
   * Creates a new field observation.
   *
   * @param request validated request payload
   * @return created observation with HTTP 201
   */
  @PostMapping
  public ResponseEntity<FieldObservationResponseDto> create(
      @Valid @RequestBody FieldObservationRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(fieldObservationService.create(request));
  }

  /**
   * Updates an existing field observation.
   *
   * @param id observation identifier
   * @param request validated request payload
   * @return updated observation
   */
  @PutMapping("/{id}")
  public FieldObservationResponseDto update(
      @PathVariable Long id, @Valid @RequestBody FieldObservationRequestDto request) {
    return fieldObservationService.update(id, request);
  }

  /**
   * Deletes a field observation.
   *
   * @param id observation identifier
   * @return empty response with HTTP 204
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    fieldObservationService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
