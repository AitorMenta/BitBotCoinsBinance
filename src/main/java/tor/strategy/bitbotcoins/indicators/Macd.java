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
public class Macd {

	private Double fastEMEA;// 12
	private Double slowEMEA;// 26

	private Double macd;

	private Double signal_;

	private Double histogram;

	private Macd previousMacd;
	private Candle todayCandle;

	private Configuration configuration;

	private Boolean signal;

	public Macd(double macd, double signal_, Configuration configuration) {
		this.macd = macd;
		this.signal_ = signal_;
		this.configuration = configuration;
		this.signal = calculateSignal();
	}

	public Macd(Candle todayCandle, Configuration configuration) {
		this.configuration = configuration;

		this.previousMacd = null;

		this.todayCandle = todayCandle;

		this.fastEMEA = calculateFastEMEA(configuration.getMacdFastPeriod());
		this.slowEMEA = calculateSlowEMEA(configuration.getMacdSlowPeriod());

		this.macd = calculateMACD();

		this.signal_ = calculateSignalEMEA(configuration.getMacdSignalPeriod());

		this.histogram = calculateHistogram();

		this.signal = calculateSignal();

	}

	public Macd(Candle todayCandle, Macd previousMacd, Configuration configuration) {
		this.configuration = configuration;

		this.previousMacd = previousMacd;

		this.todayCandle = todayCandle;

		this.fastEMEA = calculateFastEMEA(configuration.getMacdFastPeriod());
		this.slowEMEA = calculateSlowEMEA(configuration.getMacdSlowPeriod());

		this.macd = calculateMACD();

		this.signal_ = calculateSignalEMEA(configuration.getMacdSignalPeriod());

		this.histogram = calculateHistogram();

		this.signal = calculateSignal();

	}

	private Double calculateMACD() {
		if (this.fastEMEA != null && this.slowEMEA != null) {
			return this.fastEMEA - this.slowEMEA;
		}
		return null;
	}

	private Double calculateHistogram() {
		if (this.macd != null && this.signal_ != null) {
			return this.macd - this.signal_;
		}
		return null;
	}

	private Double calculateSignalEMEA(int periodo) {
		if (this.macd != null) {

			Macd aux = this;

			if (aux.previousMacd.getSignal_() != null) {
				return calculateEMA(aux.getMacd(), aux.previousMacd.getSignal_(), periodo);
			} else {
				return calculateSignalSMEA(aux, periodo);
			}
		}
		return null;
	}

	private Double calculateFastEMEA(int periodo) {
		Macd aux = this;
		if (aux.previousMacd != null) {

			if (aux.previousMacd.getFastEMEA() != null) {
				return calculateEMA(aux.getCandle().getClose(), aux.previousMacd.getFastEMEA(), periodo);
			} else {
				return calculateSMEA(aux, periodo);
			}
		}
		return null;
	}

	private Double calculateSlowEMEA(int periodo) {
		Macd aux = this;
		if (aux.previousMacd != null && aux.previousMacd.getSlowEMEA() != null) {
			return calculateEMA(aux.getCandle().getClose(), aux.previousMacd.getSlowEMEA(), periodo);
		} else {
			return calculateSMEA(aux, periodo);
		}
	}

	private Double calculateSMEA(Macd aux, int periodo) {

		Double avgAux = 0.0;
		int count = 0;

		while (aux != null && count < periodo) {
			avgAux += aux.getCandle().getClose();
			aux = aux.previousMacd;
			count++;
		}

		if (count == periodo) {
			return avgAux / periodo;
		}
		return null;
	}

	private Double calculateSignalSMEA(Macd aux, int periodo) {
		Double avgAux = 0.0;
		int count = 0;

		while (aux != null && aux.getMacd() != null && count < periodo) {
			avgAux += aux.getMacd();
			aux = aux.previousMacd;
			count++;
		}

		if (count == periodo) {
			return avgAux / periodo;
		}
		return null;
	}

	private Double calculateEMA(double actualClose, double previousEMEA, int periodo) {
		double k = 2.0 / (1.0 + periodo);
		return (actualClose * k) + (previousEMEA * (1.0 - k));
	}

	private Boolean calculateSignal() {
		if (this.macd != null && this.signal_ != null) {
			if (this.macd > this.signal_) {
				return AppConstants.VENTA;
			} else {
				return AppConstants.COMPRA;
			}
		}
		return null;
	}

	public Candle getCandle() {
		return todayCandle;
	}

	public Double getFastEMEA() {
		return fastEMEA;
	}

	public Double getSlowEMEA() {
		return slowEMEA;
	}

	public Double getMacd() {
		return macd;
	}

	public Double getSignal_() {
		return signal_;
	}

}
