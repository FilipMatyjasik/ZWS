package pl.edu.pjwstk.zws.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Konfiguracja Spring Security 6 zgodna z tabelą uprawnień DZW/SWS (ZWS01).
 *  - Lista i podgląd wydarzeń (F02) dostępne bez logowania (także przy awarii SSO).
 *  - Filtrowanie (F03), zapis/wycofanie (F04), moje zapisy/konto (F05) wymagają logowania.
 *  - Dodawanie/edycja (F06-F08) tylko dla ORGANIZER i VICE_ADMIN_BSS.
 *  - Weryfikacja organizatorów (F09) tylko dla ADMIN.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/events", "/events/{id}", "/login", "/sso/callback", "/sso-status", "/css/**", "/images/**").permitAll()
                .requestMatchers("/organizer/**").hasAnyRole("ORGANIZER", "VICE_ADMIN_BSS")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/events/filter", "/my-events", "/account", "/events/{id}/register", "/events/{id}/withdraw").authenticated()
                .anyRequest().authenticated()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
            );
        return http.build();
    }
}
