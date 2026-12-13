package pl.edu.pjwstk.zws.web;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import pl.edu.pjwstk.zws.domain.Event;
import pl.edu.pjwstk.zws.repository.EventRepository;
import pl.edu.pjwstk.zws.repository.EventTokenRepository;
import pl.edu.pjwstk.zws.sso.SsoAdapter;

import java.util.List;
import java.util.Map;

/**
 * Kontroler szkieletu ZWS01 (Z01 — Filip Matyjasik).
 * Udostępnia publiczny podgląd wydarzeń (F02) z zanonimizowanym licznikiem tokenów (WO3)
 * oraz punkt weryfikacji dostępności adaptera SSO (S01).
 *
 * UWAGA: pełny przepływ biznesowy zapisów/wycofań, filtrów i limitów realizuje Michał Kamiński (WPP).
 */
@Controller
public class EventController {

    private final EventRepository eventRepository;
    private final EventTokenRepository tokenRepository;
    private final SsoAdapter ssoAdapter;

    public EventController(EventRepository eventRepository,
                           EventTokenRepository tokenRepository,
                           SsoAdapter ssoAdapter) {
        this.eventRepository = eventRepository;
        this.tokenRepository = tokenRepository;
        this.ssoAdapter = ssoAdapter;
    }

    public record EventSummaryView(Event event, long occupiedTokens) {}

    @GetMapping({"/", "/events"})
    public String listEvents(Model model) {
        List<EventSummaryView> views = eventRepository.findAllByOrderByEventDateTimeAsc()
                .stream()
                .map(ev -> new EventSummaryView(ev, tokenRepository.countByEventId(ev.getId())))
                .toList();
        model.addAttribute("events", views);
        model.addAttribute("ssoAvailable", ssoAdapter.isProviderAvailable());
        return "index";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id, Model model) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydarzenia o ID: " + id));
        model.addAttribute("event", event);
        model.addAttribute("occupiedTokens", tokenRepository.countByEventId(event.getId()));
        return "event-details";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("ssoAvailable", ssoAdapter.isProviderAvailable());
        return "login";
    }

    @GetMapping("/sso-status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> ssoStatus() {
        return ResponseEntity.ok(Map.of(
                "service", "ZWS01",
                "ssoProviderAvailable", ssoAdapter.isProviderAvailable()
        ));
    }
}
