package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tor.strategy.bitbotcoins.entity.Market;

/**
 *
 * @author aitor.alcañiz
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MarketBean implements Serializable {

    private static final long serialVersionUID = 134L;

    @SerializedName("symbol")
    private String MarketName; // Ej: BTCUSDT

    @SerializedName("baseAsset")
    private String MarketCurrency; // Ej: BTC

    @SerializedName("quoteAsset")
    private String BaseCurrency; // Ej: USDT

    // Binance devuelve "TRADING", "BREAK", etc., en lugar de un booleano true/false
    @SerializedName("status")
    private String status; 

    // Estos campos no vienen directamente en la respuesta base de Binance
    private double MinTradeSize; 
    private String LogoUrl;

    // Mantenemos este método para que no se rompa el resto de tu código
    // Si el status es "TRADING", devolverá true, igual que hacía Bittrex
    public boolean getIsActive() {
        return "TRADING".equals(this.status);
    }
    
    public void setIsActive(boolean isActive) {
        if(isActive) {
            this.status = "TRADING";
        } else {
            this.status = "BREAK";
        }
    }

    /**
	 * Convierte este objeto MarketBean en una entidad Market para guardar en BBDD.
	 */
	public Market toMarket() {
		return new Market(
				this.MarketName,
				this.MarketCurrency,
				this.BaseCurrency,
				this.MinTradeSize,
				this.getIsActive(), // Transforma "TRADING" a true automáticamente
				this.LogoUrl
		);
	}
}
