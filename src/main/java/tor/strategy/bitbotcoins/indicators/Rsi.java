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
public class Rsi {

	private double gain;
	private double lost;
	private Avg avgGainLost;
	private Double rsi;
	private Rsi previousRsi;
	private Candle todayCandle;
	private Configuration configuration;

	private Boolean signal;

	public Rsi(double rsi, Configuration configuration) {
		this.rsi = rsi;
		this.configuration = configuration;
		this.signal = calculateSignal();
	}

	public Rsi(Candle todayCandle, Configuration configuration) {
		this.configuration = configuration;
		this.previousRsi = null;
		this.todayCandle = todayCandle;

		this.gain = calculateGain(todayCandle.getClose(), todayCandle.getClose());
		this.lost = calculateLost(todayCandle.getClose(), todayCandle.getClose());

		this.avgGainLost = calculateAvgGainAndLost(configuration.getRsiPeriod());

		this.rsi = calculateRSI();

		this.signal = calculateSignal();
	}

	public Rsi(Candle todayCandle, Rsi previousRsi, Configuration configuration) {
		this.configuration = configuration;

		this.previousRsi = previousRsi;
		this.todayCandle = todayCandle;

		this.gain = calculateGain(previousRsi.getCandle().getClose(), todayCandle.getClose());
		this.lost = calculateLost(previousRsi.getCandle().getClose(), todayCandle.getClose());

		this.avgGainLost = calculateAvgGainAndLost(configuration.getRsiPeriod());

		this.rsi = calculateRSI();

		this.signal = calculateSignal();
	}

	public Candle getCandle() {
		return todayCandle;
	}

	private double calculateGain(double yesterdayClose, double todayClose) {
//SI(C6>C5;C6-C5;0)
		if (todayClose > yesterdayClose) {
			return todayClose - yesterdayClose;
		}
		return 0.0;
	}

	private double calculateLost(double yesterdayClose, double todayClose) {
//SI(C6>C5;C6-C5;0)
		if (todayClose > yesterdayClose) {
			return 0.0;

		}
		return yesterdayClose - todayClose;
	}

	private Avg calculateAvgGainAndLost(int periodo) {
		Avg avg = new Avg();

		avg.mediaSubidas += this.gain;
		avg.mediaBajadas += this.lost;

		Rsi aux = this.previousRsi;

		int count = 1;

		while (aux != null && count < periodo) {
			avg.mediaSubidas += aux.gain;
			avg.mediaBajadas += aux.lost;

			aux = aux.previousRsi;
			count++;
		}

		if (count == periodo) {
			avg.mediaSubidas /= periodo;
			avg.mediaBajadas /= periodo;

			return avg;
		}
		return null;
	}

	private Double calculateRSI() {

		if (this.avgGainLost != null) {
			return 100 - (100 / (1 + (this.avgGainLost.mediaSubidas / this.avgGainLost.mediaBajadas)));
		}
		return null;
	}

	private Boolean calculateSignal() {
		if (this.rsi != null) {
			if (this.rsi > configuration.getRsiBuy() && this.rsi < configuration.getRsiSell()) {
				return AppConstants.NEUTRO;

			} else if (this.rsi <= configuration.getRsiBuy()) {
				return AppConstants.COMPRA;
			} else {
				return AppConstants.VENTA;
			}
		}
		return null;
	}
}
