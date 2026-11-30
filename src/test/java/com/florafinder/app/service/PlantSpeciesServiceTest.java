package com.florafinder.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.florafinder.app.dto.PlantSpeciesRequestDto;
import com.florafinder.app.dto.PlantSpeciesResponseDto;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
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
 * Unit tests for {@link PlantSpeciesService}.
 */
@ExtendWith(MockitoExtension.class)
class PlantSpeciesServiceTest {

  @Mock
  private PlantSpeciesRepository plantSpeciesRepository;

  @Mock
  private FieldObservationRepository fieldObservationRepository;

  @InjectMocks
  private PlantSpeciesService plantSpeciesService;

  private PlantSpecies existingSpecies;
  private PlantSpeciesRequestDto requestDto;

  @BeforeEach
  void setUp() {
    existingSpecies = PlantSpecies.builder()
        .id(1L)
        .commonName("Nadragulya")
        .latinName("Atropa belladonna")
        .flowerColor(FlowerColor.PURPLE)
        .leafShape(LeafShape.OVAL)
        .habitat(Habitat.FOREST)
        .toxicityLevel(ToxicityLevel.DEADLY)
        .build();

    requestDto = PlantSpeciesRequestDto.builder()
        .commonName("Nadragulya")
        .latinName("Atropa belladonna")
        .flowerColor(FlowerColor.PURPLE)
        .leafShape(LeafShape.OVAL)
        .habitat(Habitat.FOREST)
        .toxicityLevel(ToxicityLevel.DEADLY)
        .build();
  }

  @Test
  void findAllShouldReturnMappedSpeciesWithObservationCounts() {
    when(plantSpeciesRepository.findAll()).thenReturn(List.of(existingSpecies));
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(4L);

    List<PlantSpeciesResponseDto> result = plantSpeciesService.findAll();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getId()).isEqualTo(1L);
    assertThat(result.get(0).getCommonName()).isEqualTo("Nadragulya");
    assertThat(result.get(0).getObservationCount()).isEqualTo(4L);
  }

  @Test
  void findByIdShouldReturnMatchingSpecies() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(2L);

    PlantSpeciesResponseDto result = plantSpeciesService.findById(1L);

    assertThat(result.getId()).isEqualTo(1L);
    assertThat(result.getLatinName()).isEqualTo("Atropa belladonna");
    assertThat(result.getObservationCount()).isEqualTo(2L);
  }

  @Test
  void findByIdShouldThrowWhenSpeciesNotFound() {
    when(plantSpeciesRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> plantSpeciesService.findById(99L))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
  }

  @Test
  void createShouldPersistNewSpeciesWhenLatinNameIsUnique() {
    when(plantSpeciesRepository.existsByLatinNameIgnoreCase("Atropa belladonna"))
        .thenReturn(false);
    when(plantSpeciesRepository.save(any(PlantSpecies.class))).thenReturn(existingSpecies);
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(0L);

    PlantSpeciesResponseDto result = plantSpeciesService.create(requestDto);

    assertThat(result.getId()).isEqualTo(1L);
    assertThat(result.getCommonName()).isEqualTo("Nadragulya");
    assertThat(result.getObservationCount()).isZero();
    verify(plantSpeciesRepository).save(any(PlantSpecies.class));
  }

  @Test
  void createShouldThrowWhenLatinNameAlreadyExists() {
    when(plantSpeciesRepository.existsByLatinNameIgnoreCase("Atropa belladonna"))
        .thenReturn(true);

    assertThatThrownBy(() -> plantSpeciesService.create(requestDto))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Atropa belladonna");
    verify(plantSpeciesRepository, never()).save(any());
  }

  @Test
  void updateShouldSucceedWhenKeepingSameSpeciesLatinName() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(plantSpeciesRepository.findByLatinNameIgnoreCase("Atropa belladonna"))
        .thenReturn(Optional.of(existingSpecies));
    when(plantSpeciesRepository.save(existingSpecies)).thenReturn(existingSpecies);
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(1L);

    PlantSpeciesResponseDto result = plantSpeciesService.update(1L, requestDto);

    assertThat(result.getId()).isEqualTo(1L);
    assertThat(result.getObservationCount()).isEqualTo(1L);
    verify(plantSpeciesRepository).save(existingSpecies);
  }

  @Test
  void updateShouldSucceedWhenChangingToUnusedLatinName() {
    PlantSpeciesRequestDto updatedRequest = PlantSpeciesRequestDto.builder()
        .commonName("Fekete nadragulya")
        .latinName("Atropa belladonna var. lutea")
        .flowerColor(FlowerColor.YELLOW)
        .leafShape(LeafShape.OVAL)
        .habitat(Habitat.FOREST)
        .toxicityLevel(ToxicityLevel.DEADLY)
        .build();

    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(plantSpeciesRepository.findByLatinNameIgnoreCase("Atropa belladonna var. lutea"))
        .thenReturn(Optional.empty());
    when(plantSpeciesRepository.save(existingSpecies)).thenReturn(existingSpecies);
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(0L);

    PlantSpeciesResponseDto result = plantSpeciesService.update(1L, updatedRequest);

    assertThat(result.getCommonName()).isEqualTo("Fekete nadragulya");
    assertThat(result.getLatinName()).isEqualTo("Atropa belladonna var. lutea");
    assertThat(result.getFlowerColor()).isEqualTo(FlowerColor.YELLOW);
  }

  @Test
  void updateShouldThrowWhenLatinNameBelongsToAnotherSpecies() {
    PlantSpecies anotherSpecies = PlantSpecies.builder()
        .id(2L)
        .latinName("Atropa belladonna")
        .build();

    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(plantSpeciesRepository.findByLatinNameIgnoreCase("Atropa belladonna"))
        .thenReturn(Optional.of(anotherSpecies));

    assertThatThrownBy(() -> plantSpeciesService.update(1L, requestDto))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Atropa belladonna");
    verify(plantSpeciesRepository, never()).save(any());
  }

  @Test
  void updateShouldThrowWhenSpeciesNotFound() {
    when(plantSpeciesRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> plantSpeciesService.update(99L, requestDto))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
  }

  @Test
  void deleteShouldRemoveSpeciesWhenNoLinkedObservationsExist() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(0L);

    plantSpeciesService.delete(1L);

    verify(plantSpeciesRepository).delete(existingSpecies);
  }

  @Test
  void deleteShouldThrowWhenLinkedObservationsExist() {
    when(plantSpeciesRepository.findById(1L)).thenReturn(Optional.of(existingSpecies));
    when(fieldObservationRepository.countByPlantSpeciesId(1L)).thenReturn(3L);

    assertThatThrownBy(() -> plantSpeciesService.delete(1L))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("3 terepi észlelés");
    verify(plantSpeciesRepository, never()).delete(any());
  }

  @Test
  void deleteShouldThrowWhenSpeciesNotFound() {
    when(plantSpeciesRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> plantSpeciesService.delete(99L))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessageContaining("99");
  }
}
