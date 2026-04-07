
package tor.strategy.bitbotcoins.helper;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Ajusta quantity/price a las reglas de Binance (tickSize/stepSize, rangos y minNotional).
 * Uso:
 *   JSONObject ex = new JSONObject(http.get("/api/v3/exchangeInfo?symbol=BTCUSDT", null));
 *   ExchangePrecisionUtil.SymbolRules r = ExchangePrecisionUtil.fromExchangeInfo(ex, "BTCUSDT");
 *   String qty = r.adjustQty("0.0100001");   // -> "0.01"
 *   String prc = r.adjustPrice("60000.123"); // -> "60000.12" (si tickSize=0.01)
 */
public final class ExchangePrecisionUtil {

    private ExchangePrecisionUtil(){}

    public static class SymbolRules {
        public final String symbol;
        public final BigDecimal minPrice;
        public final BigDecimal maxPrice;
        public final BigDecimal tickSize;

        public final BigDecimal minQty;
        public final BigDecimal maxQty;
        public final BigDecimal stepSize;

        public final BigDecimal minNotional;

        // MARKET_LOT_SIZE (para órdenes market en algunos símbolos)
        public final BigDecimal marketMinQty;
        public final BigDecimal marketMaxQty;
        public final BigDecimal marketStepSize;

        SymbolRules(String symbol,
                    BigDecimal minPrice, BigDecimal maxPrice, BigDecimal tickSize,
                    BigDecimal minQty, BigDecimal maxQty, BigDecimal stepSize,
                    BigDecimal minNotional,
                    BigDecimal marketMinQty, BigDecimal marketMaxQty, BigDecimal marketStepSize) {
            this.symbol = symbol;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.tickSize = tickSize;
            this.minQty = minQty;
            this.maxQty = maxQty;
            this.stepSize = stepSize;
            this.minNotional = minNotional;
            this.marketMinQty = marketMinQty;
            this.marketMaxQty = marketMaxQty;
            this.marketStepSize = marketStepSize;
        }

        public String adjustPrice(String price){
            if (price == null) return null;
            BigDecimal p = new BigDecimal(price);
            if (tickSize != null && tickSize.compareTo(BigDecimal.ZERO) > 0) {
                p = quantizeDown(p, tickSize);
            }
            p = clamp(p, minPrice, maxPrice);
            return stripZeros(p);
        }

        /** Para MARKET usa MARKET_LOT_SIZE si existe, si no usa LOT_SIZE */
        public String adjustQty(String qty){
            if (qty == null) return null;
            BigDecimal q = new BigDecimal(qty);
            BigDecimal step = (marketStepSize != null && marketStepSize.compareTo(BigDecimal.ZERO) > 0) ? marketStepSize : stepSize;
            BigDecimal min = (marketMinQty != null && marketMinQty.compareTo(BigDecimal.ZERO) > 0) ? marketMinQty : minQty;
            BigDecimal max = (marketMaxQty != null && marketMaxQty.compareTo(BigDecimal.ZERO) > 0) ? marketMaxQty : maxQty;

            if (step != null && step.compareTo(BigDecimal.ZERO) > 0) {
                q = quantizeDown(q, step);
            }
            q = clamp(q, min, max);
            return stripZeros(q);
        }

        /** Valida minNotional si pasas un price representativo */
        public void ensureMinNotional(String qty, String price){
            if (minNotional == null) return;
            if (qty == null || price == null) return;
            BigDecimal q = new BigDecimal(qty);
            BigDecimal p = new BigDecimal(price);
            BigDecimal notional = q.multiply(p);
            if (notional.compareTo(minNotional) < 0) {
                throw new IllegalArgumentException("Notional " + notional + " < minNotional " + minNotional + " for " + symbol);
            }
        }

        private static BigDecimal quantizeDown(BigDecimal value, BigDecimal step){
            int scale = Math.max(value.scale(), step.scale());
            if (step.compareTo(BigDecimal.ZERO) == 0) return value;
            BigDecimal times = value.divide(step, 20, RoundingMode.DOWN);
            BigDecimal floored = times.setScale(0, RoundingMode.DOWN).multiply(step);
            return floored.stripTrailingZeros();
        }

        private static BigDecimal clamp(BigDecimal v, BigDecimal min, BigDecimal max){
            if (min != null && v.compareTo(min) < 0) v = min;
            if (max != null && max.compareTo(BigDecimal.ZERO) > 0 && v.compareTo(max) > 0) v = max;
            return v;
        }

        private static String stripZeros(BigDecimal v){
            v = v.stripTrailingZeros();
            return v.toPlainString();
        }
    }

    public static SymbolRules fromExchangeInfo(JSONObject exchangeInfo, String symbol){
        JSONArray symbols = exchangeInfo.optJSONArray("symbols");
        if (symbols == null) {
            // también permitido que exchangeInfo sea directamente un objeto "symbol"
            JSONObject one = exchangeInfo.optJSONObject("symbols") != null ? null : exchangeInfo;
            if (one != null && symbol.equalsIgnoreCase(one.optString("symbol", ""))){
                return parseSymbol(one);
            }
            return null;
        }
        for (int i=0;i<symbols.length();i++){
            JSONObject s = symbols.getJSONObject(i);
            if (symbol.equalsIgnoreCase(s.optString("symbol", ""))){
                return parseSymbol(s);
            }
        }
        return null;
    }

    private static SymbolRules parseSymbol(JSONObject s){
        String symbol = s.optString("symbol", null);
        BigDecimal minPrice=null,maxPrice=null,tickSize=null,minQty=null,maxQty=null,stepSize=null,minNotional=null;
        BigDecimal mMinQty=null,mMaxQty=null,mStepSize=null;

        JSONArray filters = s.optJSONArray("filters");
        if (filters != null){
            for (int i=0;i<filters.length();i++){
                JSONObject f = filters.getJSONObject(i);
                String type = f.optString("filterType", "");
                switch (type){
                    case "PRICE_FILTER":
                        minPrice = bd(f.optString("minPrice", "0"));
                        maxPrice = bd(f.optString("maxPrice", "0"));
                        tickSize = bd(f.optString("tickSize", "0"));
                        break;
                    case "LOT_SIZE":
                        minQty = bd(f.optString("minQty", "0"));
                        maxQty = bd(f.optString("maxQty", "0"));
                        stepSize = bd(f.optString("stepSize", "0"));
                        break;
                    case "MARKET_LOT_SIZE":
                        mMinQty = bd(f.optString("minQty", "0"));
                        mMaxQty = bd(f.optString("maxQty", "0"));
                        mStepSize = bd(f.optString("stepSize", "0"));
                        break;
                    case "NOTIONAL":
                    case "MIN_NOTIONAL":
                        minNotional = bd(f.optString("minNotional", "0"));
                        break;
                    default:
                        break;
                }
            }
        }
        return new SymbolRules(symbol, minPrice, maxPrice, tickSize, minQty, maxQty, stepSize, minNotional, mMinQty, mMaxQty, mStepSize);
    }

    private static BigDecimal bd(String s){
        try {
            BigDecimal b = new BigDecimal(s);
            if (b.compareTo(BigDecimal.ZERO) == 0) return null; // tratamos 0 como "no aplica" para rangos
            return b;
        } catch (Exception ex){
            return null;
        }
    }
}
