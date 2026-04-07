package tor.strategy.bitbotcoins.helper;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import tor.strategy.bitbotcoins.api.BinanceApi; // Tu clase de la API
import tor.strategy.bitbotcoins.bean.Candle; // Tu bean de velas
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.Market; // Tu entidad de base de datos
import tor.strategy.bitbotcoins.motor.ConexionMYSQL;

public class HistorialHelper {

	/**
	 * Descarga el historial de 1 año (en velas diarias) para la entidad Market
	 * proporcionada.
	 * 
	 * @throws SQLException
	 */
	public static void cargarHistorialAnual(Market market, ConexionMYSQL calculationsConnexion) throws SQLException {

		// 1. Seguridad: Comprobamos que el mercado no sea nulo
		if (market == null || market.getMarketName() == null) {
			System.err.println("Error: El mercado proporcionado es nulo.");
			return;
		}

		// 2. Extraemos el símbolo directamente de tu entidad (Ej: "BTCUSDT")
		String mercadoSymbol = market.getMarketName();

		// 3. Calculamos los timestamps (hoy y hace 365 días)
		long endTime = System.currentTimeMillis();
		long startTime = Instant.ofEpochMilli(endTime).minus(365, ChronoUnit.DAYS).toEpochMilli();

		// 4. Intervalo de 1 día ("1d") para no superar las 1000 velas por petición
		String intervalo = "1d";

		try {
			// 5. Hacemos la llamada usando el símbolo extraído del objeto Market
			List<Candle> historial = BinanceApi.getHistoricalCandles_(mercadoSymbol, intervalo, startTime, endTime);
			
			for (Candle candle : historial) {

				MarketSummaryBean marketSummaryBean = candle.toMarketSummaryBean();
				
				marketSummaryBean.setMarketName(market.getMarketName());

				if (marketSummaryBean != null) {
					SqlHelper.insertMarketSummary(calculationsConnexion, marketSummaryBean, 60);
				}
			}

			// 6. Evaluamos la respuesta
			if (historial != null && !historial.isEmpty()) {
				System.out.println("Éxito [" + mercadoSymbol + "]: Se han descargado " + historial.size() + " velas.");

				// Aquí iría tu lógica para guardar la lista 'historial' en la Base de Datos
				// o pasársela al calculador de indicadores.

			} else {
				System.out.println(
						"Aviso [" + mercadoSymbol + "]: No se han encontrado datos o el mercado es demasiado nuevo.");
			}

		} catch (IOException e) {
			System.err
					.println("Error al conectar con Binance para el mercado " + mercadoSymbol + ": " + e.getMessage());
		}
	}
}