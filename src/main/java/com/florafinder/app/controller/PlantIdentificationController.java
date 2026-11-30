package com.florafinder.app.controller;

import com.florafinder.app.dto.IdentificationRequestDto;
import com.florafinder.app.dto.IdentificationResultDto;
import com.florafinder.app.service.PlantIdentificationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the botanical identification endpoint.
 */
@RestController
@RequestMapping("/api/identify")
@RequiredArgsConstructor
public class PlantIdentificationController {

  private final PlantIdentificationService plantIdentificationService;

  /**
   * Scores all stored species against the observed traits.
   *
   * @param request observed flower color, leaf shape and habitat
   * @return results sorted by match percentage descending
   */
  @PostMapping
  public List<IdentificationResultDto> identify(
      @Valid @RequestBody IdentificationRequestDto request) {
    return plantIdentificationService.identify(request);
  }
}
