package tor.strategy.bitbotcoins.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.Market;
import tor.strategy.bitbotcoins.helper.AppConstants;

@Repository
public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {

	List<Configuration> findByMarket(Market market);

	List<Configuration> findByActiveBot(boolean activeBot);

	List<Configuration> findByActiveBotAndTimeRange(boolean activeBot, int timeRange);

	List<Configuration> findByTimeRange(int timeRange);

	@Query(value = AppConstants.findAllGroupByMarketNameSQL, nativeQuery = true)
	List<Configuration> findAllGroupByMarketName();

	@Query(value = AppConstants.findAllByMarketNameAndActiveBotSQL, nativeQuery = true)
	List<Configuration> findByMarketNameAndActiveBot(@Param("marketName") String marketName);
}
