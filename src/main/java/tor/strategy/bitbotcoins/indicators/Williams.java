package tor.strategy.bitbotcoins.indicators;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.helper.AppConstants;

/**
 *
 * @author aitor.alcañiz
 */
@Getter
@Setter
@ToString
public class Williams {

	private MaxMin highLow;

	private Double williams;

	private Williams previousWilliams;
	private Candle todayCandle;

	private Configuration configuration;

	private Boolean signal;

	public Williams(double williams, Configuration configuration) {
		this.williams = williams;
		this.configuration = configuration;
		this.signal = calculateSignal();
	}

	public Williams(Candle todayCandle, Configuration configuration) {
		this.configuration = configuration;
		this.previousWilliams = null;
		this.todayCandle = todayCandle;
		this.highLow = calculateAvgHighAndLow(this.configuration.getWilliamsPeriod());
		this.williams = calculateWilliams();
		this.signal = calculateSignal();
	}

	public Williams(Candle todayCandle, Williams previousWilliams, Configuration configuration) {
		this.configuration = configuration;
		this.previousWilliams = previousWilliams;
		this.todayCandle = todayCandle;
		this.highLow = calculateAvgHighAndLow(this.configuration.getWilliamsPeriod());
		this.williams = calculateWilliams();
		this.signal = calculateSignal();
	}

	public Candle getCandle() {
		return todayCandle;
	}

	private Double calculateWilliams() {
		if (highLow != null) {
			return ((highLow.max - todayCandle.getClose()) / (highLow.max - highLow.min)) * -100.0;
		}
		return null;
	}

	private MaxMin calculateAvgHighAndLow(int periodo) {

		MaxMin highLowAux = new MaxMin();

		Williams aux = this;

		int count = 0;

		while (aux != null && count < periodo) {
			calculateHighAndLow(highLowAux, aux.getCandle());
			aux = aux.previousWilliams;
			count++;
		}

		if (count == periodo) {
			return highLowAux;
		}
		return null;
	}

	private void calculateHighAndLow(MaxMin highLow, Candle candle) {

		double high = candle.getHigh();
		double low = candle.getLow();

		if (high > highLow.max) {
			highLow.max = high;
		}
		if (low < highLow.min) {
			highLow.min = low;
		}
	}

	private Boolean calculateSignal() {
		if (this.williams != null) {
			if (this.williams > configuration.getWilliamsBuy() && this.williams < configuration.getWilliamsSell()) {
				return AppConstants.NEUTRO;

			} else if (this.williams <= configuration.getWilliamsBuy()) {
				return AppConstants.COMPRA;
			} else {
				return AppConstants.VENTA;
			}
		}
		return null;
	}
}
