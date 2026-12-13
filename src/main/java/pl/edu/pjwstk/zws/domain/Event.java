package pl.edu.pjwstk.zws.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Wydarzenie studenckie PJATK publikowane przez zweryfikowanego organizatora (F02, F06–F08).
 * Domyślnie capacity == null (brak limitu miejsc).
 * Pole @Version zabezpiecza przed wyścigiem przy jednoczesnym zapisie na ostatnie miejsce.
 */
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 160)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String category;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String description;

    @NotBlank
    @Column(nullable = false, length = 160)
    private String location;

    @NotNull
    @Column(name = "event_date_time", nullable = false)
    private LocalDateTime eventDateTime;

    /** Opcjonalny limit miejsc (null = bez limitu zgodnie z F08). */
    @Column
    private Integer capacity;

    @NotBlank
    @Column(name = "organizer_name", nullable = false, length = 120)
    private String organizerName;

    @Version
    private Long version;

    protected Event() {}

    public Event(String title, String category, String description, String location,
                 LocalDateTime eventDateTime, Integer capacity, String organizerName) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.location = location;
        this.eventDateTime = eventDateTime;
        this.capacity = capacity;
        this.organizerName = organizerName;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalDateTime getEventDateTime() { return eventDateTime; }
    public Integer getCapacity() { return capacity; }
    public String getOrganizerName() { return organizerName; }
    public Long getVersion() { return version; }
}
