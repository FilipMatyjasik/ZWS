# BYT_Gr52c_ZWS_R06_v1 — Notatka z zajęć 6 (Integracja i weryfikacja)

* **Projekt i akronim:** Zapisy na Wydarzenia Studenckie (`ZWS` / `ZWS01`)
* **Zespół / grupa:** Gr 52c — Filip Matyjasik (`s33527`, PM), Joanna Jaroszewska (`s34333`), Pola Kundo (`s34551`), Michał Kamiński (`s33091`)
* **Data:** `13.12.2026`
* **Sposób pracy:** Zwinny (iteracyjny, zsynchronizowany ze zjazdami)
* **Wybrany wariant (Zadanie 3):** Wariant A (implementacja szkieletu + kontraktu `I01`) w połączeniu z uzupełnieniem brakujących modeli architektonicznych z Karty 04a.

---

## 1. Cel na zajęcia 6 i zrealizowana część Filipa Matyjasika (PM / Architekt)
* **Cel:** Inicjalizacja szkieletu aplikacji **Spring Boot 3 (`Z01`)**, formalizacja kontraktu integracyjnego **`SsoAdapter` (`I01` / `S01`)**, przygotowanie modeli architektonicznych (`CD`, `CMPD`, `SMD`) oraz instrukcji `README.md` bez sekretów.
* **Powiązane wymagania SWS:** `F01`, `F02`, `F06`, `WO3`, `WO4`, `I01`, `NF04`.
* **Zrealizowane pliki (`v0.1.0-SNAPSHOT`):**
  * Szkielet Maven / Spring Boot: `d:\ZWS\zws01-app\pom.xml`, `ZwsApplication.java`, encje `UserAccount`, `Event`, `EventToken`, repozytoria, `SecurityConfig`, `EventController`, szablony Thymeleaf (`index.html`, `event-details.html`, `login.html`, `zws.css`).
  * Kontrakt interfejsu `I01`: `SsoAdapter.java`, `SsoAuthResult.java`, `StubSsoAdapter.java` (jawnie oznaczony stub w profilu `dev`).
  * Architektura i dokumentacja: `docs/architektura.md` (`CD`, `CMPD`, `SMD`, Karta połączenia `I01`), `README.md`.

---

## 2. Rejestr prób weryfikacyjnych (Zadanie 4 — uczciwy status wykonania)

> Uwaga: zgodnie z Kartą 06 próby nieuruchomione przeciwko rzeczywistemu odbiorcy HTTP/MySQL mają jawny status `NIEWYKONANA` lub `ZABLOKOWANA`.

| Próba | Co sprawdzamy | Oczekiwany wynik | Rzeczywisty wynik i status | Odpowiedzialny za domknięcie |
|---|---|---|---|---|
| **T06-01** (Poprawne dane — `I01`) | Wymiana kodu `PJATK-s33527` przez `SsoAdapter` (docelowo przez HTTP do symulatora `Z03`) | Zwrot `AUTHENTICATED` z indeksem `s33527` i utworzenie sesji bez hasła | **CZĘŚCIOWO (unit PoC na stubie)** — test HTTP do odbiorcy `Z03`: **NIEWYKONANA** (czeka na symulator HTTP `Z03`) | Pola Kundo (`Z03`) |
| **T06-02** (Błędne dane / awaria SSO) | Kod spoza PJATK (`EXT-99999`) oraz symulacja awarii (`SIMULATE_DOWN`) | Zwrot `INVALID_CREDENTIALS` / `PROVIDER_UNAVAILABLE`, brak sesji, czytelny komunikat | **ZALICZONA (unit test kontraktu)**; test HTTP z wyłączonym odbiorcą `Z03`: **NIEWYKONANA** | Pola Kundo (`Z03`) |
| **T06-03** (Cały scenariusz zapisu) | Zapis zalogowanego studenta z utworzeniem tokenu i trwałością w MySQL na VPS | Token zapisany w MySQL, licznik +1, brak duplikatu i brak wycieku PII | **ZABLOKOWANA** (czeka na MySQL/VPS `Z02` i logikę zapisu `F04`) | Michał Kamiński (`Z02`/`Z04`) |
| **T06-04** (Regresja `F02` + bezpieczeństwo) | Publiczna lista wydarzeń `/` działa bez logowania; `/organizer/**` zablokowane (403); brak pola `password` w `UserAccount` | HTTP 200 dla `/`, HTTP 403 dla `/organizer/events`, brak pola hasła w encji | **ZALICZONA ✓** (`mvn test` 13.12.2026: 4/4 PASS, `ZwsApplicationTests`) | Filip Matyjasik (`Z01`) |

---

## 3. Ograniczenia sprawdzenia i niedokończone zadania (do uzgodnienia na pokazie)
1. **Ograniczenie symulatora:** `StubSsoAdapter` działa wyłącznie w pamięci w profilu `dev` — do pełnego zaliczenia próby HTTP z Karty 06 konieczne jest uruchomienie zewnętrznego symulatora HTTP (`Z03`, Pola Kundo) i podpięcie go przez `HttpSsoAdapter`.
2. **Infrastruktura VPS/MySQL:** brak jeszcze uruchomionego VPS i schematu MySQL (`Z02`/`Z04`, Michał Kamiński) oraz diagramów `DEPD` i `ERD`.
3. **Dokumentacja SWS / R05:** uzupełnienie symboli wymagań w kartach interesariuszy SWS (Pola Kundo) oraz dodanie Planu Wdrożenia i RFC z Karty 04a (Joanna Jaroszewska).

---

## 4. Plan dalszych działań przed Zjazdem 7
| Następne zadanie i oczekiwany wynik | Osoba | Planowany termin |
|---|---|---|
| Wypchnięcie szkieletu `zws01-app` na GitHub (`main`) i odbiór startu na VPS (`Z04`) | Filip Matyjasik | do `20.12.2026` |
| Uruchomienie symulatora HTTP SSO (`Z03`), wpis kontraktu `I01` do SWS i wykonanie `T06-01/02` | Pola Kundo | do `22.12.2026` |
| Konfiguracja VPS + MySQL (`Z02`), diagramy `DEPD` + `ERD`, wdrożenie logiki zapisu `F04`/`F08` i deploy (`Z04`) | Michał Kamiński | do `27.12.2026` |
| Uzupełnienie Planu Wdrożenia + RFC (Karta 04a), przegląd `R06` i rekrutacja 8 testerów (`R03`) | Joanna Jaroszewska | do `28.12.2026` |
