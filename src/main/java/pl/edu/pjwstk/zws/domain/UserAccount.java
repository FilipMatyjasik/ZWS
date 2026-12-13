package pl.edu.pjwstk.zws.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Konto użytkownika PJATK w ZWS01.
 * UWAGA BEZPIECZEŃSTWA (DZW / SWS): brak pola na hasło — uwierzytelnianie odbywa się
 * wyłącznie po stronie dostawcy tożsamości PJATK (SSO).
 * Dane konta podlegają procedurze czyszczenia co 4 lata (RODO).
 */
@Entity
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_index", nullable = false, unique = true, length = 32)
    private String studentIndex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Role role = Role.STUDENT;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    protected UserAccount() {}

    public UserAccount(String studentIndex, Role role) {
        this.studentIndex = studentIndex;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getStudentIndex() { return studentIndex; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}
