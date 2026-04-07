package tor.strategy.bitbotcoins.helper;

import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;

/**
 *
 * @author aitor.alcañiz
 */
public class StrategyHelper {

	public static boolean isMasToSell(MarketSummaryBean marketSummaryBean) {

		if (marketSummaryBean.getMas() < marketSummaryBean.getLast()) {
			return true;
		}
		return false;

	}

	public static boolean isMasToBuy(MarketSummaryBean marketSummaryBean) {

		if (marketSummaryBean.getMas() > marketSummaryBean.getLast()) {
			return true;
		}
		return false;

	}

	public static boolean isToSell(Rsi rsi, Williams williams, Macd macd) {
		if (rsi.getSignal() != null && williams.getSignal() != null) {
			if (!macd.getSignal()) {
				if (!rsi.getSignal()) {
					if (!williams.getSignal()) {
						return true;
					}
				}
			}
		}

		return false;
	}

	public static boolean isToBuy(Rsi rsi, Williams williams, Macd macd) {
		if (rsi.getSignal() != null && williams.getSignal() != null) {
			if (macd.getSignal()) {
				if (rsi.getSignal()) {
					if (williams.getSignal()) {
						return true;
					}
				}
			}
		}

		return false;
	}

	public static boolean isMacdToSell(Macd macd) {
		if (!macd.getSignal()) {
			return true;
		}
		return false;
	}

	public static boolean isMacdToBuy(Macd macd) {
		if (macd.getSignal()) {
			return true;
		}
		return false;
	}

	public static boolean isBuyAndClose(String direction, String status) {
		return direction.equals(AppConstants.BUY) && status.equals(AppConstants.CLOSED);
	}

	public static boolean isBuyAndOpen(String direction, String status) {
		return direction.equals(AppConstants.BUY) && status.equals(AppConstants.OPEN);
	}

	public static boolean isSellAndClose(String direction, String status) {
		return direction.equals(AppConstants.SELL) && status.equals(AppConstants.CLOSED);
	}

	public static boolean isSellAndOpen(String direction, String status) {
		return direction.equals(AppConstants.SELL) && status.equals(AppConstants.OPEN);
	}

}
