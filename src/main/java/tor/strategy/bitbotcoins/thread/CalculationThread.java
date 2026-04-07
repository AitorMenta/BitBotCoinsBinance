package tor.strategy.bitbotcoins.thread;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
//import static org.apache.maven.wagon.PathUtils.port;

import tor.strategy.bitbotcoins.api.BittrexApi_BinancePort;
import tor.strategy.bitbotcoins.bean.Calculations;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketInfoBean;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.helper.AppConstants;
import tor.strategy.bitbotcoins.helper.CalculatorHelper;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;
import tor.strategy.bitbotcoins.repository.ConfigurationRepository;
import tor.strategy.bitbotcoins.repository.OrderHistoricRepository;
import tor.strategy.bitbotcoins.repository.OrderRepository;
import tor.strategy.bitbotcoins.repository.TransactionRepository;

public class CalculationThread extends Thread {

    private Configuration configuration;

    private ConfigurationRepository configurationRepository;
    private OrderRepository orderRepository;
    private OrderHistoricRepository orderHistoricRepository;
    private TransactionRepository transactionRepository;

    private Logger loggerError;
    private final BittrexApi_BinancePort port;

    public CalculationThread(Configuration configuration, ConfigurationRepository configurationRepository,
            OrderRepository orderRepository, OrderHistoricRepository orderHistoricRepository,
            TransactionRepository transactionRepository, Logger loggerError) {

        this.configuration = configuration;

        this.configurationRepository = configurationRepository;
        this.orderRepository = orderRepository;
        this.orderHistoricRepository = orderHistoricRepository;
        this.transactionRepository = transactionRepository;

        this.loggerError = loggerError;
        this.port = BittrexApi_BinancePort.fromConfiguration(configuration);

    }

    @Override
    public void run() {

        String marketName = configuration.getMarket().getMarketName();

        double last;

        try {
        	MarketInfoBean infoPrice=port.getPriceInfo(marketName);
            // last desde Binance (equivalente a Bittrex v1)
             last = infoPrice.getLast();

            List<MarketSummaryBean> marketSummaryBeans = new ArrayList<>();
            marketSummaryBeans.add(createMarketSummaryBean(configuration, last, marketName, 5,port));
            marketSummaryBeans.add(createMarketSummaryBean(configuration, last, marketName, 60,port));
            marketSummaryBeans.add(createMarketSummaryBean(configuration, last, marketName, 24,port));

            Calculations calculations = new Calculations(marketSummaryBeans);

            List<Configuration> configurations
                    = this.configurationRepository.findByMarketNameAndActiveBot(marketName);

            for (Configuration cfg : configurations) {
                if (cfg.getUser().getStatus().equals(AppConstants.USER_STAUS_ACTIVE)) {
                    TradeThread trade = new TradeThread(
                            calculations, cfg, configurationRepository,
                            orderRepository, orderHistoricRepository, transactionRepository, loggerError
                    );
                    trade.start();
                }
            }

        } catch (IOException e) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            loggerError.error(sw.toString());
            System.err.print(sw.toString());
        }

    }

    private void createFile(String calculationsJson, String path) throws IOException {

        File file = new File(path);

        if (file.exists()) {
            file.delete();
        }

        FileWriter fileWriter = new FileWriter(path);

        fileWriter.write(calculationsJson);

        fileWriter.flush();
        fileWriter.close();

    }

  private MarketSummaryBean createMarketSummaryBean(Configuration configuration, Double last, String marketName, int timeRange, BittrexApi_BinancePort port) throws IOException {

    // Velas desde Binance (vía el port)
    List<Candle> candleSummary = CalculatorHelper.getCandleSumary(marketName, timeRange, port);

    if (candleSummary == null || candleSummary.isEmpty()) {
        // Si no hay velas, evita NPE: crea un MarketSummaryBean “vacío” o lanza IOException
        Candle empty = new Candle(null, 0, 0, 0, 0, 0, 0, 0);
        Macd macd = new Macd(empty, configuration);
        Rsi rsi = new Rsi(empty, configuration);
        Williams w = new Williams(empty, configuration);
        return new MarketSummaryBean(empty, marketName, last, 0.0, 0.0, 0.0, 0.0, 0.0, timeRange);
    }

    // Última vela
    Candle candle = candleSummary.get(candleSummary.size() - 1);

    // Indicadores
    Macd macd = CalculatorHelper.MACD(candleSummary, configuration);
    Rsi rsi = CalculatorHelper.RSI(candleSummary, configuration);
    Williams williams = CalculatorHelper.WILLIAMS(candleSummary, configuration);

    // Saneos (NaN/null → 0.0)
    if (rsi.getRsi() == null || Double.isNaN(rsi.getRsi())) rsi.setRsi(0.0);
    if (williams.getWilliams() == null || Double.isNaN(williams.getWilliams())) williams.setWilliams(0.0);
    if (macd.getMacd() == null || Double.isNaN(macd.getMacd())) macd.setMacd(0.0);
    if (macd.getSignal_() == null || Double.isNaN(macd.getSignal_())) macd.setSignal_(0.0);

    // Media móvil (usa tu helper tal cual)
    double ma = CalculatorHelper.MA(candleSummary, configuration);

    return new MarketSummaryBean(
            candle,
            marketName,
            last,
            macd.getMacd(),
            macd.getSignal_(),
            rsi.getRsi(),
            williams.getWilliams(),
            ma,
            timeRange
    );
}
}
