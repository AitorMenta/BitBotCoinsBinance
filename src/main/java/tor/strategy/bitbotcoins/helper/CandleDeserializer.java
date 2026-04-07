package tor.strategy.bitbotcoins.helper;

import java.lang.reflect.Type;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import tor.strategy.bitbotcoins.bean.Candle;

public class CandleDeserializer implements JsonDeserializer<Candle> {
    @Override
    public Candle deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonArray array = json.getAsJsonArray();
        Candle candle = new Candle();
        
        // Mapeo según la documentación oficial de Binance:
        candle.setStartsAt(array.get(0).getAsString());       // Open time
        candle.setOpen(array.get(1).getAsDouble());           // Open
        candle.setHigh(array.get(2).getAsDouble());           // High
        candle.setLow(array.get(3).getAsDouble());            // Low
        candle.setClose(array.get(4).getAsDouble());          // Close
        candle.setVolume(array.get(5).getAsDouble());         // Volume (Base)
        candle.setBaseVolume(array.get(7).getAsDouble());     // Quote asset volume
        
        return candle;
    }
}
