package tor.strategy.bitbotcoins.bean;

import lombok.Getter;
import lombok.Setter;
import com.google.gson.annotations.SerializedName;

/**
 *
 * @author aitor.alcañiz
 */
@Getter
@Setter
public class Summary_v1 {

    @SerializedName("symbol")
    private String MarketName;

    @SerializedName("highPrice")
    private double High;

    @SerializedName("lowPrice")
    private double Low;

    @SerializedName("volume")
    private double Volume;

    @SerializedName("lastPrice")
    private double Last;

    @SerializedName("quoteVolume")
    private double BaseVolume;

    @SerializedName("closeTime") // Binance devuelve un long (timestamp)
    private String TimeStamp;

    @SerializedName("bidPrice")
    private double Bid;

    @SerializedName("askPrice")
    private double Ask;

    // Estos campos NO existen en el resumen de 24h de Binance
    private int OpenBuyOrders; 
    private int OpenSellOrders;

    @SerializedName("prevClosePrice")
    private double PrevDay;

    private String Created;
    private String DisplayMarketName;
    
    // Getters y Setters...
}
