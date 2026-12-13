package pl.edu.pjwstk.zws.sso;

/**
 * Formalny kontrakt interfejsu I01: ZWS01 <-> System Logowania PJATK (SSO).
 * Zgodnie z WPP (S01) i Kartą 06 (Zadanie 2):
 *  - Nadawca: Aplikacja ZWS01 (Moduł bezpieczeństwa / Spring Security)
 *  - Odbiorca: Dostawca tożsamości PJATK lub jawnie oznaczony symulator HTTP (Z03 — Pola Kundo)
 *  - Zachowanie przy awarii: zwraca SsoAuthStatus.PROVIDER_UNAVAILABLE; przeglądanie listy wydarzeń (F02) pozostaje dostępne.
 */
public interface SsoAdapter {

    /**
     * Wymienia jednorazowy kod autoryzacyjny (callback SSO) na zweryfikowaną tożsamość studenta PJATK.
     *
     * @param authCode kod przekazany po powrocie z bramy PJATK (lub symulatora Z03)
     * @return wynik weryfikacji zgodny z kontraktem I01
     */
    SsoAuthResult exchangeAuthCode(String authCode);

    /**
     * Sprawdza dostępność zewnętrznego dostawcy SSO PJATK (do diagnostyki i trybu awaryjnego F01/NF).
     */
    boolean isProviderAvailable();
}
