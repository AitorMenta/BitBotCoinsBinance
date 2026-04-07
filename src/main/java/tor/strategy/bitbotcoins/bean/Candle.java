package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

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
public class Candle implements Serializable
{

    private static final long serialVersionUID = 4565L;

    private String startsAt;
    private double open;
    private double high;
    private double low;
    private double close;
    private double volume;
    private double baseVolume;
    private double quoteVolume;

    /**
	 * Convierte este objeto Candle en un MarketSummaryBean.
	 * Nota: Los campos como marketName, macd, rsi, etc., quedarán a null 
	 * porque la vela no contiene esa información.
	 */
	public MarketSummaryBean toMarketSummaryBean() {
		
		MarketSummaryBean bean = new MarketSummaryBean();
		
		bean.setStartsAt(this.startsAt);
		bean.setOpen(this.open);
		bean.setHigh(this.high);
		bean.setLow(this.low);
		bean.setClose(this.close);
		bean.setVolume(this.volume);
		bean.setBaseVolume(this.baseVolume);
		bean.setQuoteVolume(this.quoteVolume);
		
		// Opcional: Normalmente el último precio (last) coincide con el cierre de la vela (close)
		bean.setLast(this.close);
		
		return bean;
	}
}
