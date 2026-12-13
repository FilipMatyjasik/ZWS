package pl.edu.pjwstk.zws.sso;

/**
 * Status weryfikacji po stronie dostawcy tożsamości PJATK (kontrakt I01).
 */
public enum SsoAuthStatus {
    AUTHENTICATED,
    INVALID_CREDENTIALS,
    PROVIDER_UNAVAILABLE
}
