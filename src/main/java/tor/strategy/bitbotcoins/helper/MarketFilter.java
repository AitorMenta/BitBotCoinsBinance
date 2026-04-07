package tor.strategy.bitbotcoins.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import tor.strategy.bitbotcoins.entity.Market;

public class MarketFilter {

	/**
     * Filtra una lista de entidades Market y devuelve solo las que contienen "BTC"
     */
    public static List<Market> filterBtcMarkets(List<Market> allMarkets) {
        
        // Seguridad por si la lista llega nula o vacía
        if (allMarkets == null || allMarkets.isEmpty()) {
            return new ArrayList<>();
        }

        // Filtramos usando Java Streams
        return allMarkets.stream()
                .filter(market -> market.getMarketName() != null && 
                                  market.getMarketName().toUpperCase().contains("BTC")&& market.isActive())
                .collect(Collectors.toList());
    }
}
