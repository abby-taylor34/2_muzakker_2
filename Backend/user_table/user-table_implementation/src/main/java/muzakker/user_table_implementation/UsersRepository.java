package muzakker.user_table_implementation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface UsersRepository extends JpaRepository<Users, Long> {
    //custom methods for creation checks
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    //custom methods for update checks
    boolean existsByUsernameAndIdNot(String username, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);
}
