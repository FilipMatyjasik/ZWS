# Architektura systemu ZWS01 i Kontrakt Integracji `I01`

**Właściciel dokumentu (nadzór nad architekturą):** Filip Matyjasik (`s33527`)  
**Powiązanie:** BYT Karta 04a (Zadania 1–3, 6) oraz BYT Karta 06 (Zadanie 2 — Kontrakt interfejsu `I01`)  
**Wersja:** `v1.0` (`13.12.2026`)

---

## 1. Diagram klas (CD — Karta 04a, Zadanie 2)

> Klasa `UserAccount` celowo **nie zawiera pola na hasło** (wymóg bezpieczeństwa DZW/SWS). Relacja `Event` 1 — 0..* `EventToken` posiada ograniczenie unikalności `(event_id, user_id)` gwarantujące maks. 1 token na studenta.

```mermaid
classDiagram
    class Role {
        <<enumeration>>
        STUDENT
        ORGANIZER
        VICE_ADMIN_BSS
        ADMIN
    }

    class UserAccount {
        -Long id
        -String studentIndex
        -Role role
        -Instant createdAt
        -Instant lastLoginAt
        +getRole() Role
    }

    class Event {
        -Long id
        -String title
        -String category
        -String description
        -String location
        -LocalDateTime eventDateTime
        -Integer capacity
        -String organizerName
        -Long version
        +hasCapacityLimit() boolean
    }

    class EventToken {
        -Long id
        -String tokenCode
        -Long userId
        -Instant createdAt
    }

    class SsoAdapter {
        <<interface>>
        +exchangeAuthCode(String authCode) SsoAuthResult
        +isProviderAvailable() boolean
    }

    class SsoAuthResult {
        <<record>>
        +SsoAuthStatus status
        +String studentIndex
        +Role role
        +String sessionToken
        +String errorMessage
    }

    UserAccount --> Role : posiada
    Event "1" --> "0..*" EventToken : zawiera tokeny
    UserAccount "1" ..> "0..*" EventToken : pseudonimizowane powiazanie userId
    SsoAdapter ..> SsoAuthResult : zwraca
```

---

## 2. Diagram komponentów (CMPD — Karta 04a, Zadanie 3)

> Monolit modularny (Spring Boot) z wyraźną granicą integracji z zewnętrznym systemem logowania PJATK. W razie niedostępności `SSO PJATK` moduł `Web/Thymeleaf` nadal serwuje publiczną listę wydarzeń (`F02`) z `EventRepository`.

```mermaid
flowchart LR
    Browser["Przeglądarka (Mobile / Desktop)\nHTTPS"] --> Web["Moduł Web & Thymeleaf\n(EventController, szablony SSR)"]
    Web --> Sec["Moduł Bezpieczeństwa\n(Spring Security 6)"]
    Web --> Biz["Moduł Logiki Wydarzeń\n(EventService, TokenService)"]
    Biz --> Repo["Warstwa Dostępu do Danych\n(Spring Data JPA Repositories)"]
    Repo --> DB[("Baza MySQL (prod) /\nH2 (dev)")]
    Sec --> Adapter["SsoAdapter (Kontrakt I01)"]
    Adapter -. "HTTP / OIDC (timeout 2500 ms)\nGranica integracji" .-> PJATK["System Logowania PJATK\n(lub Symulator HTTP Z03)"]
```

---

## 3. Diagram maszyny stanowej (SMD — Karta 04a, Zadanie 6)

> Modelowany obiekt: **Zapis studenta na dane wydarzenie (Token + mechanizm anti-spam z DZW)**.  
> Uzasadnienie wyboru SMD: mechanizm blokad po 2 kolejnych cyklach „zapisz–wycofaj” (5 min → 10 min) oraz zakaz duplikatu zapisu wymagają ścisłej kontroli dozwolonych przejść stanu.

