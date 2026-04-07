
package tor.strategy.bitbotcoins.api;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import org.json.JSONArray;
import org.json.JSONObject;

import tor.strategy.bitbotcoins.bean.Balance;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.MarketInfoBean;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.bean.OrderBean;
import tor.strategy.bitbotcoins.bean.Summary;
import tor.strategy.bitbotcoins.bean.Summary_v1;

public final class BinanceDtoMapper {

    private static final ThreadLocal<SimpleDateFormat> ISO = ThreadLocal.withInitial(() -> {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f;
    });

    private BinanceDtoMapper(){}

    private static String iso(long ms){
        return ISO.get().format(new Date(ms));
    }

    // ---------- Balances (/api/v3/account)
    public static List<Balance> toBalances(JSONObject account, Long serverTime){
        List<Balance> out = new ArrayList<>();
        JSONArray arr = account.optJSONArray("balances");
        if (arr == null) return out;
        String updatedAt = serverTime == null ? null : iso(serverTime);
        for (int i=0;i<arr.length();i++){
            JSONObject b = arr.getJSONObject(i);
            String asset = b.optString("asset", null);
            double free = b.optDouble("free", 0.0);
            double locked = b.optDouble("locked", 0.0);
            double total = free + locked;
            Balance bal = new Balance(asset, total, free, updatedAt);
            out.add(bal);
        }
        return out;
    }

    // ---------- Klines -> Candle
    // ---------- Klines -> Candle (Binance)
public static List<Candle> toCandles(JSONArray klines){
    List<Candle> out = new ArrayList<>(klines.length());
    for (int i = 0; i < klines.length(); i++){
        JSONArray k = klines.getJSONArray(i);

        // Validación mínima de longitud
        if (k.length() < 12) continue;

        long openTime   = toLong(k.get(0));
        long closeTime  = toLong(k.get(6));

        double open     = toDouble(k.get(1));
        double high     = toDouble(k.get(2));
        double low      = toDouble(k.get(3));
        double close    = toDouble(k.get(4));

        double baseVol  = toDouble(k.get(5));  // base asset volume
        double quoteVol = toDouble(k.get(7));  // quote asset volume

        // Opcionales (por si quieres guardarlos en tu modelo)
        int trades          = optInt(k, 8, 0);
        double takerBaseVol = optDouble(k, 9, 0.0);
        double takerQuoteVol= optDouble(k,10, 0.0);

        // Ajusta al constructor real de tu Candle:
        Candle c = new Candle(
            iso(openTime),      // o usa openTime si tu modelo es long
            open, high, low, close,
            baseVol,            // volume
            baseVol,            // baseVolume (alias)
            quoteVol            // quoteVolume
            // si tienes campos extra, añade closeTime, trades, etc.
        );
        out.add(c);
    }
    return out;
}

private static double toDouble(Object o){
    if (o instanceof Number) return ((Number)o).doubleValue();
    if (o instanceof String) return Double.parseDouble((String)o);
    throw new IllegalArgumentException("Valor no numérico: " + o);
}
private static long toLong(Object o){
    if (o instanceof Number) return ((Number)o).longValue();
    if (o instanceof String) return Long.parseLong((String)o);
    throw new IllegalArgumentException("Valor no long: " + o);
}
private static int optInt(JSONArray k, int idx, int def){
    Object o = k.opt(idx);
    if (o == null) return def;
    if (o instanceof Number) return ((Number)o).intValue();
    if (o instanceof String && !((String)o).isEmpty()) return Integer.parseInt((String)o);
    return def;
}
private static double optDouble(JSONArray k, int idx, double def){
    Object o = k.opt(idx);
    if (o == null) return def;
    if (o instanceof Number) return ((Number)o).doubleValue();
    if (o instanceof String && !((String)o).isEmpty()) return Double.parseDouble((String)o);
    return def;
}


    // ---------- 24h ticker -> MarketSummaryBean & Summary
    public static MarketSummaryBean toMarketSummary(JSONObject t24, String bittrexSymbol){
        MarketSummaryBean m = new MarketSummaryBean();
        m.setMarketName(bittrexSymbol);
        double last = t24.optDouble("lastPrice", t24.optDouble("prevClosePrice", 0.0));
        double high = t24.optDouble("highPrice", 0.0);
        double low  = t24.optDouble("lowPrice", 0.0);
        double volBase  = t24.optDouble("volume", 0.0);
        double volQuote = t24.optDouble("quoteVolume", 0.0);
        m.setLast(last);
        m.setOpen(0.0);
        m.setHigh(high);
        m.setLow(low);
        m.setClose(last);
        m.setVolume(volBase);
        m.setBaseVolume(volBase);
        m.setQuoteVolume(volQuote);
        return m;
    }

