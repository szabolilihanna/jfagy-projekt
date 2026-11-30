package com.florafinder.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.florafinder.app.dto.FieldObservationRequestDto;
import com.florafinder.app.dto.FieldObservationResponseDto;
import com.florafinder.app.model.FieldObservation;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link FieldObservationService}.
 */
@ExtendWith(MockitoExtension.class)
class FieldObservationServiceTest {

  @Mock
  private FieldObservationRepository fieldObservationRepository;

  @Mock
  private PlantSpeciesRepository plantSpeciesRepository;

  @InjectMocks
  private FieldObservationService fieldObservationService;

  private PlantSpecies species;
  private FieldObservation observation;
  private FieldObservationRequestDto requestDto;

  @BeforeEach
  void setUp() {
    species = PlantSpecies.builder()
        .id(1L)
        .commonName("Kamilla")
        .latinName("Matricaria chamomilla")
        .flowerColor(FlowerColor.WHITE)
        .leafShape(LeafShape.LINEAR)
        .habitat(Habitat.MEADOW)
        .toxicityLevel(ToxicityLevel.EDIBLE)
        .build();

    observation = FieldObservation.builder()
        .id(10L)
        .plantSpecies(species)
        .locationName("Hortobágy - Máta")
        .observedDate(LocalDate.of(2026, 5, 22))
        .specimenCount(45)
        .notes("Bőséges virágzás.")
        .build();

    requestDto = FieldObservationRequestDto.builder()
        .plantSpeciesId(1L)
        .locationName("Hortobágy - Máta")
        .observedDate(LocalDate.of(2026, 5, 22))
        .specimenCount(45)
        .notes("Bőséges virágzás.")
        .build();
  }

  @Test
  void findAllShouldReturnMappedObservations() {
    when(fieldObservationRepository.findAll()).thenReturn(List.of(observation));

    List<FieldObservationResponseDto> result = fieldObservationService.findAll();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getId()).isEqualTo(10L);
    assertThat(result.get(0).getPlantCommonName()).isEqualTo("Kamilla");
    assertThat(result.get(0).getSpecimenCount()).isEqualTo(45);
  }

  @Test
  void findByPlantSpeciesIdShouldReturnObservationsWhenSpeciesExists() {
    when(plantSpeciesRepository.existsById(1L)).thenReturn(true);
    when(fieldObservationRepository.findByPlantSpeciesId(1L)).thenReturn(List.of(observation));

    List<FieldObservationResponseDto> result = fieldObservationService.findByPlantSpeciesId(1L);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getPlantSpeciesId()).isEqualTo(1L);
    assertThat(result.get(0).getLocationName()).isEqualTo("Hortobágy - Máta");
  }

  @Test
  void findByPlantSpeciesIdShouldThrowWhenSpeciesDoesNotExist() {
    when(plantSpeciesRepository.existsById(99L)).thenReturn(false);

    assertThatThrownBy(() -> fieldObservationService.findByPlantSpeciesId(99L))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
    verify(fieldObservationRepository, never()).findByPlantSpeciesId(any());
  }

  @Test
  void findByIdShouldReturnMatchingObservation() {
    when(fieldObservationRepository.findById(10L)).thenReturn(Optional.of(observation));

    FieldObservationResponseDto result = fieldObservationService.findById(10L);

    assertThat(result.getId()).isEqualTo(10L);
    assertThat(result.getPlantLatinName()).isEqualTo("Matricaria chamomilla");
    assertThat(result.getToxicityLevel()).isEqualTo(ToxicityLevel.EDIBLE);
  }

  @Test
  void findByIdShouldThrowWhenObservationNotFound() {
    when(fieldObservationRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fieldObservationService.findById(99L))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
  }

  @Test
  void createShouldPersistObservationWhenPlantSpeciesExists() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(species));
    when(fieldObservationRepository.save(any(FieldObservation.class))).thenReturn(observation);

    FieldObservationResponseDto result = fieldObservationService.create(requestDto);

    assertThat(result.getId()).isEqualTo(10L);
    assertThat(result.getPlantSpeciesId()).isEqualTo(1L);
    verify(fieldObservationRepository).save(any(FieldObservation.class));
  }

  @Test
  void createShouldThrowWhenPlantSpeciesDoesNotExist() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fieldObservationService.create(requestDto))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("1");
    verify(fieldObservationRepository, never()).save(any());
  }

  @Test
  void updateShouldModifyExistingObservation() {
    FieldObservationRequestDto updatedRequest = FieldObservationRequestDto.builder()
        .plantSpeciesId(1L)
        .locationName("Debrecen - Nagyerdő")
        .observedDate(LocalDate.of(2026, 6, 1))
        .specimenCount(12)
        .notes("Frissített megjegyzés.")
        .build();

    when(fieldObservationRepository.findById(10L)).thenReturn(Optional.of(observation));
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(species));
    when(fieldObservationRepository.save(observation)).thenReturn(observation);

    FieldObservationResponseDto result = fieldObservationService.update(10L, updatedRequest);

    assertThat(result.getLocationName()).isEqualTo("Debrecen - Nagyerdő");
    assertThat(result.getSpecimenCount()).isEqualTo(12);
    assertThat(result.getNotes()).isEqualTo("Frissített megjegyzés.");
  }

  @Test
  void updateShouldThrowWhenObservationNotFound() {
    when(fieldObservationRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fieldObservationService.update(99L, requestDto))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
    verify(fieldObservationRepository, never()).save(any());
  }

  @Test
  void updateShouldThrowWhenReferencedPlantSpeciesNotFound() {
    when(fieldObservationRepository.findById(10L)).thenReturn(Optional.of(observation));
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fieldObservationService.update(10L, requestDto))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("1");
    verify(fieldObservationRepository, never()).save(any());
  }

  @Test
  void deleteShouldRemoveExistingObservation() {
    when(fieldObservationRepository.findById(10L)).thenReturn(Optional.of(observation));

    fieldObservationService.delete(10L);

    verify(fieldObservationRepository).delete(observation);
  }

  @Test
  void deleteShouldThrowWhenObservationNotFound() {
    when(fieldObservationRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fieldObservationService.delete(99L))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
    verify(fieldObservationRepository, never()).delete(any());
  }
}
