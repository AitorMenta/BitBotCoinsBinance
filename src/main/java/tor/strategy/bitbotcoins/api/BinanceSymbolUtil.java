
package tor.strategy.bitbotcoins.api;

public final class BinanceSymbolUtil {
    private BinanceSymbolUtil(){}

    /** Bittrex "BASE-QUOTE" -> Binance "QUOTEBASE" */
    public static String bittrexToBinance(String bittrex){
        if (bittrex == null) return null;
        String s = bittrex.trim().replace(" ", "").toUpperCase();
        if (!s.contains("-")) return s;
        String[] p = s.split("-");
        if (p.length != 2) return s;
        String base = p[0];
        String quote = p[1];
        return quote + base;
    }

    /** Binance "QUOTEBASE" -> Bittrex "BASE-QUOTE" (heurística de quotes comunes) */
    public static String binanceToBittrex(String binance){
        if (binance == null) return null;
        String s = binance.trim().toUpperCase();
        String[] quotes = {"USDT","USDC","FDUSD","TUSD","BUSD","BTC","ETH","BNB","EUR","TRY","DAI"};
        for (String q : quotes){
            if (s.endsWith(q) && s.length() > q.length()){
                String base = s.substring(s.length()-q.length());
                String asset = s.substring(0, s.length()-q.length());
                return base + "-" + asset;
            }
        }
        return s;
    }
}