    public static Summary toSummary(JSONObject t24, String symbol){
        Summary s = new Summary();
        s.setSymbol(symbol);
        s.setHigh(t24.optDouble("highPrice", 0.0));
        s.setLow(t24.optDouble("lowPrice", 0.0));
        s.setVolume(t24.optDouble("volume", 0.0));
        s.setBaseVolume(t24.optDouble("volume", 0.0));
        s.setQuoteVolume(t24.optDouble("quoteVolume", 0.0));
        s.setPercentChange(t24.optDouble("priceChangePercent", 0.0));
        s.setUpdatedAt(t24.optString("closeTime", null));
        return s;
    }

    public static Summary_v1 toSummaryV1(JSONObject t24, String bittrexSymbol){
        return toSummaryV1(t24, null, bittrexSymbol);
    }

    public static Summary_v1 toSummaryV1(JSONObject t24, JSONObject bookTicker, String bittrexSymbol){
        Summary_v1 s = new Summary_v1();
        s.setMarketName(bittrexSymbol);
        s.setHigh(t24.optDouble("highPrice", 0.0));
        s.setLow(t24.optDouble("lowPrice", 0.0));
        s.setVolume(t24.optDouble("volume", 0.0));
        s.setLast(t24.optDouble("lastPrice", 0.0));
        s.setBaseVolume(t24.optDouble("quoteVolume", 0.0));
        s.setTimeStamp(String.valueOf(t24.optLong("closeTime", 0L)));
        if (bookTicker != null) {
            s.setBid(bookTicker.optDouble("bidPrice", 0.0));
            s.setAsk(bookTicker.optDouble("askPrice", 0.0));
        } else {
            s.setBid(t24.optDouble("bidPrice", 0.0));
            s.setAsk(t24.optDouble("askPrice", 0.0));
        }
        return s;
    }

    // ---------- ExchangeInfo -> MarketBean
    public static List<MarketBean> toMarketBeans(JSONObject exchangeInfo){
        List<MarketBean> out = new ArrayList<>();
        JSONArray symbols = exchangeInfo.optJSONArray("symbols");
        if (symbols == null) return out;
        for (int i=0;i<symbols.length();i++){
            JSONObject s = symbols.getJSONObject(i);
            MarketBean mb = new MarketBean();
            String binance = s.optString("symbol", null);
            String bittrex = BinanceSymbolUtil.binanceToBittrex(binance);
            mb.setMarketName(bittrex);
            mb.setMarketCurrency(s.optString("baseAsset", null));
            mb.setBaseCurrency(s.optString("quoteAsset", null));
            mb.setMinTradeSize(0.0);
            mb.setIsActive("TRADING".equalsIgnoreCase(s.optString("status", "")));
            mb.setLogoUrl(null);
            out.add(mb);
        }
        return out;
    }

    // ---------- price + time -> MarketInfoBean
    public static MarketInfoBean toMarketInfoBean(JSONObject price, long serverTimeMs, String bittrexSymbol){
        MarketInfoBean info = new MarketInfoBean();
        info.setMarketName(bittrexSymbol);
        info.setLast(price.optDouble("price", 0.0));
        info.setTimeStamp(serverTimeMs / 1000.0);
        return info;
    }

    // ---------- Order -> OrderBean
    public static OrderBean toOrderBean(JSONObject ord, String bittrexSymbol){
        OrderBean o = new OrderBean();
        o.setId(String.valueOf(ord.optLong("orderId", ord.optLong("orderId", 0L))));
        o.setClientOrderId(ord.optString("clientOrderId", null));
        o.setMarketSymbol(bittrexSymbol);
        o.setDirection(ord.optString("side", null));
        o.setType(ord.optString("type", null));
        o.setTimeInForce(ord.optString("timeInForce", null));
        if (ord.has("origQty")) o.setQuantity(ord.optDouble("origQty", 0.0));
        if (ord.has("executedQty")) o.setFillQuantity(ord.optDouble("executedQty", 0.0));
        if (ord.has("price")) o.setLimit(ord.optDouble("price", 0.0));
        o.setStatus(ord.optString("status", null));
        long t = ord.optLong("time", 0L);
        long u = ord.optLong("updateTime", 0L);
        o.setCreatedAt(t == 0L ? null : iso(t));
        o.setUpdatedAt(u == 0L ? null : iso(u));
        return o;
    }
}
