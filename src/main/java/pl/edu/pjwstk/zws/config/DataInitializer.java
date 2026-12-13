package pl.edu.pjwstk.zws.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import pl.edu.pjwstk.zws.domain.Event;
import pl.edu.pjwstk.zws.domain.EventToken;
import pl.edu.pjwstk.zws.domain.Role;
import pl.edu.pjwstk.zws.domain.UserAccount;
import pl.edu.pjwstk.zws.repository.EventRepository;
import pl.edu.pjwstk.zws.repository.EventTokenRepository;
import pl.edu.pjwstk.zws.repository.UserAccountRepository;

import java.time.LocalDateTime;

/**
 * Dane testowe dla profilu 'dev' (spójne z prototypem Figma 4 Hi-Fi oraz Byt-ick).
 */
@Configuration
@Profile("dev")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDevData(EventRepository events,
                                  UserAccountRepository users,
                                  EventTokenRepository tokens) {
        return args -> {
            if (events.count() > 0) return;

            UserAccount student = users.save(new UserAccount("s33527", Role.STUDENT));
            users.save(new UserAccount("s34333", Role.ORGANIZER));
            users.save(new UserAccount("s34551", Role.VICE_ADMIN_BSS));
            users.save(new UserAccount("s33091", Role.ADMIN));

            Event e1 = events.save(new Event(
                    "Wieczór gier planszowych",
                    "INTEGRACJA",
                    "Otwarty wieczór planszówek PJATK! Gry strategiczne, imprezowe i kooperacyjne. Wstęp bezpłatny.",
                    "Kawiarnia uczelni • PJATK",
                    LocalDateTime.of(2026, 11, 18, 18, 0),
                    20,
                    "Samorząd Studencki"
            ));
            events.save(new Event(
                    "Klub książki PJATK",
                    "KULTURA",
                    "Spotkanie dyskusyjne o literaturze sci-fi i AI przy kawie.",
                    "Biblioteka, sala 3 • PJATK",
                    LocalDateTime.of(2026, 11, 14, 17, 0),
                    15,
                    "Koło Kultury"
            ));
            events.save(new Event(
                    "Warsztat Spring Security",
                    "WARSZTATY",
                    "Praktyczna konfiguracja SSO, ról oraz ochrony przed XSS w aplikacjach Spring Boot.",
                    "Sala 204 • PJATK",
                    LocalDateTime.of(2026, 11, 22, 16, 0),
                    20,
                    "Koło Java / Spring"
            ));

            tokens.save(new EventToken(e1, student.getId()));
        };
    }
}
