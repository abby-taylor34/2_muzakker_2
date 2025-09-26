package __muzakker_2.user_table_implementation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface UsersRespository extends JpaRepository<Users, Long> {

}
