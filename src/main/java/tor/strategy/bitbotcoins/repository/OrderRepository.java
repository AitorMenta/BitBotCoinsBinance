package tor.strategy.bitbotcoins.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import tor.strategy.bitbotcoins.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	@Transactional
	void deleteByUuid(String uuid);

	Order findByUuid(String uuid);

	Order findByFather(String uuid);

	List<Order> findByMarketNameAndTimeRange(String marketName, int timeRange);
}
