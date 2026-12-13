package pl.edu.pjwstk.zws.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.pjwstk.zws.domain.EventToken;

import java.util.List;
import java.util.Optional;

public interface EventTokenRepository extends JpaRepository<EventToken, Long> {

    /** Jedyna statystyka widoczna publicznie i dla organizatora (RODO / WO3). */
    long countByEventId(Long eventId);

    boolean existsByEventIdAndUserId(Long eventId, Long userId);

    Optional<EventToken> findByEventIdAndUserId(Long eventId, Long userId);

    /** Lista zapisów widoczna WYŁĄCZNIE dla zalogowanego właściciela konta (F05). */
    List<EventToken> findByUserId(Long userId);
}
