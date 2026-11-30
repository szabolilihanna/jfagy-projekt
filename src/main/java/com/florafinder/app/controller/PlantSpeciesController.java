package com.florafinder.app.controller;

import com.florafinder.app.dto.PlantSpeciesRequestDto;
import com.florafinder.app.dto.PlantSpeciesResponseDto;
import com.florafinder.app.service.PlantSpeciesService;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing CRUD endpoints for plant species.
 */
@RestController
@RequestMapping("/api/plants")
@RequiredArgsConstructor
public class PlantSpeciesController {

  private final PlantSpeciesService plantSpeciesService;

  /**
   * Lists all plant species.
   *
   * @return list of plant species
   */
  @GetMapping
  public List<PlantSpeciesResponseDto> getAll() {
    return plantSpeciesService.findAll();
  }

  /**
   * Retrieves a plant species by identifier.
   *
   * @param id plant species identifier
   * @return matching plant species
   */
  @GetMapping("/{id}")
  public PlantSpeciesResponseDto getById(@PathVariable Long id) {
    return plantSpeciesService.findById(id);
  }

  /**
   * Creates a new plant species.
   *
   * @param request validated request payload
   * @return created plant species with HTTP 201
   */
  @PostMapping
  public ResponseEntity<PlantSpeciesResponseDto> create(
      @Valid @RequestBody PlantSpeciesRequestDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(plantSpeciesService.create(request));
  }

  /**
   * Updates an existing plant species.
   *
   * @param id plant species identifier
   * @param request validated request payload
   * @return updated plant species
   */
  @PutMapping("/{id}")
  public PlantSpeciesResponseDto update(
      @PathVariable Long id, @Valid @RequestBody PlantSpeciesRequestDto request) {
    return plantSpeciesService.update(id, request);
  }

  /**
   * Deletes a plant species.
   *
   * @param id plant species identifier
   * @return empty response with HTTP 204
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    plantSpeciesService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
