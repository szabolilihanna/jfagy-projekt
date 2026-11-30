package com.florafinder.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.florafinder.app.dto.IdentificationRequestDto;
import com.florafinder.app.dto.IdentificationResultDto;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link PlantIdentificationService}.
 */
@ExtendWith(MockitoExtension.class)
class PlantIdentificationServiceTest {

  @Mock
  private PlantSpeciesRepository plantSpeciesRepository;

  @Mock
  private FieldObservationRepository fieldObservationRepository;

  @InjectMocks
  private PlantIdentificationService identificationService;

  private PlantSpecies belladonna;
  private PlantSpecies chamomile;
  private PlantSpecies poppy;
  private PlantSpecies pine;

  @BeforeEach
  void setUp() {
    belladonna = PlantSpecies.builder()
        .id(1L)
        .commonName("Nadragulya")
        .latinName("Atropa belladonna")
        .flowerColor(FlowerColor.PURPLE)
        .leafShape(LeafShape.OVAL)
        .habitat(Habitat.FOREST)
        .toxicityLevel(ToxicityLevel.DEADLY)
        .build();

    chamomile = PlantSpecies.builder()
        .id(2L)
        .commonName("Kamilla")
        .latinName("Matricaria chamomilla")
        .flowerColor(FlowerColor.WHITE)
        .leafShape(LeafShape.LINEAR)
        .habitat(Habitat.MEADOW)
        .toxicityLevel(ToxicityLevel.EDIBLE)
        .build();

    poppy = PlantSpecies.builder()
        .id(3L)
        .commonName("Pipacs")
        .latinName("Papaver rhoeas")
        .flowerColor(FlowerColor.RED)
        .leafShape(LeafShape.LOBED)
        .habitat(Habitat.MEADOW)
        .toxicityLevel(ToxicityLevel.MILDLY_TOXIC)
        .build();

    pine = PlantSpecies.builder()
        .id(4L)
        .commonName("Erdei fenyő")
        .latinName("Pinus sylvestris")
        .flowerColor(FlowerColor.NONE)
        .leafShape(LeafShape.NEEDLE)
        .habitat(Habitat.FOREST)
        .toxicityLevel(ToxicityLevel.HARMLESS)
        .build();
  }

  @Test
  void identifyShouldComputeFullPartialAndZeroMatchesSortedDescending() {
    IdentificationRequestDto request = IdentificationRequestDto.builder()
        .flowerColor(FlowerColor.PURPLE)
        .leafShape(LeafShape.OVAL)
        .habitat(Habitat.FOREST)
        .build();

    PlantSpecies partialColorOnly = PlantSpecies.builder()
        .id(5L)
        .commonName("Orgona")
        .latinName("Syringa vulgaris")
        .flowerColor(FlowerColor.PURPLE)
        .leafShape(LeafShape.HEART)
        .habitat(Habitat.URBAN)
        .toxicityLevel(ToxicityLevel.HARMLESS)
        .build();

    when(plantSpeciesRepository.findAll())
        .thenReturn(List.of(chamomile, pine, partialColorOnly, belladonna));
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(1L)).thenReturn(3L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(2L)).thenReturn(25L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(4L)).thenReturn(10L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(5L)).thenReturn(0L);

    List<IdentificationResultDto> results = identificationService.identify(request);

    assertThat(results).hasSize(4);

    IdentificationResultDto first = results.get(0);
    assertThat(first.getSpeciesId()).isEqualTo(1L);
    assertThat(first.getCommonName()).isEqualTo("Nadragulya");
    assertThat(first.getLatinName()).isEqualTo("Atropa belladonna");
    assertThat(first.getMatchPercentage()).isEqualTo(100);
    assertThat(first.getDangerWarning()).contains("VESZÉLY");
    assertThat(first.getTotalSpecimenCount()).isEqualTo(3L);
    assertThat(first.getRarityStatus()).isEqualTo("RARE");

    assertThat(results.get(1).getSpeciesId()).isEqualTo(5L);
    assertThat(results.get(1).getMatchPercentage()).isEqualTo(40);
    assertThat(results.get(1).getDangerWarning()).isNull();
    assertThat(results.get(1).getRarityStatus()).isEqualTo("RARE");

    assertThat(results.get(2).getSpeciesId()).isEqualTo(4L);
    assertThat(results.get(2).getMatchPercentage()).isEqualTo(25);
    assertThat(results.get(2).getRarityStatus()).isEqualTo("COMMON");

