package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author aitor.alcañiz
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Calculations implements Serializable {

	private static final long serialVersionUID = 1334L;

	List<MarketSummaryBean> marketSummaryBeans;
}
