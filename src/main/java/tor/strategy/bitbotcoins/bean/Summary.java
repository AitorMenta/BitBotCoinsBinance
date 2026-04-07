package tor.strategy.bitbotcoins.bean;

import com.google.gson.annotations.SerializedName;

import lombok.Getter;
import lombok.Setter;

/**
 *
 * @author aitor.alcañiz
 */
@Getter
@Setter

public class Summary {

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("highPrice")
    private double high;

    @SerializedName("lowPrice")
    private double low;

    @SerializedName("volume") // Volumen en la moneda base (ej. BTC)
    private double volume;

    @SerializedName("quoteVolume") // Volumen en la moneda de cotización (ej. USDT)
    private double baseVolume;

    @SerializedName("lastPrice") // Binance no tiene 'quoteVolume' y 'baseVolume' igual que Bittrex
    private double quoteVolume; // Ojo: Revisa si aquí quieres guardar el último precio o el volumen

    @SerializedName("priceChangePercent")
    private double percentChange;

    @SerializedName("closeTime") // Binance devuelve un long, GSON lo pasará a String
    private String updatedAt;
}
