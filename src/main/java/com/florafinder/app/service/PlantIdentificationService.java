package com.florafinder.app.service;

import com.florafinder.app.dto.IdentificationRequestDto;
import com.florafinder.app.dto.IdentificationResultDto;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.model.enums.ToxicityLevel;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core botanical identification engine implementing weighted trait scoring, toxicity warnings, and
 * specimen-based rarity classification.
 */
@Service
@RequiredArgsConstructor
public class PlantIdentificationService {

  static final int FLOWER_COLOR_WEIGHT = 40;
  static final int LEAF_SHAPE_WEIGHT = 30;
  static final int HABITAT_WEIGHT = 30;
  static final long COMMON_SPECIMEN_THRESHOLD = 10L;

  private final PlantSpeciesRepository plantSpeciesRepository;
  private final FieldObservationRepository fieldObservationRepository;

  /**
   * Evaluates all stored plant species against the provided morphological criteria and returns a
   * list sorted by match percentage descending.
   *
   * @param request observed plant characteristics
   * @return ranked list of identification results
   * @throws IllegalArgumentException if no identification criteria are supplied
   */
  @Transactional(readOnly = true)
  public List<IdentificationResultDto> identify(IdentificationRequestDto request) {
    validateRequest(request);
    int threshold = request.getMinScore() != null ? request.getMinScore() : 0;

    List<IdentificationResultDto> results = new ArrayList<>();
    for (PlantSpecies species : plantSpeciesRepository.findAll()) {
      IdentificationResultDto result = evaluateSpecies(species, request);
      if (result.getMatchPercentage() > 0 && result.getMatchPercentage() >= threshold) {
        results.add(result);
      }
    }

    results.sort(Comparator
        .comparingInt(IdentificationResultDto::getMatchPercentage).reversed()
        .thenComparing(IdentificationResultDto::getCommonName));
    return results;
  }

  /**
   * Builds a danger warning message for toxic plant species.
   *
   * @param toxicityLevel toxicity classification
   * @return Hungarian warning message for {@link ToxicityLevel#DEADLY} or
   *     {@link ToxicityLevel#MILDLY_TOXIC}, or {@code null} otherwise
   */
  public String buildDangerWarning(ToxicityLevel toxicityLevel) {
    if (toxicityLevel == ToxicityLevel.DEADLY) {
      return "VESZÉLY! Halálosan mérgező faj – ne érintse meg és ne fogyassza el!";
    }
    if (toxicityLevel == ToxicityLevel.MILDLY_TOXIC) {
      return "FIGYELEM! Enyhén mérgező faj – fogyasztása kerülendő.";
    }
    return null;
  }

  /**
   * Calculates the rarity status based on the total observed specimen count.
   *
   * @param totalSpecimenCount aggregated specimen count across all observations
   * @return {@code "COMMON"} if total specimens are at least {@value #COMMON_SPECIMEN_THRESHOLD},
   *     otherwise {@code "RARE"}
   */
  public String calculateRarityStatus(long totalSpecimenCount) {
    return totalSpecimenCount >= COMMON_SPECIMEN_THRESHOLD ? "COMMON" : "RARE";
  }

  private void validateRequest(IdentificationRequestDto request) {
    if (request == null) {
      throw new IllegalArgumentException("A határozási kérés nem lehet üres.");
    }
    boolean hasAnyCriterion = request.getFlowerColor() != null
        || request.getLeafShape() != null
        || request.getHabitat() != null;
    if (!hasAnyCriterion) {
      throw new IllegalArgumentException(
          "Legalább egy morfológiai jellemzőt (virágszín, levélforma vagy élőhely) "
              + "meg kell adni.");
    }
  }

  private IdentificationResultDto evaluateSpecies(
      PlantSpecies species, IdentificationRequestDto request) {
    int maxScore = 0;
    int earnedScore = 0;

    if (request.getFlowerColor() != null) {
      maxScore += FLOWER_COLOR_WEIGHT;
      if (request.getFlowerColor() == species.getFlowerColor()) {
        earnedScore += FLOWER_COLOR_WEIGHT;
      }
    }

    if (request.getLeafShape() != null) {
      maxScore += LEAF_SHAPE_WEIGHT;
      if (request.getLeafShape() == species.getLeafShape()) {
        earnedScore += LEAF_SHAPE_WEIGHT;
      }
    }

    if (request.getHabitat() != null) {
      maxScore += HABITAT_WEIGHT;
      if (request.getHabitat() == species.getHabitat()) {
        earnedScore += HABITAT_WEIGHT;
      }
    }

    int matchPercentage = (int) Math.round((earnedScore * 100.0) / maxScore);
    long totalSpecimens =
        fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(species.getId());

    return IdentificationResultDto.builder()
        .speciesId(species.getId())
        .commonName(species.getCommonName())
        .latinName(species.getLatinName())
        .flowerColor(species.getFlowerColor())
        .leafShape(species.getLeafShape())
        .habitat(species.getHabitat())
        .toxicityLevel(species.getToxicityLevel())
        .matchPercentage(matchPercentage)
        .dangerWarning(buildDangerWarning(species.getToxicityLevel()))
        .totalSpecimenCount(totalSpecimens)
        .rarityStatus(calculateRarityStatus(totalSpecimens))
        .build();
  }
}
