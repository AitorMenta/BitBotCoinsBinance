package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author aitor.alcañiz
 */
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MarketSummaryBean implements Serializable {

	private static final long serialVersionUID = 45655L;

	private String startsAt;
	private String marketName;
	private Double last;
	private Double open;
	private Double high;
	private Double low;
	private Double close;
	private Double volume;
	private Double baseVolume;
	private Double quoteVolume;
	private Double macd;
	private Double _signal;
	private Double rsi;
	private Double williams;
	private Integer timeRange;
	private Double mas;

	public MarketSummaryBean(Candle candle, String marketName, double last, Double macd, Double _signal, Double rsi,
			Double williams, Double mas, int timeRange) {
		super();

		this.marketName = marketName;
		this.last = last;

		this.startsAt = candle.getStartsAt();
		this.open = candle.getOpen();
		this.high = candle.getHigh();
		this.low = candle.getLow();
		this.close = candle.getClose();
		this.volume = candle.getVolume();
		this.baseVolume = candle.getBaseVolume();
		this.quoteVolume = candle.getQuoteVolume();

		this.last = last;

		this.macd = macd;
		this._signal = _signal;
		this.rsi = rsi;
		this.williams = williams;
		this.timeRange = timeRange;
		this.mas = mas;
	}

	public MarketSummaryBean(Candle candle, String marketName, double last, Double macd, Double _signal, Double rsi,
			Double williams, int timeRange) {
		super();

		this.marketName = marketName;
		this.last = last;

		this.startsAt = candle.getStartsAt();
		this.open = candle.getOpen();
		this.high = candle.getHigh();
		this.low = candle.getLow();
		this.close = candle.getClose();
		this.volume = candle.getVolume();
		this.baseVolume = candle.getBaseVolume();
		this.quoteVolume = candle.getQuoteVolume();

		this.last = last;

		this.macd = macd;
		this._signal = _signal;
		this.rsi = rsi;
		this.williams = williams;
		this.timeRange = timeRange;
	}
	

}
