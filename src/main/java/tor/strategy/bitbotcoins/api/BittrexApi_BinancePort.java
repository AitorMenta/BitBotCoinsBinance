package tor.strategy.bitbotcoins.api;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tor.strategy.bitbotcoins.bean.Balance;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.MarketInfoBean;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.bean.OrderBean;
import tor.strategy.bitbotcoins.bean.Summary;
import tor.strategy.bitbotcoins.bean.Summary_v1;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.User;
import tor.strategy.bitbotcoins.helper.ExchangePrecisionUtil;

/**
 * Adaptador de compatibilidad Bittrex -> Binance Spot.
 *
 * Mantiene los nombres de métodos que el resto del proyecto ya usa.
 */
public class BittrexApi_BinancePort {

    private final BinanceSignedClient binance;
    private final String baseUrl;

    public BittrexApi_BinancePort(String baseUrl) {
        this(null, null, baseUrl);
    }

    public BittrexApi_BinancePort(String apiKey, String secretKey, String baseUrl) {
        this.binance = new BinanceSignedClient(apiKey, secretKey, baseUrl);
        this.baseUrl = this.binance.getBaseUrl();
    }

    public static BittrexApi_BinancePort fromConfiguration(Configuration configuration) {
        if (configuration == null) {
            return new BittrexApi_BinancePort((String) null);
        }
        User user = configuration.getUser();
        String apiKey = user != null ? user.getApiKey() : null;
        String secretKey = user != null ? user.getApiKeySecret() : null;

        String preferredBaseUrl = configuration.isDemo()
                ? BinanceSignedClient.resolveDemoBaseUrl()
                : BinanceSignedClient.resolveBaseUrl(null);

        return new BittrexApi_BinancePort(apiKey, secretKey, preferredBaseUrl);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public BinanceSignedClient newClient() {
        return new BinanceSignedClient(binance.getApiKey(), binance.getSecretKey(), baseUrl);
    }

    private static String toBinanceSymbol(String bittrexMarket) {
        return BinanceSymbolUtil.bittrexToBinance(bittrexMarket);
    }

    private static String mapInterval(String candleInterval) {
        if (candleInterval == null) {
            return "1m";
        }
        switch (candleInterval) {
            case "MINUTE_1":
                return "1m";
            case "MINUTE_3":
                return "3m";
            case "MINUTE_5":
                return "5m";
            case "MINUTE_15":
                return "15m";
            case "MINUTE_30":
                return "30m";
            case "HOUR_1":
                return "1h";
            case "HOUR_2":
                return "2h";
            case "HOUR_4":
                return "4h";
            case "HOUR_6":
                return "6h";
            case "HOUR_8":
                return "8h";
            case "HOUR_12":
                return "12h";
            case "DAY_1":
                return "1d";
            case "DAY_3":
                return "3d";
            case "WEEK_1":
                return "1w";
            case "MONTH_1":
                return "1M";
            default:
                return candleInterval;
        }
    }

    private long getServerTimeMs() throws Exception {
        String time = binance.get("/api/v3/time", null);
        return new JSONObject(time).optLong("serverTime", System.currentTimeMillis());
    }

    public List<MarketBean> getMarket() throws IOException {
        try {
            String ex = binance.get("/api/v3/exchangeInfo", null);
            return BinanceDtoMapper.toMarketBeans(new JSONObject(ex));
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public List<Summary> getMarketInfo() throws IOException {
        try {
            String s = binance.get("/api/v3/ticker/24hr", null);
            JSONArray arr = new JSONArray(s);
            List<Summary> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t24 = arr.getJSONObject(i);
                String binanceSym = t24.optString("symbol", null);
                String bittrexSym = BinanceSymbolUtil.binanceToBittrex(binanceSym);
                out.add(BinanceDtoMapper.toSummary(t24, bittrexSym));
            }
            return out;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public OrderBean postOrderLimitAuto(String bittrexSymbol, String side, String quantity, String limitPrice, String clientOrderId) throws IOException {
        try {
            String symbol = toBinanceSymbol(bittrexSymbol);
            ExchangePrecisionUtil.SymbolRules rules = getSymbolRules(symbol);
            if (rules == null) {
                throw new IOException("No exchangeInfo rules for " + symbol);
            }

            String adjPrice = rules.adjustPrice(limitPrice);
            String adjQty = rules.adjustQty(quantity);
            rules.ensureMinNotional(adjQty, adjPrice);

            return postOrder(bittrexSymbol, side, "LIMIT", "GTC", adjQty, adjPrice, clientOrderId);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    /**
     * Valida una LIMIT sin enviarla al matching engine. Útil cuando el bot está en demo
     * pero quieres validar filtros, firma y permisos del endpoint.
     */
    public void testOrderLimitAuto(String bittrexSymbol, String side, String quantity, String limitPrice, String clientOrderId) throws IOException {
        try {
            String symbol = toBinanceSymbol(bittrexSymbol);
            ExchangePrecisionUtil.SymbolRules rules = getSymbolRules(symbol);
            if (rules == null) {
                throw new IOException("No exchangeInfo rules for " + symbol);
            }

            String adjPrice = rules.adjustPrice(limitPrice);
            String adjQty = rules.adjustQty(quantity);
            rules.ensureMinNotional(adjQty, adjPrice);

            Map<String, String> f = new LinkedHashMap<>();
            f.put("symbol", symbol);
            f.put("side", side);
            f.put("type", "LIMIT");
            f.put("timeInForce", "GTC");
            f.put("quantity", adjQty);
            f.put("price", adjPrice);
            if (clientOrderId != null && !clientOrderId.isBlank()) {
                f.put("newClientOrderId", clientOrderId);
            }

            String resp = binance.postSigned("/api/v3/order/test", f);
            if (resp != null && !resp.isBlank()) {
                JSONObject body = new JSONObject(resp);
                ensureNoExchangeError(body);
            }
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public OrderBean postOrderMarketAuto(String bittrexSymbol, String side, String quantity, String clientOrderId) throws IOException {
        try {
            String symbol = toBinanceSymbol(bittrexSymbol);
            ExchangePrecisionUtil.SymbolRules rules = getSymbolRules(symbol);
            if (rules == null) {
                throw new IOException("No exchangeInfo rules for " + symbol);
            }

            String adjQty = rules.adjustQty(quantity);
            return postOrder(bittrexSymbol, side, "MARKET", null, adjQty, null, clientOrderId);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public MarketSummaryBean getMarketSummary(String marketSymbol) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(marketSymbol));
            String s = binance.get("/api/v3/ticker/24hr", q);
            return BinanceDtoMapper.toMarketSummary(new JSONObject(s), marketSymbol);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public List<Candle> getMarketsCandels(String marketSymbol, String candleInterval, Integer limit) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(marketSymbol));
            q.put("interval", mapInterval(candleInterval));
            if (limit != null) {
                q.put("limit", String.valueOf(limit));
            }
            String s = binance.get("/api/v3/klines", q);
            JSONArray a = parseAsKlinesArray(s);
            return BinanceDtoMapper.toCandles(a);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private static JSONArray parseAsKlinesArray(String body) throws IOException {
        if (body == null) {
            throw new IOException("Empty HTTP body");
        }
        String trimmed = body.trim();
        if (trimmed.isEmpty()) {
            throw new IOException("Empty HTTP body");
        }

        if (trimmed.startsWith("[")) {
            try {
                JSONArray arr = new JSONArray(trimmed);
                if (arr.length() > 0 && !(arr.get(0) instanceof JSONArray)) {
                    throw new IOException("Unexpected array shape for klines");
                }
                return arr;
            } catch (Exception e) {
                throw new IOException("Malformed klines array", e);
            }
        }

        if (trimmed.startsWith("{")) {
            JSONObject obj = new JSONObject(trimmed);
            if (obj.has("code") && obj.has("msg")) {
                throw new IOException("Exchange error " + obj.opt("code") + ": " + obj.optString("msg"));
            }
            if (obj.has("data") && obj.get("data") instanceof JSONArray) {
                return obj.getJSONArray("data");
            }
            throw new IOException("Unexpected JSON object (no klines array)");
        }

        if (trimmed.startsWith("<")) {
            throw new IOException("HTML/Non-JSON response");
        }
        throw new IOException("Unknown response type");
    }

    public List<Candle> getMarketsCandelsRecent(String marketSymbol, String candleInterval, Integer limit) throws IOException {
        return getMarketsCandels(marketSymbol, candleInterval, limit == null ? 100 : limit);
    }

    public List<Balance> getAccountInfo() throws IOException {
        try {
            String accJson = binance.getSigned("/api/v3/account", new LinkedHashMap<>());
            long serverTime = getServerTimeMs();
            return BinanceDtoMapper.toBalances(new JSONObject(accJson), serverTime);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public Balance getBalanceByCurrencySymbol(String asset) throws IOException {
        try {
            List<Balance> all = getAccountInfo();
            for (Balance b : all) {
                if (b.getCurrencySymbol() != null && b.getCurrencySymbol().equalsIgnoreCase(asset)) {
                    return b;
                }
            }
            return null;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public List<OrderBean> getOrderOpen(String marketSymbolOrNull) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            if (marketSymbolOrNull != null && !marketSymbolOrNull.isBlank()) {
                q.put("symbol", toBinanceSymbol(marketSymbolOrNull));
            }
            String s = binance.getSigned("/api/v3/openOrders", q);
            JSONArray arr = new JSONArray(s);
            List<OrderBean> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String binanceSym = o.optString("symbol", null);
                String bittrexSym = BinanceSymbolUtil.binanceToBittrex(binanceSym);
                out.add(BinanceDtoMapper.toOrderBean(o, bittrexSym));
            }
            return out;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public List<OrderBean> getOrderClosed(String marketSymbol, Integer limit) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(marketSymbol));
            if (limit != null) {
                q.put("limit", String.valueOf(limit));
            }
            String s = binance.getSigned("/api/v3/allOrders", q);
            JSONArray arr = new JSONArray(s);
            List<OrderBean> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if ("FILLED".equalsIgnoreCase(o.optString("status"))) {
                    out.add(BinanceDtoMapper.toOrderBean(o, marketSymbol));
                }
            }
            return out;
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public OrderBean postOrder(String bittrexMarket, String side, String type,
                               String timeInForce, String quantity, String price, String newClientOrderId) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(bittrexMarket));
            q.put("side", side);
            q.put("type", type);
            if (timeInForce != null) {
                q.put("timeInForce", timeInForce);
            }
            if (quantity != null) {
                q.put("quantity", quantity);
            }
            if (price != null) {
                q.put("price", price);
            }
            if (newClientOrderId != null) {
                q.put("newClientOrderId", newClientOrderId);
            }
            q.put("newOrderRespType", "RESULT");
            String s = binance.postSigned("/api/v3/order", q);
            JSONObject body = new JSONObject(s);
            ensureNoExchangeError(body);
            return BinanceDtoMapper.toOrderBean(body, bittrexMarket);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public OrderBean BuyLimit(String bittrexMarket, String quantity, String price) throws IOException {
        return postOrder(bittrexMarket, "BUY", "LIMIT", "GTC", quantity, price, null);
    }

    public OrderBean SellLimit(String bittrexMarket, String quantity, String price) throws IOException {
        return postOrder(bittrexMarket, "SELL", "LIMIT", "GTC", quantity, price, null);
    }

    public boolean Cancel(String bittrexMarket, Long orderId, String origClientOrderId) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(bittrexMarket));
            if (orderId != null) {
                q.put("orderId", String.valueOf(orderId));
            }
            if (origClientOrderId != null) {
                q.put("origClientOrderId", origClientOrderId);
            }
            String s = binance.deleteSigned("/api/v3/order", q);
            JSONObject o = new JSONObject(s);
            return !o.has("code");
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public OrderBean getOrderById(String bittrexMarket, Long orderId, String origClientOrderId) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(bittrexMarket));
            if (orderId != null) {
                q.put("orderId", String.valueOf(orderId));
            }
            if (origClientOrderId != null) {
                q.put("origClientOrderId", origClientOrderId);
            }
            String s = binance.getSigned("/api/v3/order", q);
            return BinanceDtoMapper.toOrderBean(new JSONObject(s), bittrexMarket);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public MarketInfoBean getPriceInfo(String marketSymbol) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(marketSymbol));
            String price = binance.get("/api/v3/ticker/price", q);
            long serverTime = getServerTimeMs();
            return BinanceDtoMapper.toMarketInfoBean(new JSONObject(price), serverTime, marketSymbol);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    public Summary_v1 getSummary_v1(String marketSymbol) throws IOException {
        try {
            Map<String, String> q = new LinkedHashMap<>();
            q.put("symbol", toBinanceSymbol(marketSymbol));

            String s24 = binance.get("/api/v3/ticker/24hr", q);
            JSONObject summary = new JSONObject(s24);

            String bookTicker = binance.get("/api/v3/ticker/bookTicker", q);
            JSONObject book = new JSONObject(bookTicker);

            return BinanceDtoMapper.toSummaryV1(summary, book, marketSymbol);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private ExchangePrecisionUtil.SymbolRules getSymbolRules(String binanceSymbol) throws Exception {
        Map<String, String> q = new LinkedHashMap<>();
        q.put("symbol", binanceSymbol);
        String ex = binance.get("/api/v3/exchangeInfo", q);
        return ExchangePrecisionUtil.fromExchangeInfo(new JSONObject(ex), binanceSymbol);
    }

    private static void ensureNoExchangeError(JSONObject body) throws IOException {
        if (body.has("code") && !body.isNull("code") && body.has("msg")) {
            throw new IOException("Binance error " + body.opt("code") + ": " + body.optString("msg"));
        }
    }
}
