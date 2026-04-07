package tor.strategy.bitbotcoins.helper;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import tor.strategy.bitbotcoins.api.BinanceSignedClient;

import tor.strategy.bitbotcoins.api.BittrexApi;
import tor.strategy.bitbotcoins.api.BittrexApi_BinancePort;
import tor.strategy.bitbotcoins.bean.Balance;
import tor.strategy.bitbotcoins.bean.OrderBean;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.Order;
import tor.strategy.bitbotcoins.entity.Transaction;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;

public class TradeHelper {

//	public static String getReverseMarketName_(String merketSymbol) {
//
//		return merketSymbol.split("-")[1].concat("-").concat(merketSymbol.split("-")[0]);
//	}
    public static boolean isAfterSleepBuy(boolean nowIsAfterThanOrderUpdate, String updatedAt, int timeRange) {
        return !nowIsAfterThanOrderUpdate ? nowIsAfterThanOrderUpdate : nowIsAfterThanOrderUpdate(updatedAt, timeRange);
    }

    public static boolean hasMarginBetweenOrders(double last, double limit, double marginPercenage,
            boolean isMarginOk) {
        if (marginPercenage == 0) {
            return true;

        }
        // return !isMarginOk ? isMarginOk : (last / limit) * 100 >= marginPercenage;
        double margin = getPricePercentageIncrease(last, limit);

        // System.out.println("------------------------------------------------>" +
        // margin + " <= " + marginPercenage);
        return !isMarginOk ? isMarginOk : margin <= marginPercenage;
    }

    public static double getPricePercentageIncrease(double newValue, double oldValue) {
        // https://www.disfrutalasmatematicas.com/numeros/porcentaje-diferencia.html
        // double dif =

        return ((newValue - oldValue) / oldValue) * 100;// return ((lastPrice - oldPrice) / oldPrice) * 100;
    }

    public static boolean areTotalOrdersAvailable(List<Order> ordersList, double maxOrders) {
        return ordersList.size() >= maxOrders ? false : true;
    }

    public static boolean nowIsAfterThanOrderUpdate(String updatedAt, int timeRange) {
        return Help.now().isAfter(ZonedDateTime.parse(updatedAt).plusSeconds(getSeconsByTimeRange(timeRange)));
    }

    public static int getSeconsByTimeRange(int timeRange) {
        switch (timeRange) {
            case 1:
                return 60;

            case 5:
                return 300;

            case 60:
                return 3600;

            case 24:
                return 86400;
            default:
                return 300;
        }
    }

    public static double getTotalCoin(double last, double totalToExpend) {
        return totalToExpend / last;
    }

    public static String generateDemoId(String marketSymbol, int timeRange) {
        String chunk = timeRange + "_DEMO_" + marketSymbol + "_";
        String id = UUID.randomUUID().toString();
        int countLetters = chunk.length();

        return chunk + id.substring(0, id.length() - countLetters);
    }

    public static double getTotalToSellNet(Order order, double last) {
        double totalToSell = order.getFillQuantity() * last;
        return totalToSell - getComission(totalToSell);
    }

    public static double getComission(double last) {// 0.0007737786
        return (0.25 * last) / 100;
    }

 public static double getDisponible(int numOrders,
                                   Configuration configuration,
                                   BittrexApi_BinancePort port) throws IOException {

    String baseAsset = configuration.getMarket().getBaseCurrency();
    Balance balance;

    if (!configuration.isDemo()) {
        // Llama a Binance a través del port y obtiene TU DTO Balance
        balance = port.getBalanceByCurrencySymbol(baseAsset);
        if (balance == null) {
            // Si no existe saldo de ese asset, trátalo como 0
            balance = new Balance(baseAsset, 0.0, 0.0, null);
        }
    } else {
        // Modo demo: disponible = maxBidOrder (como hacías)
        balance = new Balance(baseAsset,
                              configuration.getMaxBidOrder(),
                              configuration.getMaxBidOrder(),
                              null);
    }

    double available = balance.getAvailable();
    double maxBid = configuration.getMaxBidOrder();
    int maxOrders = configuration.getMaxNumOrders();

    if (numOrders < maxOrders) {
        if (available >= maxBid) return maxBid;
        if (available <  maxBid) return available;
    }
    return 0.0;
}

    public static double getTotalCoinLessTax(double last, double totalToExpend) {
        double totalComission = getComission(totalToExpend);
        return (totalToExpend - totalComission) / last;
    }

    public static double getMinimumGain(double totalToSellNet, double minGainOrder) {
        return totalToSellNet * minGainOrder;
    }

    public static double getSellGain(double totalToSellNet, Order order) {
        return totalToSellNet - (order.getProceeds() + order.getCommission());
    }

    public static boolean nowIsAfterThanSellTime(String updatedAt, int timeRange) {
        return Help.now().isAfter(ZonedDateTime.parse(updatedAt).plusSeconds(timeRange));
    }

    public static String changeMarketName(String marketName) {

        String symbols[] = marketName.split("-");
        return symbols[1].concat("-").concat(symbols[0]);
    }

