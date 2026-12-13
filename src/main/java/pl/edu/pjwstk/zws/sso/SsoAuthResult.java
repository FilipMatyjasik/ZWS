package pl.edu.pjwstk.zws.sso;

import pl.edu.pjwstk.zws.domain.Role;

/**
 * Kontrakt odpowiedzi adaptera SSO (I01, Karta 06 Zadanie 2).
 * Hasło użytkownika nigdy nie jest zwracane ani przechowywane w ZWS01.
 */
public record SsoAuthResult(
        SsoAuthStatus status,
        String studentIndex,
        Role role,
        String sessionToken,
        String errorMessage
) {
    public static SsoAuthResult authenticated(String studentIndex, Role role, String sessionToken) {
        return new SsoAuthResult(SsoAuthStatus.AUTHENTICATED, studentIndex, role, sessionToken, null);
    }

    public static SsoAuthResult invalidCredentials(String message) {
        return new SsoAuthResult(SsoAuthStatus.INVALID_CREDENTIALS, null, null, null, message);
    }

    public static SsoAuthResult providerUnavailable(String message) {
        return new SsoAuthResult(SsoAuthStatus.PROVIDER_UNAVAILABLE, null, null, null, message);
    }
}
