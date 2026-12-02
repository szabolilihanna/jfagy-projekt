# FloraFinder – Növényhatározó

Egy full-stack webalkalmazás, amely botanikai fajok nyilvántartására, terepi észlelések rögzítésére, valamint tulajdonságok (virágszín, levélforma, élőhely) alapú, súlyozott növényazonosításra szolgál.

---

## Főbb funkciók

- **Interaktív Növényhatározó:** A megadott tulajdonságok alapján százalékos egyezési pontszámot számol minden nyilvántartott fajra, csökkenő sorrendbe rendezi a találatokat, jelzi a faj ritkasági státuszát (`RARE` / `COMMON`), valamint kiemelt figyelmeztetést ad mérgező (`MILDLY_TOXIC`, `DEADLY`) növények esetén.
- **Növényfajok kezelése (CRUD):** Fajok listázása, új faj felvétele, meglévő adatok szerkesztése és törlése.
- **Terepi észlelések kezelése (CRUD):** Terepi megfigyelések rögzítése (helyszín, dátum, egyedszám, megjegyzés) egy adott növényfajhoz kapcsolva (`1:N` kapcsolat, kaszkádolt törlés nélkül).
- **Autentikáció:** Adatbázis-alapú **HTTP Basic** hitelesítés (BCrypt jelszótárolással) minden üzleti végponton.
- **API Dokumentáció:** Beépített OpenAPI / Swagger UI (`/swagger-ui/index.html`).

---

## Technológiák

- **Backend:** Java 21, Spring Boot 4.1.2 (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
- **Frontend:** React (Vite)
- **Adatbázis:** PostgreSQL 17 (Docker Compose környezetben), H2 (fejlesztéshez és tesztekhez)
- **Kódminőség & Tesztelés:** JUnit 5, Mockito, JaCoCo, Checkstyle (`google_checks.xml`)
- **DevOps & Konténerizáció:** Docker (multi-stage build), Docker Compose, GitHub Actions CI/CD, GitHub Packages

---


### Indítás Dockerrel

```bash
docker compose up --build
