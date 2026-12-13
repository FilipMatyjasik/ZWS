package pl.edu.pjwstk.zws.sso;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pl.edu.pjwstk.zws.domain.Role;

import java.util.UUID;

/**
 * Minimalny adapter PoC (S01 — Filip Matyjasik) potwierdzający poprawność kontraktu I01
 * w szkielecie Z01 przed podpięciem właściwego symulatora HTTP SSO (Z03 — Pola Kundo).
 *
 * UWAGA Z KARTY 06: ten stub działa wyłącznie w pamięci w profilu 'dev' i NIE potwierdza
 * rzeczywistego połączenia sieciowego HTTP — docelową integrację HTTP realizuje Z03 (Pola Kundo).
 */
@Component
@Profile("dev")
public class StubSsoAdapter implements SsoAdapter {

    @Override
    public SsoAuthResult exchangeAuthCode(String authCode) {
        if (authCode == null || authCode.isBlank()) {
            return SsoAuthResult.invalidCredentials("Brak kodu autoryzacji SSO PJATK.");
        }
        if ("SIMULATE_DOWN".equalsIgnoreCase(authCode)) {
            return SsoAuthResult.providerUnavailable(
                    "System logowania PJATK jest chwilowo niedostępny. Nadal możesz przeglądać listę wydarzeń.");
        }
        if (authCode.startsWith("PJATK-")) {
            String index = authCode.substring("PJATK-".length()).trim();
            if (index.matches("s\\d{4,6}")) {
                return SsoAuthResult.authenticated(index, Role.STUDENT, "sso-" + UUID.randomUUID());
            }
        }
        return SsoAuthResult.invalidCredentials("Niepoprawny kod autoryzacyjny lub konto spoza PJATK.");
    }

    @Override
    public boolean isProviderAvailable() {
        return true;
    }
}
