package tor.strategy.bitbotcoins.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import tor.strategy.bitbotcoins.entity.OrderHistoric;
import tor.strategy.bitbotcoins.helper.AppConstants;

@Repository
public interface OrderHistoricRepository extends JpaRepository<OrderHistoric, Long> {

	@Query(value = AppConstants.findByLasOrderSoldSQL, nativeQuery = true)
	OrderHistoric findByLasOrderSold(@Param("configurationId") Long configurationId, @Param("timeRange") int timeRange);

	@Transactional
	void deleteByUuid(String uuid);

	OrderHistoric findByUuid(String uuid);
}
