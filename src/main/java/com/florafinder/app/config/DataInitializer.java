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
 * Populates initial user credentials, realistic Hungarian plant species, and field observations on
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
        createPlant("Nadragulya", "Atropa belladonna",
            FlowerColor.PURPLE, LeafShape.OVAL, Habitat.FOREST, ToxicityLevel.DEADLY),
        createPlant("Gyöngyvirág", "Convallaria majalis",
            FlowerColor.WHITE, LeafShape.OVAL, Habitat.FOREST, ToxicityLevel.DEADLY),
        createPlant("Tiszafa", "Taxus baccata",
            FlowerColor.NONE, LeafShape.NEEDLE, Habitat.URBAN, ToxicityLevel.DEADLY),
        createPlant("Kék sisakvirág", "Aconitum napellus",
            FlowerColor.BLUE, LeafShape.LOBED, Habitat.WETLAND, ToxicityLevel.DEADLY),
        createPlant("Tavaszi hérics", "Adonis vernalis",
            FlowerColor.YELLOW, LeafShape.NEEDLE, Habitat.MEADOW, ToxicityLevel.DEADLY),
        createPlant("Medvehagyma", "Allium ursinum",
            FlowerColor.WHITE, LeafShape.OVAL, Habitat.FOREST, ToxicityLevel.EDIBLE),
        createPlant("Orvosi székfű (Kamilla)", "Matricaria chamomilla",
            FlowerColor.WHITE, LeafShape.LINEAR, Habitat.MEADOW, ToxicityLevel.EDIBLE),
        createPlant("Levendula", "Lavandula angustifolia",
            FlowerColor.PURPLE, LeafShape.LINEAR, Habitat.URBAN, ToxicityLevel.EDIBLE),
        createPlant("Búzavirág", "Centaurea cyanus",
            FlowerColor.BLUE, LeafShape.LINEAR, Habitat.MEADOW, ToxicityLevel.EDIBLE),
        createPlant("Mezei kakukkfű", "Thymus serpyllum",
            FlowerColor.PURPLE, LeafShape.OVAL, Habitat.MEADOW, ToxicityLevel.EDIBLE),
        createPlant("Gyermekláncfű", "Taraxacum officinale",
            FlowerColor.YELLOW, LeafShape.LOBED, Habitat.URBAN, ToxicityLevel.EDIBLE),
        createPlant("Vadrózsa", "Rosa canina",
            FlowerColor.RED, LeafShape.LOBED, Habitat.FOREST, ToxicityLevel.EDIBLE),
        createPlant("Vízi menta", "Mentha aquatica",
            FlowerColor.PURPLE, LeafShape.OVAL, Habitat.WETLAND, ToxicityLevel.EDIBLE),
        createPlant("Pipacs", "Papaver rhoeas",
            FlowerColor.RED, LeafShape.LOBED, Habitat.MEADOW, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Fehér tündérrózsa", "Nymphaea alba",
            FlowerColor.WHITE, LeafShape.HEART, Habitat.WETLAND, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Mocsári gólyahír", "Caltha palustris",
            FlowerColor.YELLOW, LeafShape.HEART, Habitat.WETLAND, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Vérehulló fecskefű", "Chelidonium majus",
            FlowerColor.YELLOW, LeafShape.LOBED, Habitat.URBAN, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Erdei csillagvirág", "Scilla bifolia",
            FlowerColor.BLUE, LeafShape.LINEAR, Habitat.FOREST, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Közönséges borostyán", "Hedera helix",
            FlowerColor.NONE, LeafShape.LOBED, Habitat.URBAN, ToxicityLevel.MILDLY_TOXIC),
        createPlant("Erdei fenyő", "Pinus sylvestris",
            FlowerColor.NONE, LeafShape.NEEDLE, Habitat.FOREST, ToxicityLevel.HARMLESS),
        createPlant("Mocsári nefelejcs", "Myosotis scorpioides",
            FlowerColor.BLUE, LeafShape.OVAL, Habitat.WETLAND, ToxicityLevel.HARMLESS),
        createPlant("Piros mécsvirág", "Silene dioica",
            FlowerColor.RED, LeafShape.HEART, Habitat.FOREST, ToxicityLevel.HARMLESS),
        createPlant("Vörös here", "Trifolium pratense",
            FlowerColor.RED, LeafShape.OVAL, Habitat.MEADOW, ToxicityLevel.HARMLESS),
        createPlant("Közönséges nád", "Phragmites australis",
            FlowerColor.NONE, LeafShape.LINEAR, Habitat.WETLAND, ToxicityLevel.HARMLESS)
    ));
  }

  private void seedFieldObservations(List<PlantSpecies> species) {
    if (fieldObservationRepository.count() > 0 || species.size() < 24) {
      return;
    }

    fieldObservationRepository.saveAll(List.of(
        createObservation(species.get(0), "Bükk-fennsík", LocalDate.of(2026, 7, 14), 3,
            "Árnyékos bükkös szélén, érett fekete bogyókkal."),
        createObservation(species.get(0), "Pilisi-hegység - Dobogókő", LocalDate.of(2026, 8, 2), 4,
            "Erdőirtás szélén megfigyelt kifejlett példányok."),
        createObservation(species.get(1), "Nagyerdő - Debrecen", LocalDate.of(2026, 5, 4), 14,
            "Tölgyes aljnövényzetében összefüggő virágzó folt."),
        createObservation(species.get(1), "Mecsek - Zengő", LocalDate.of(2026, 5, 11), 18,
            "Üde lombhullató erdőben, intenzív illattal."),
        createObservation(species.get(2), "Városliget - Budapest", LocalDate.of(2026, 3, 19), 2,
            "Idős parkfa jellegű példányok sétaút mentén."),
        createObservation(species.get(2), "Bakony - Szentgál", LocalDate.of(2026, 4, 8), 3,
            "Védett tiszafás állomány peremén észlelve."),
        createObservation(species.get(3), "Bükk-fennsík - patakvölgy", LocalDate.of(2026, 7, 26), 1,
            "Ritka, egyetlen virágzó tő nedves patakparton."),
        createObservation(species.get(4), "Hortobágy - löszhát", LocalDate.of(2026, 4, 15), 6,
            "Védett száraz gyepen, kora tavaszi virágzásban."),
        createObservation(species.get(5), "Mecsek - Orfű", LocalDate.of(2026, 4, 3), 65,
            "Sűrű medvehagyma-szőnyeg a gyertyános-tölgyesben."),
        createObservation(species.get(5), "Pilisi-hegység - Rám-szakadék",
            LocalDate.of(2026, 4, 12), 85,
            "Tömeges előfordulás hűvös, nedves völgyoldalon."),
        createObservation(species.get(6), "Hortobágy - Máta", LocalDate.of(2026, 5, 22), 45,
            "Kiterjedt szikes legelő, bőséges virágzás."),
        createObservation(species.get(6), "Nagyerdő - tisztás", LocalDate.of(2026, 6, 3), 32,
            "Napos erdőszéli réten gyűjtött megfigyelés."),
        createObservation(species.get(7), "Tihanyi-félsziget", LocalDate.of(2026, 6, 20), 55,
            "Napos, meleg lejtőn virágzó illatos bokrok."),
        createObservation(species.get(7), "Városliget - fűszerkert", LocalDate.of(2026, 6, 28), 40,
            "Gondozott városi ágyásban, sok beporzóval."),
        createObservation(species.get(8), "Hortobágy - szántószegély", LocalDate.of(2026, 6, 9), 18,
            "Gabonatábla szélén élénkkék virágokkal."),
        createObservation(species.get(8), "Kiskunsági Nemzeti Park", LocalDate.of(2026, 6, 17), 24,
            "Homokpusztai mezsgyén szórt állomány."),
        createObservation(species.get(9), "Bükk-fennsík - sziklagyep",
            LocalDate.of(2026, 6, 25), 22,
            "Mészkősziklák közötti napos gyepen."),
        createObservation(species.get(9), "Balaton-felvidék", LocalDate.of(2026, 7, 5), 16,
            "Száraz domboldalon párnaszerű telepekben."),
        createObservation(species.get(10), "Városliget - nagyrét", LocalDate.of(2026, 4, 10), 60,
            "Parkos területen tömeges sárga virágzás."),
        createObservation(species.get(10), "Nagyerdő - Egyetem tér", LocalDate.of(2026, 4, 21), 48,
            "Füves parkrészleten elszórt terméses tövek."),
        createObservation(species.get(11), "Pilisi-hegység - erdőszél",
            LocalDate.of(2026, 5, 29), 8,
            "Tüskés cserjék napos erdőszegélyben."),
        createObservation(species.get(12), "Kis-Balaton - Kányavári-sziget",
            LocalDate.of(2026, 7, 19), 15,
            "Nádas szegélyében illatos virágzó állomány."),
        createObservation(species.get(13), "Hortobágy - puszta széle",
            LocalDate.of(2026, 5, 30), 34,
            "Útszéli sávban élénkpiros virágtenger."),
        createObservation(species.get(13), "Mecsek - déli lejtő", LocalDate.of(2026, 6, 6), 27,
            "Szőlőhegyek közötti parlagterületen."),
        createObservation(species.get(14), "Kis-Balaton - Fenékpuszta",
            LocalDate.of(2026, 7, 8), 4,
            "Csendes holtág vízfelszínén úszó levelek."),
        createObservation(species.get(14), "Tisza-tó - Poroszló", LocalDate.of(2026, 7, 22), 5,
            "Védett öbölben nyíló fehér virágok."),
        createObservation(species.get(15), "Őrség - patakpart", LocalDate.of(2026, 4, 18), 11,
            "Vizenyős réten kora tavaszi virágzás."),
        createObservation(species.get(16), "Városliget - falmenti sáv",
            LocalDate.of(2026, 5, 14), 12,
            "Félárnyékos kerítés mentén, narancs tejnedvvel."),
        createObservation(species.get(17), "Mecsek - Misina", LocalDate.of(2026, 3, 24), 26,
            "Kora tavaszi lombhullató erdő aljnövényzetében."),
        createObservation(species.get(18), "Nagyerdő - parkerdő", LocalDate.of(2026, 9, 10), 19,
            "Idős tölgyek törzsére felkúszó örökzöld hajtások."),
        createObservation(species.get(19), "Zempléni-hegység", LocalDate.of(2026, 8, 15), 38,
            "Vöröses kérgű fenyőállomány hegygerincen."),
        createObservation(species.get(20), "Kis-Balaton - csatornapart",
            LocalDate.of(2026, 5, 27), 7,
            "Nedves partszakaszon apró kék virágok."),
        createObservation(species.get(21), "Aggteleki-karszt", LocalDate.of(2026, 6, 14), 3,
            "Üde völgyalji cserjésben néhány virágzó tő."),
        createObservation(species.get(22), "Bükk-fennsík - kaszáló", LocalDate.of(2026, 6, 18), 52,
            "Hegyvidéki kaszálón gazdag méhlegelő."),
        createObservation(species.get(23), "Fertő-Hanság - nádas", LocalDate.of(2026, 8, 4), 78,
            "Sűrű part menti nádas állomány.")
    ));
  }

  private PlantSpecies createPlant(
      String commonName,
      String latinName,
      FlowerColor flowerColor,
      LeafShape leafShape,
      Habitat habitat,
      ToxicityLevel toxicityLevel) {
    return PlantSpecies.builder()
        .commonName(commonName)
        .latinName(latinName)
        .flowerColor(flowerColor)
        .leafShape(leafShape)
        .habitat(habitat)
        .toxicityLevel(toxicityLevel)
        .build();
  }

  private FieldObservation createObservation(
      PlantSpecies plantSpecies,
      String locationName,
      LocalDate observedDate,
      int specimenCount,
      String notes) {
    return FieldObservation.builder()
        .plantSpecies(plantSpecies)
        .locationName(locationName)
        .observedDate(observedDate)
        .specimenCount(specimenCount)
        .notes(notes)
        .build();
  }
}