    public static double calculateOrderTotal(OrderBean order, String direction) {

        double totals = 0.0;

        switch (direction) {

            case AppConstants.BUY:
                totals = order.getCommission() + order.getProceeds();
                break;

            case AppConstants.SELL:
                totals = order.getProceeds() - order.getCommission();
                break;
        }

        return totals;
    }

    public static double calculateOrderTotal(double commission, double proceeds, String direction) {

        double totals = 0.0;

        switch (direction) {

            case AppConstants.BUY:
                totals = commission + proceeds;
                break;

            case AppConstants.SELL:
                totals = proceeds - commission;
                break;
        }

        return totals;
    }

    public static void prepareCancelBuyPrint(String uuid, String marketName) {
        String s = "Cancelada compra " + uuid;

        printSpaces(s);

        // logger.debug("[ " + marketName + " ] " + s);
    }

    public static void prepareCancelSellPrint(String uuid, String marketName) {
        String s = "Cancelada venta " + uuid;

        printSpaces(s);

        // logger.debug("[ " + marketName + " ] " + s);
    }

    private static void printSpaces(String s) {
        Help.print("");
        Help.print("");
        Help.print(s);
        Help.print("");
        Help.print("");
    }

    public static void preparePreSellPrint(String uuid, double gains, String baseCurrency) {
        String s = "Pre Sell " + baseCurrency + " ~E : " + Help.getDoubleValueFormatted(gains) + "\nuuid=" + uuid;

        printSpaces(s);

    }

    public static void prepareSellPrint(Order order, Transaction transaction, Configuration configuration) {
        String s = "Uuid : " + order.getUuid() + "\nSell at : " + Help.nowFormat() + "\n"
                + configuration.getMarket().getBaseCurrency() + " : "
                + Help.getDoubleValueFormatted(transaction.getResume());

        s = "\n" + s;

        printSpaces(s);

        // logger.debug("[ " + configuration.getMarket().getMarketName() + " ] " + s);
    }

    public static void preparePreBuyPrint(String marketSymbol, double last, String uuid) {

        String s = "Pre Buy " + marketSymbol + " at " + Help.getDoubleValueFormatted(last) + "\nuuid=" + uuid;

        TradeHelper.printSpaces(s);
    }

    public static void prepareLossesPrint(double gains, double last, String uuid, String marketName) {

        String s = "Losses at " + marketName + "\nif Buy at : " + Help.getDoubleValueFormatted(last) + "\nGain : "
                + Help.getDoubleValueFormatted(gains) + "\nuuid : " + uuid;

        TradeHelper.printSpaces(s);

        // Help.soundSell(s, "Mario", configurantion.getMarketSymbol());
    }

    public static void printIndicatorResults(Macd macd, Rsi rsi, Williams williams, Configuration configuration) {

        Help.print("MACD   : " + Help.getDoubleValueFormatted(macd.getMacd(), 8));
        Help.print("SIGNAL : " + Help.getDoubleValueFormatted(macd.getSignal_(), 8));
        Help.print("RSI       : " + Help.getDoubleValueFormatted(rsi.getRsi(), 8));
        Help.print("W %     : " + Help.getDoubleValueFormatted(williams.getWilliams(), 8));

        Help.print("MACD(BUY) : " + macd.getSignal());
        Help.print("RSI(" + configuration.getRsiBuy() + ") : " + rsi.getSignal());
        Help.print("W(" + configuration.getWilliamsBuy() + ") : " + williams.getSignal());

    }

    public static OrderBean createBuyLimit_DEMO(double last, double totalCoin, double totalToExpend, String nameMerket,
            int timeRange) {

        OrderBean order = new OrderBean();

        order.setId(TradeHelper.generateDemoId(nameMerket, timeRange));

        order.setMarketSymbol(nameMerket);
        order.setDirection(AppConstants.BUY);
        order.setQuantity(totalCoin);
        order.setLimit(last);

        order.setFillQuantity(totalCoin);
        double comision = TradeHelper.getComission(totalToExpend);

        order.setCommission(comision);
        order.setProceeds(totalToExpend + comision);
        order.setStatus(AppConstants.OPEN);

        String date = Help.now().toString();

        order.setUpdatedAt(date);
        order.setCreatedAt(date);
        order.setClosedAt(date);

        return order;
    }

    public static OrderBean createSellLimit_DEMO(Order order, double last, String nameMerket, int timeRange) {

        OrderBean aux = new OrderBean();

        aux.setId(TradeHelper.generateDemoId(nameMerket, timeRange));

        aux.setMarketSymbol(nameMerket);
        aux.setDirection(AppConstants.SELL);

        aux.setQuantity(order.getQuantity());
        aux.setLimit(last);
        aux.setFillQuantity(order.getFillQuantity());

        double total = order.getFillQuantity() * last;
        double comision = TradeHelper.getComission(total);

        aux.setCommission(comision);
        aux.setProceeds(total - comision);

        aux.setStatus(AppConstants.OPEN);

        String date = Help.now().toString();

        aux.setClosedAt(date);
        aux.setUpdatedAt(date);
        aux.setCreatedAt(date);

        return aux;

    }

}
