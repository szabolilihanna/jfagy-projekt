package com.florafinder.app.config;

import com.florafinder.app.model.AppUser;
import com.florafinder.app.model.FieldObservation;
import com.florafinder.app.model.PlantSpecies;
import com.florafinder.app.model.enums.FlowerColor;
import com.florafinder.app.model.enums.Habitat;
import com.florafinder.app.model.enums.LeafShape;
import com.florafinder.app.model.enums.ToxicityLevel;
import com.florafinder.app.repository.AppUserRepository;
import com.florafinder.app.repository.FieldObservationRepository;
import com.florafinder.app.repository.PlantSpeciesRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Populates initial user credentials, sample Hungarian plant species, and field observations on
 * startup when the database is empty.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

  private final AppUserRepository appUserRepository;
  private final PlantSpeciesRepository plantSpeciesRepository;
  private final FieldObservationRepository fieldObservationRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Executes seed data initialization when the database tables are empty.
   *
   * @param args application startup arguments
   */
  @Override
  public void run(String... args) {
    seedUsers();
    List<PlantSpecies> species = seedPlantSpecies();
    seedFieldObservations(species);
  }

  private void seedUsers() {
    if (appUserRepository.count() > 0) {
      return;
    }
    appUserRepository.save(AppUser.builder()
        .username("admin")
        .password(passwordEncoder.encode("admin123"))
        .build());
  }

  private List<PlantSpecies> seedPlantSpecies() {
    if (plantSpeciesRepository.count() > 0) {
      return plantSpeciesRepository.findAll();
    }
    return plantSpeciesRepository.saveAll(List.of(
        PlantSpecies.builder()
            .commonName("Nadragulya")
            .latinName("Atropa belladonna")
            .flowerColor(FlowerColor.PURPLE)
            .leafShape(LeafShape.OVAL)
            .habitat(Habitat.FOREST)
            .toxicityLevel(ToxicityLevel.DEADLY)
            .build(),
        PlantSpecies.builder()
            .commonName("Orvosi székfű (Kamilla)")
            .latinName("Matricaria chamomilla")
            .flowerColor(FlowerColor.WHITE)
            .leafShape(LeafShape.LINEAR)
            .habitat(Habitat.MEADOW)
            .toxicityLevel(ToxicityLevel.EDIBLE)
            .build(),
        PlantSpecies.builder()
            .commonName("Pipacs")
            .latinName("Papaver rhoeas")
            .flowerColor(FlowerColor.RED)
            .leafShape(LeafShape.LOBED)
            .habitat(Habitat.MEADOW)
            .toxicityLevel(ToxicityLevel.MILDLY_TOXIC)
            .build(),
        PlantSpecies.builder()
            .commonName("Gyermekláncfű")
            .latinName("Taraxacum officinale")
            .flowerColor(FlowerColor.YELLOW)
            .leafShape(LeafShape.LOBED)
            .habitat(Habitat.URBAN)
            .toxicityLevel(ToxicityLevel.EDIBLE)
            .build(),
        PlantSpecies.builder()
            .commonName("Fehér tündérrózsa")
            .latinName("Nymphaea alba")
            .flowerColor(FlowerColor.WHITE)
            .leafShape(LeafShape.HEART)
            .habitat(Habitat.WETLAND)
            .toxicityLevel(ToxicityLevel.MILDLY_TOXIC)
            .build(),
        PlantSpecies.builder()
            .commonName("Erdei fenyő")
            .latinName("Pinus sylvestris")
            .flowerColor(FlowerColor.NONE)
            .leafShape(LeafShape.NEEDLE)
            .habitat(Habitat.FOREST)
            .toxicityLevel(ToxicityLevel.HARMLESS)
            .build()
    ));
  }

  private void seedFieldObservations(List<PlantSpecies> species) {
    if (fieldObservationRepository.count() > 0 || species.size() < 4) {
      return;
    }
    PlantSpecies belladonna = species.get(0);
    PlantSpecies chamomile = species.get(1);
    PlantSpecies dandelion = species.get(3);

    fieldObservationRepository.saveAll(List.of(
        FieldObservation.builder()
            .plantSpecies(belladonna)
            .locationName("Bükk - Szilvásvárad")
            .observedDate(LocalDate.of(2026, 7, 14))
            .specimenCount(3)
            .notes("Árnyékos bükkös szélén, terméséréssel együtt.")
            .build(),
        FieldObservation.builder()
            .plantSpecies(chamomile)
            .locationName("Hortobágy - Máta")
            .observedDate(LocalDate.of(2026, 5, 22))
            .specimenCount(45)
            .notes("Kiterjedt szikes legelő, bőséges virágzás.")
            .build(),
        FieldObservation.builder()
            .plantSpecies(chamomile)
            .locationName("Debrecen - Nagyerdőszéli rét")
            .observedDate(LocalDate.of(2026, 6, 3))
            .specimenCount(28)
            .notes("Napos tisztáson megfigyelve.")
            .build(),
        FieldObservation.builder()
            .plantSpecies(dandelion)
            .locationName("Debrecen - Egyetem tér")
            .observedDate(LocalDate.of(2026, 4, 10))
            .specimenCount(60)
            .notes("Parkos területen tömeges előfordulás.")
            .build()
    ));
  }
}
