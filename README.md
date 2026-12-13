# ZWS01 — Zapisy na Wydarzenia Studenckie (PJATK Gdańsk)

Szkielet aplikacji webowej **ZWS01** (zadanie `Z01` + PoC `S01`, właściciel: **Filip Matyjasik, s33527**) przygotowany w ramach przedmiotu **BYT** (PJATK Gdańsk, Gr 52c).

## 1. Składniki systemu
* **Java 17+ / Spring Boot 3.4** — monolit modularny w architekturze trójwarstwowej (prezentacja, logika/bezpieczeństwo, dostęp do danych).
* **Thymeleaf (SSR)** — szablony HTML z domyślnym escapowaniem `th:text` (ochrona przed XSS — NF04). Tokeny CSS są zsynchronizowane 1:1 ze stroną `3 System` projektu Figma.
* **Spring Security 6** — egzekwowanie ról (`STUDENT`, `ORGANIZER`, `VICE_ADMIN_BSS`, `ADMIN`) oraz punkt integracji z kontraktem `SsoAdapter` (`I01`).
* **Baza danych:**
  * profil `dev` (domyślny): lokalna baza **H2** w trybie zgodności z MySQL (`MODE=MySQL`) + dane startowe `DataInitializer` (spójne z prototypem Figma `4 Hi-Fi`),
  * profil `prod` (docelowy VPS — **Michał Kamiński Z02/Z04**): relacyjna baza **MySQL**.

## 2. Wymagane zmienne środowiskowe (profil `prod`, bez sekretów w kodzie)
| Zmienna | Wymagana | Opis |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Tak (`prod`) | Aktywny profil Springa (`dev` lub `prod`) |
| `ZWS_DB_URL` | Tak (`prod`) | Adres JDBC bazy MySQL (np. `jdbc:mysql://localhost:3306/zws01`) |
| `ZWS_DB_USER` | Tak (`prod`) | Użytkownik bazy MySQL |
| `ZWS_DB_PASS` | Tak (`prod`) | Hasło do bazy MySQL (nigdy nie zapisywać w Git!) |
| `ZWS_SSO_MODE` | Opcjonalna | `stub` (dev), `simulator` (Z03 HTTP), `pjatk` (docelowe SSO) |
| `ZWS_SSO_BASE_URL` | Tak (`simulator`/`pjatk`) | Adres HTTP symulatora SSO lub dostawcy PJATK |
| `ZWS_SSO_TIMEOUT_MS` | Opcjonalna | Limit czasu odpowiedzi SSO w ms (domyślnie `2500`) |

## 3. Uruchomienie lokalne i testy
```bash
# 1. Kompilacja i uruchomienie testów (F02, F06, brak hasła w encji, kontrakt I01)
mvn test

# 2. Uruchomienie aplikacji lokalnie (profil dev, port 8080)
mvn spring-boot:run
```
Po uruchomieniu:
* Lista wydarzeń (bez logowania, F02): `http://localhost:8080/`
* Status adaptera SSO (`S01`): `http://localhost:8080/sso-status`
* Konsola bazy H2 (tylko `dev`): `http://localhost:8080/h2-console`

## 4. Jawne ograniczenia obecnej wersji (`v0.1.0-SNAPSHOT`)
* W profilu `dev` działa **`StubSsoAdapter`** (w pamięci), który potwierdza kontrakt `SsoAdapter` (`I01`), ale **nie zastępuje rzeczywistego wywołania HTTP** do zewnętrznego symulatora — to realizuje zadanie **`Z03` (Pola Kundo)**.
* Szkielet nie zawiera jeszcze pełnych formularzy zapisu/wycofania, filtrowania i panelu organizatora (realizacja logiki biznesowej: **Michał Kamiński**, po podpięciu MySQL `Z02`).
* Dokumentacja architektury (`CD`, `CMPD`, `SMD`, kontrakt `I01`) znajduje się w [docs/architektura.md](docs/architektura.md), a szkic sprawozdania `R06` w [docs/BYT_Gr52c_ZWS_R06_v1.md](docs/BYT_Gr52c_ZWS_R06_v1.md).
