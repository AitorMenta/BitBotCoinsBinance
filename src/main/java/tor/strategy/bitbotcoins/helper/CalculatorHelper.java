package tor.strategy.bitbotcoins.helper;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.FileAppender;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;

import tor.strategy.bitbotcoins.api.BittrexApi;
import tor.strategy.bitbotcoins.api.BittrexApi_BinancePort;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;

public class CalculatorHelper {

    public static Logger getLogger(String nameBot) {

        Logger logger = null;

        if (Logger.exists(nameBot) == null) {

            FileAppender fa = new FileAppender();
            fa.setName(nameBot);
            fa.setFile(nameBot + ".log");
            fa.setLayout(new PatternLayout("%d %-5p [%c{1}] %m%n"));
            fa.setThreshold(Level.DEBUG);
            fa.setAppend(true);
            fa.activateOptions();

            logger = Logger.getLogger(nameBot);
            logger.addAppender(fa);

        } else {
            logger = Logger.getLogger(nameBot);
        }

        return logger;
    }

    public static Logger getErrorLogger(String nameBot) {

        Logger logger = null;

        if (Logger.exists(nameBot) == null) {

            FileAppender fa = new FileAppender();
            fa.setName(nameBot);
            fa.setFile(nameBot + ".log");
            fa.setLayout(new PatternLayout("%d %-5p [%c{1}] %m%n"));
            fa.setThreshold(Level.ERROR);
            fa.setAppend(true);
            fa.activateOptions();

            logger = Logger.getLogger(nameBot);
            logger.addAppender(fa);

        } else {
            logger = Logger.getLogger(nameBot);
        }

        return logger;
    }

    public static double MA(List<Candle> candles, Configuration configuration) {

        double sumPriceClose = 0.0;

        int i = candles.size() - configuration.getMas();

        if (i < 0) {
            i = 0;
        }

        for (; i < candles.size(); i++) {
            sumPriceClose += candles.get(i).getClose();
        }

        return sumPriceClose / configuration.getMas();
    }

    public static Macd MACD(List<Candle> candles, Configuration configuration) {
        Macd first = new Macd(candles.get(0), configuration);
        Macd anterior = first;
        Macd actual = first;

        for (int i = 1; i < candles.size(); i++) {
            actual = new Macd(candles.get(i), anterior, configuration);
            anterior = actual;
        }
        // double s = actual.getSignal_();
        // double m = actual.getMacd();

        return actual;
    }

    public static Williams WILLIAMS(List<Candle> candles, Configuration configuration) {

        Williams first = new Williams(candles.get(0), configuration);
        Williams anterior = first;
        Williams actual = first;

        for (int i = 1; i < candles.size(); i++) {
            actual = new Williams(candles.get(i), anterior, configuration);
            anterior = actual;
        }
        // Help.print("WILLIAMS U :" +
        // Help.getDoubleValueFormatted(actual.getWilliams(), 2));
        return actual;
    }

    public static Rsi RSI(List<Candle> candles, Configuration configuration) {

        Rsi first = new Rsi(candles.get(0), configuration);
        Rsi anterior = first;
        Rsi actual = first;

        for (int i = 1; i < candles.size(); i++) {
            actual = new Rsi(candles.get(i), anterior, configuration);
            anterior = actual;
        }
//		Help.print("RSI U :" + Help.getDoubleValueFormatted(actual.getRsi(), 2));
        return actual;
    }

    public static ZonedDateTime getDate(int timeRange) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));

        switch (timeRange) {
            case 5:
                zonedDateTime = round5Minuts();
                return ZonedDateTime.of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(),
                        zonedDateTime.getDayOfMonth(), zonedDateTime.getHour(), zonedDateTime.getMinute(), 0, 0,
                        ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));

            case 60:
                zonedDateTime = round60Minuts();
                return ZonedDateTime.of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(),
                        zonedDateTime.getDayOfMonth(), zonedDateTime.getHour(), zonedDateTime.getMinute(), 0, 0,
                        ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));

            case 24:
                return ZonedDateTime.of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(),
                        zonedDateTime.getDayOfMonth(), zonedDateTime.getHour(), 0, 0, 0,
                        ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));
        }
        return ZonedDateTime.of(zonedDateTime.getYear(), zonedDateTime.getMonthValue(), zonedDateTime.getDayOfMonth(),
                zonedDateTime.getHour(), zonedDateTime.getMinute(), 0, 0, ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));
    }

    private static ZonedDateTime round5Minuts() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));

        int minuts = zonedDateTime.getMinute();

        int r = (minuts % 10);

        if (r < 3) {
            return zonedDateTime.minusMinutes(r);
        } else if (r >= 7) {
            return zonedDateTime.plusMinutes(10 - r);
        }
        return zonedDateTime.plusMinutes(5 - r);
    }

    private static ZonedDateTime round60Minuts() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(AppConstants.ZONE_ID_EUROPE_PARIS));

        int minuts = zonedDateTime.getMinute();

        int r = (minuts % 15);

        if (r < 7) {
            return zonedDateTime.minusMinutes(r);
        } else if (r >= 7) {
            return zonedDateTime.plusMinutes(15 - r);
        }
        return zonedDateTime.plusMinutes(5 - r);
    }

    public static List<Candle> getCandleSumary(String marketSymbol, int timeRange, BittrexApi_BinancePort port) throws IOException {

        // Bittrex → alternativo (mantienes tu lógica original)
        //String symbol = TradeHelper.changeMarketName(marketSymbol);
String symbol = marketSymbol;
        // Mapea tu timeRange a intervalos de Binance
        String interval = mapIntervalByTimeRange(timeRange);

        // Pide velas recientes (ajusta el limit si quieres más/menos)
        int limit = 200; // <- puedes cambiarlo según tu necesidad
        return port.getMarketsCandels(symbol, interval, limit);
    }

    /**
     * Mapea tu timeRange int al intervalo de Binance. Ajusta a tus rangos
     * reales si difieren.
     */
    private static String mapIntervalByTimeRange(int timeRange) {
        switch (timeRange) {
            case 1:   // 1 minuto
                return "1m";
            case 3:
                return "3m";
            case 5:
                return "5m";
            case 15:
                return "15m";
            case 30:
                return "30m";
            case 60:  // 1 hora
                return "1h";
            case 120:
                return "2h";
            case 240:
                return "4h";
            case 360:
                return "6h";
            case 480:
                return "8h";
            case 720:
                return "12h";
            case 1440: // 1 día
                return "1d";
            case 4320: // 3 días
                return "3d";
            case 10080: // 1 semana
                return "1w";
            default:
                // Fallback razonable si tu timeRange expresa minutos:
                if (timeRange < 60) {
                    return "1m";
                }
                if (timeRange < 240) {
                    return "1h";
                }
                if (timeRange < 1440) {
                    return "4h";
                }
                return "1d";
        }
    }

    public static String getCandleIntervalByTimeRange(int timeRange) {

        switch (timeRange) {
            case 5:
                return AppConstants.CANDLE_INTERVAL_MINUTE_5;
            case 60:
                return AppConstants.CANDLE_INTERVAL_HOUR_1;
        }
        return AppConstants.CANDLE_INTERVAL_DAY_1;
    }

}
