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
 * Core botanical identification engine implementing weighted trait scoring, toxicity alerts, and
 * rarity index calculation.
 */
@Service
@RequiredArgsConstructor
public class PlantIdentificationService {

  static final int FLOWER_COLOR_WEIGHT = 45;
  static final int LEAF_SHAPE_WEIGHT = 35;
  static final int HABITAT_WEIGHT = 20;

  private final PlantSpeciesRepository plantSpeciesRepository;
  private final FieldObservationRepository fieldObservationRepository;

  /**
   * Evaluates all stored plant species against the provided morphological criteria and returns a
   * ranked list of matching candidates with toxicity warnings and rarity metrics.
   *
   * @param request observed plant characteristics
   * @return ranked list of matching species
   * @throws IllegalArgumentException if no identification criteria are supplied
   */
  @Transactional(readOnly = true)
  public List<IdentificationResultDto> identify(IdentificationRequestDto request) {
    validateRequest(request);
    int threshold = request.getMinScore() != null ? request.getMinScore() : 1;

    List<IdentificationResultDto> results = new ArrayList<>();
    for (PlantSpecies species : plantSpeciesRepository.findAll()) {
      IdentificationResultDto result = evaluateSpecies(species, request);
      if (result.getMatchPercentage() >= threshold) {
        results.add(result);
      }
    }

    results.sort(Comparator
        .comparingInt(IdentificationResultDto::getMatchPercentage).reversed()
        .thenComparing(Comparator.comparingInt(
            (IdentificationResultDto r) -> toxicityPriority(r.getToxicityLevel())).reversed())
        .thenComparing(IdentificationResultDto::getCommonName));
    return results;
  }

  /**
   * Determines the warning message for a given toxicity level.
   *
   * @param toxicityLevel toxicity classification
   * @return localized Hungarian warning message
   */
  public String buildWarningMessage(ToxicityLevel toxicityLevel) {
    if (toxicityLevel == null) {
      return "Ismeretlen mérgezőségi besorolás – kezelje óvatosan!";
    }
    return switch (toxicityLevel) {
      case DEADLY ->
          "VESZÉLY! Halálosan mérgező faj – ne érintse meg és ne fogyassza el!";
      case MILDLY_TOXIC ->
          "FIGYELEM! Enyhén mérgező faj – fogyasztása kerülendő.";
      case HARMLESS ->
          "Ártalmatlan, nem mérgező faj.";
      case EDIBLE ->
          "Ehető faj.";
    };
  }

  /**
   * Determines whether a toxicity level requires an active poison warning alert.
   *
   * @param toxicityLevel toxicity classification
   * @return true for {@link ToxicityLevel#DEADLY} and {@link ToxicityLevel#MILDLY_TOXIC}
   */
  public boolean isPoisonWarningRequired(ToxicityLevel toxicityLevel) {
    return toxicityLevel == ToxicityLevel.DEADLY || toxicityLevel == ToxicityLevel.MILDLY_TOXIC;
  }

  /**
   * Calculates the rarity status label based on recorded field observation count.
   *
   * @param observationCount total recorded observations for the species
   * @return rarity status code
   */
  public String calculateRarityStatus(long observationCount) {
    if (observationCount <= 0) {
      return "CRITICAL_RARE";
    }
    if (observationCount <= 2) {
      return "RARE";
    }
    if (observationCount <= 5) {
      return "UNCOMMON";
    }
    return "COMMON";
  }

  /**
   * Calculates a numeric rarity index between 15 (common) and 100 (unobserved/critical rare).
   *
   * @param observationCount total recorded observations for the species
   * @return rarity index on a 0-100 scale
   */
  public int calculateRarityIndex(long observationCount) {
    if (observationCount <= 0) {
      return 100;
    }
    if (observationCount <= 2) {
      return 75;
    }
    if (observationCount <= 5) {
      return 45;
    }
    return 15;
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
    List<String> matchedCriteria = new ArrayList<>();

    if (request.getFlowerColor() != null) {
      maxScore += FLOWER_COLOR_WEIGHT;
      if (request.getFlowerColor() == species.getFlowerColor()) {
        earnedScore += FLOWER_COLOR_WEIGHT;
        matchedCriteria.add("FLOWER_COLOR");
      }
    }

    if (request.getLeafShape() != null) {
      maxScore += LEAF_SHAPE_WEIGHT;
      if (request.getLeafShape() == species.getLeafShape()) {
        earnedScore += LEAF_SHAPE_WEIGHT;
        matchedCriteria.add("LEAF_SHAPE");
      }
    }

    if (request.getHabitat() != null) {
      maxScore += HABITAT_WEIGHT;
      if (request.getHabitat() == species.getHabitat()) {
        earnedScore += HABITAT_WEIGHT;
        matchedCriteria.add("HABITAT");
      }
    }

    int matchPercentage = (int) Math.round((earnedScore * 100.0) / maxScore);
    long observationCount = fieldObservationRepository.countByPlantSpeciesId(species.getId());

    return IdentificationResultDto.builder()
        .speciesId(species.getId())
        .commonName(species.getCommonName())
        .latinName(species.getLatinName())
        .flowerColor(species.getFlowerColor())
        .leafShape(species.getLeafShape())
        .habitat(species.getHabitat())
        .toxicityLevel(species.getToxicityLevel())
        .matchPercentage(matchPercentage)
        .matchedCriteria(matchedCriteria)
        .poisonWarning(isPoisonWarningRequired(species.getToxicityLevel()))
        .warningMessage(buildWarningMessage(species.getToxicityLevel()))
        .observationCount(observationCount)
        .rarityStatus(calculateRarityStatus(observationCount))
        .rarityIndex(calculateRarityIndex(observationCount))
        .build();
  }

  private int toxicityPriority(ToxicityLevel level) {
    if (level == null) {
      return 0;
    }
    return switch (level) {
      case DEADLY -> 4;
      case MILDLY_TOXIC -> 3;
      case HARMLESS -> 2;
      case EDIBLE -> 1;
    };
  }
}