```mermaid
stateDiagram-v2
    [*] --> NIEZAPISANY
    NIEZAPISANY --> ZAPISANY : klik_zapisz [wolne_miejsca AND brak_blokady]
    NIEZAPISANY --> NIEZAPISANY : klik_zapisz [brak_miejsc] / odmowa_BrakMiejsc
    ZAPISANY --> NIEZAPISANY : klik_wycofaj [cykle_na_wydarzeniu < 2] / zwolnij_token
    ZAPISANY --> BLOKADA_5_MIN : klik_wycofaj [cykle_na_wydarzeniu == 2] / zwolnij_token_i_zablokuj_5m
    BLOKADA_5_MIN --> NIEZAPISANY : uplyw_5_min
    BLOKADA_5_MIN --> BLOKADA_10_MIN : ponowna_proba_w_cyklu [kolejne_naduzycie] / zglos_do_uczelni
    BLOKADA_10_MIN --> NIEZAPISANY : uplyw_10_min
```

---

## 4. Karta wybranego połączenia — Kontrakt interfejsu `I01` (Karta 06, Zadanie 2)

* **Cel i identyfikator wymagania:** Weryfikacja tożsamości studenta PJATK bez przechowywania haseł w ZWS01 (`I01`, `F01`, `WO4`).
* **Nadawca oraz odbiorca:** Nadawca: `ZWS01 (SsoAdapter)` → Odbiorca: `System Logowania PJATK` (w testach: lokalny symulator HTTP `Z03` realizowany przez Polę Kundo).
* **Sposób wywołania i konfiguracja:** Wywołanie `POST {ZWS_SSO_BASE_URL}/api/sso/verify` (JSON, timeout `ZWS_SSO_TIMEOUT_MS=2500 ms`).

### Pola żądania (ZWS01 → SSO)
| Pole danych | Typ i obowiązkowość | Znaczenie / przykład |
|---|---|---|
| `auth_code` | `string` (wymagane) | Jednorazowy kod zwrotny z przekierowania SSO, np. `"PJATK-s33527"` |
| `client_id` | `string` (wymagane) | Identyfikator aplikacji ufającej, np. `"zws01-pjatk"` |

### Pola odpowiedzi (SSO → ZWS01)
| Pole danych | Typ i obowiązkowość | Znaczenie / przykład |
|---|---|---|
| `status` | `enum` (wymagane) | `"AUTHENTICATED"` \| `"INVALID_CREDENTIALS"` \| `"PROVIDER_UNAVAILABLE"` |
| `student_index` | `string` (gdy `AUTHENTICATED`) | Numer indeksu studenta PJATK, np. `"s33527"` |
| `role` | `enum` (gdy `AUTHENTICATED`) | Domyślnie `"STUDENT"` (role wyższe nadawane lokalnie przez Admina `F09`) |
| `session_token` | `string` (gdy `AUTHENTICATED`) | Token sesji SSO (niezawierający hasła) |
| `error_message` | `string` (gdy błąd) | Czytelny komunikat dla użytkownika końcowego |

### Odpowiedź sukcesu i obsługa błędów
* **Sukces (`HTTP 200`, `status=AUTHENTICATED`):** ZWS01 tworzy/aktualizuje `UserAccount` (bez hasła), otwiera sesję Spring Security i przekierowuje na listę wydarzeń (`/`).
* **Błędne dane (`HTTP 401/400`, `status=INVALID_CREDENTIALS`):** Sesja nie jest tworzona; użytkownik widzi komunikat o braku dostępu dla kont spoza PJATK.
* **Brak odpowiedzi / timeout > 2500 ms / `HTTP 5xx` (`status=PROVIDER_UNAVAILABLE`):** Adapter zwraca `PROVIDER_UNAVAILABLE`; ekran logowania pokazuje komunikat awarii z wyjściem „Przeglądaj wydarzenia bez logowania”, a publiczna lista (`F02`) działa bez zakłóceń.
