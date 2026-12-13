package pl.edu.pjwstk.zws.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.pjwstk.zws.domain.Event;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByEventDateTimeAsc();
}