    assertThat(results.get(3).getSpeciesId()).isEqualTo(2L);
    assertThat(results.get(3).getMatchPercentage()).isEqualTo(0);
    assertThat(results.get(3).getRarityStatus()).isEqualTo("COMMON");
  }

  @Test
  void identifyShouldSortByCommonNameWhenMatchPercentagesTie() {
    IdentificationRequestDto request = IdentificationRequestDto.builder()
        .habitat(Habitat.MEADOW)
        .build();

    when(plantSpeciesRepository.findAll()).thenReturn(List.of(poppy, chamomile));
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(2L)).thenReturn(15L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(3L)).thenReturn(5L);

    List<IdentificationResultDto> results = identificationService.identify(request);

    assertThat(results).hasSize(2);
    assertThat(results.get(0).getCommonName()).isEqualTo("Kamilla");
    assertThat(results.get(0).getMatchPercentage()).isEqualTo(100);
    assertThat(results.get(1).getCommonName()).isEqualTo("Pipacs");
    assertThat(results.get(1).getMatchPercentage()).isEqualTo(100);
    assertThat(results.get(1).getDangerWarning()).contains("FIGYELEM");
  }

  @Test
  void identifyShouldScorePartialCriteriaWithOnlyLeafShapeProvided() {
    IdentificationRequestDto request = IdentificationRequestDto.builder()
        .leafShape(LeafShape.LINEAR)
        .build();

    when(plantSpeciesRepository.findAll()).thenReturn(List.of(chamomile, poppy));
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(2L)).thenReturn(12L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(3L)).thenReturn(1L);

    List<IdentificationResultDto> results = identificationService.identify(request);

    assertThat(results).hasSize(2);
    assertThat(results.get(0).getSpeciesId()).isEqualTo(2L);
    assertThat(results.get(0).getMatchPercentage()).isEqualTo(100);
    assertThat(results.get(1).getSpeciesId()).isEqualTo(3L);
    assertThat(results.get(1).getMatchPercentage()).isEqualTo(0);
  }

  @Test
  void identifyShouldFilterOutResultsBelowMinScore() {
    IdentificationRequestDto request = IdentificationRequestDto.builder()
        .flowerColor(FlowerColor.WHITE)
        .leafShape(LeafShape.LINEAR)
        .habitat(Habitat.MEADOW)
        .minScore(50)
        .build();

    when(plantSpeciesRepository.findAll()).thenReturn(List.of(chamomile, poppy, belladonna));
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(1L)).thenReturn(2L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(2L)).thenReturn(30L);
    when(fieldObservationRepository.sumSpecimenCountByPlantSpeciesId(3L)).thenReturn(4L);

    List<IdentificationResultDto> results = identificationService.identify(request);

    assertThat(results).hasSize(1);
    assertThat(results.get(0).getSpeciesId()).isEqualTo(2L);
    assertThat(results.get(0).getMatchPercentage()).isEqualTo(100);
  }

  @Test
  void identifyShouldReturnEmptyListWhenDatabaseHasNoSpecies() {
    IdentificationRequestDto request = IdentificationRequestDto.builder()
        .flowerColor(FlowerColor.RED)
        .build();

    when(plantSpeciesRepository.findAll()).thenReturn(List.of());

    List<IdentificationResultDto> results = identificationService.identify(request);

    assertThat(results).isEmpty();
    verifyNoInteractions(fieldObservationRepository);
  }

  @Test
  void identifyShouldThrowWhenRequestIsNull() {
    assertThatThrownBy(() -> identificationService.identify(null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("nem lehet üres");
    verifyNoInteractions(plantSpeciesRepository, fieldObservationRepository);
  }

  @Test
  void identifyShouldThrowWhenNoCriteriaProvided() {
    IdentificationRequestDto emptyRequest = IdentificationRequestDto.builder().build();

    assertThatThrownBy(() -> identificationService.identify(emptyRequest))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Legalább egy morfológiai jellemzőt");
    verifyNoInteractions(plantSpeciesRepository, fieldObservationRepository);
  }

  @Test
  void buildDangerWarningShouldReturnExpectedMessagesForAllToxicityLevels() {
    assertThat(identificationService.buildDangerWarning(ToxicityLevel.DEADLY))
        .contains("VESZÉLY");
    assertThat(identificationService.buildDangerWarning(ToxicityLevel.MILDLY_TOXIC))
        .contains("FIGYELEM");
    assertThat(identificationService.buildDangerWarning(ToxicityLevel.EDIBLE)).isNull();
    assertThat(identificationService.buildDangerWarning(ToxicityLevel.HARMLESS)).isNull();
  }

  @Test
  void calculateRarityStatusShouldRespectCommonSpecimenThreshold() {
    assertThat(identificationService.calculateRarityStatus(0L)).isEqualTo("RARE");
    assertThat(identificationService.calculateRarityStatus(9L)).isEqualTo("RARE");
    assertThat(identificationService.calculateRarityStatus(10L)).isEqualTo("COMMON");
    assertThat(identificationService.calculateRarityStatus(50L)).isEqualTo("COMMON");
  }
}
