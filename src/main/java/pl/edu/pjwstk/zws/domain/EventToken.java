package pl.edu.pjwstk.zws.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Pseudonimizowany token zapisu na wydarzenie (F04, WO3 RODO).
 * Unikalny klucz (event_id, user_id) gwarantuje na poziomie bazy maksymalnie 1 token na studenta.
 * Żaden widok organizatora ani administratora nie ujawnia user_id — jedynie count().
 */
@Entity
@Table(
    name = "event_tokens",
    uniqueConstraints = @UniqueConstraint(name = "uk_event_user_token", columnNames = {"event_id", "user_id"})
)
public class EventToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_code", nullable = false, unique = true, length = 24)
    private String tokenCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected EventToken() {}

    public EventToken(Event event, Long userId) {
        this.event = event;
        this.userId = userId;
        this.tokenCode = "T-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public Long getId() { return id; }
    public String getTokenCode() { return tokenCode; }
    public Event getEvent() { return event; }
    public Long getUserId() { return userId; }
    public Instant getCreatedAt() { return createdAt; }
}
