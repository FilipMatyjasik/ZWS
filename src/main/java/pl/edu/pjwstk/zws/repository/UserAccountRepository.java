package pl.edu.pjwstk.zws.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.pjwstk.zws.domain.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByStudentIndex(String studentIndex);
}
