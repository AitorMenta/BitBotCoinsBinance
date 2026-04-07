package tor.strategy.bitbotcoins.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tor.strategy.bitbotcoins.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

}
