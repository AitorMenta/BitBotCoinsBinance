/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tor.strategy.bitbotcoins.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
/**
 *
 * @author Aitor
 */
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.Summary_v1;
import tor.strategy.bitbotcoins.helper.CandleDeserializer;

/**
 * Binance API (Spot) – pública y firmada, estilo “drop-in” Bittrex-like.
 *
 * Uso básico: BinanceApi api = new BinanceApi(API_KEY, SECRET,
 * "https://api.binance.com"); String price = api.getTickerPrice("BTC-ETH"); //
 * acepta símbolo Bittrex; convierte a ETHBTC
 *
 * Notas: - Todos los métodos devuelven String (JSON) para que cases con tus
 * beans o GSON. - Firmados: añaden timestamp y recvWindow por ti. - Maneja
 * encode robusto (sin '+' por espacios).
 */
public class BinanceApi {

	private final String apiKey;
	private final String secretKey;
	private final String baseUrl;
	private long defaultRecvWindowMs = 5000L;

	public BinanceApi(String apiKey, String secretKey, String baseUrl) {
		this.apiKey = apiKey;
		this.secretKey = secretKey;
		this.baseUrl = baseUrl != null && baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
	}

public static List<Candle> getHistoricalCandles_(String marketSymbol, String candleInterval, long startTime, long endTime) throws IOException {
        
        String symbol = marketSymbol.replace("-", "").toUpperCase();
        String interval = mapIntervalToBinance(candleInterval); 

        // Añadimos startTime, endTime y subimos el límite al máximo permitido (1000)
        String url = "https://api.binance.com/api/v3/klines?symbol=" + symbol 
                   + "&interval=" + interval 
                   + "&startTime=" + startTime 
                   + "&endTime=" + endTime 
                   + "&limit=1000";

        String jsonResponse = getResponse(url);

        if (jsonResponse != null && jsonResponse.startsWith("[")) {
            Gson gson = new GsonBuilder()
                .registerTypeAdapter(Candle.class, new CandleDeserializer())
                .create();

            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<Candle>>(){}.getType();
            return gson.fromJson(jsonResponse, listType);
        }

        return null;
    }
	
	public static List<MarketBean> getMarket_() throws IOException {

		// Endpoint de Binance que devuelve todos los mercados y sus reglas
		String url = "https://api.binance.com/api/v3/exchangeInfo";

		String response = getResponse(url);

		if (response != null && !response.isEmpty()) {

			// 1. Convertimos el texto gigante en un Objeto JSON
			JsonObject jsonObject = JsonParser.parseString(response).getAsJsonObject();

			// 2. Extraemos SOLAMENTE el array que se llama "symbols"
			if (jsonObject.has("symbols")) {
				JsonArray symbolsArray = jsonObject.getAsJsonArray("symbols");

				// 3. Convertimos ese array en nuestra lista usando GSON
				Type collectionType = new TypeToken<List<MarketBean>>() {
				}.getType();
				Gson gson = new Gson();

				return gson.fromJson(symbolsArray, collectionType);
			}
		}

		return null;
	}

	public static List<Candle> getCandleSummary_(String marketSymbol, String candleInterval) throws IOException {

		// 1. Adaptar el símbolo (ej: BTC-USDT -> BTCUSDT)
		String symbol = marketSymbol.replace("-", "").toUpperCase();

		// 2. ¡NUEVO!: Traducir el intervalo ("/day_1" -> "1d")
		String interval = mapIntervalToBinance(candleInterval);

		// 3. Armar la URL de Binance
		String url = "https://api.binance.com/api/v3/klines?symbol=" + symbol + "&interval=" + interval + "&limit=100";

		String jsonResponse = getResponse(url);

		if (jsonResponse != null && jsonResponse.startsWith("[")) {
			Gson gson = new GsonBuilder().registerTypeAdapter(Candle.class, new CandleDeserializer()).create();

			Type listType = new TypeToken<List<Candle>>() {
			}.getType();
			return gson.fromJson(jsonResponse, listType);
		}

		return null;
	}

	public static Summary_v1 getMarketSummary_(String marketSymbol) {
		// 1. Adaptar el símbolo al formato de Binance (ej: BTCUSDT)
		String symbol = marketSymbol.replace("-", "").toUpperCase();

		// 2. Endpoint de Binance para el resumen de 24h (24hr Ticker)
		String urlEndpoint = "https://api.binance.com/api/v3/ticker/24hr?symbol=" + symbol;

		try {
			URL url = new URL(urlEndpoint);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Content-Type", "application/json");

			if (conn.getResponseCode() != 200) {
				return null; // O manejar el error según tu lógica
			}

			// 3. Leer la respuesta
			BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = br.readLine()) != null) {
				sb.append(line);
			}
			br.close();

			// 4. Usar GSON para convertir el JSON a tu objeto Summary
			Gson gson = new Gson();
			return gson.fromJson(sb.toString(), Summary_v1.class);

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public static boolean isAvailable_(String marketSymbol) {
		if (marketSymbol == null || marketSymbol.isEmpty())
			return false;

		String cleanSymbol = marketSymbol.replace("-", "").replace("_", "").toUpperCase();
		String url = "https://api.binance.com/api/v3/exchangeInfo?symbol=" + cleanSymbol;

		try {
			String response = getResponse(url);
			// Si la respuesta contiene el símbolo, es que existe
			return response != null && response.contains("\"symbol\":\"" + cleanSymbol + "\"");
		} catch (IOException e) {
			// Si Binance devuelve 400 (símbolo no existe), salta aquí
			return false;
		}
	}

	/**
	 * Método auxiliar para realizar la petición GET
	 */
	private static String getResponse(String urlString) throws IOException {
		StringBuilder result = new StringBuilder();
		URL url = new URL(urlString);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("GET");
		conn.setRequestProperty("User-Agent", "Mozilla/5.0");

		int responseCode = conn.getResponseCode();

		// ¡NUEVO!: Si hay error 400+, leemos el flujo de error de Binance
		if (responseCode >= 400) {
			StringBuilder errorResult = new StringBuilder();
			try (BufferedReader err = new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {
				String line;
				while ((line = err.readLine()) != null) {
					errorResult.append(line);
				}
			}
			// Esto imprimirá exactamente de qué se queja Binance (ej: "Invalid interval")
			throw new IOException("Error HTTP " + responseCode + " - Binance dice: " + errorResult.toString()
					+ " | URL: " + urlString);
		}

		try (BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
			String line;
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}
		}
		return result.toString();
	}

	// =============== Conversión de símbolos ===============
	/**
	 * Convierte "BTC-ETH" (Bittrex) => "ETHBTC" (Binance)
	 */
	public static String bittrexToBinanceSymbol(String bittrex) {
		if (bittrex == null) {
			return null;
		}
		String s = bittrex.trim().replace(" ", "");
		// Formato esperado: BASE-QUOTE en Bittrex (p.ej. BTC-ETH)
		// Binance usa QUOTEBASE (ETHBTC)
		if (!s.contains("-")) {
			return s.toUpperCase();
		}
		String[] parts = s.split("-");
		if (parts.length != 2) {
			return s.toUpperCase();
		}
		String base = parts[0].toUpperCase();
		String quote = parts[1].toUpperCase();
		// En Bittrex BTC-ETH significa "ETH priced in BTC" -> Binance: ETHBTC
		return quote + base;
	}

	/**
	 * Convierte "ETHBTC" (Binance) => "BTC-ETH" (Bittrex-like)
	 */
	public static String binanceToBittrexSymbol(String binance) {
		if (binance == null) {
			return null;
		}
		String s = binance.trim().toUpperCase();
		// Heurística simple para los pares más comunes (BTC, USDT, BUSD, USDC, ETH,
		// TUSD, FDUSD, EUR, TRY, etc.)
		// Si necesitas algo más exacto, parsea exchangeInfo y detecta quoteAssets
		// válidos.
		String[] commonQuotes = { "BTC", "ETH", "USDT", "BUSD", "USDC", "TUSD", "FDUSD", "DAI", "EUR", "TRY", "BNB" };
		for (String q : commonQuotes) {
			if (s.endsWith(q) && s.length() > q.length()) {
				String base = s.substring(s.length() - q.length());
				String asset = s.substring(0, s.length() - q.length());
				return base + "-" + asset;
			}
		}
		return s; // fallback
	}

	// =============== Públicos ===============
	public String ping() throws Exception {
		return publicGET("/api/v3/ping", null);
	}

	public String getServerTime() throws Exception {
		return publicGET("/api/v3/time", null);
	}

	public String getExchangeInfo() throws Exception {
		return publicGET("/api/v3/exchangeInfo", null);
	}

	/**
	 * Ticker/price para un símbolo. Acepta "BTC-ETH" o "ETHBTC".
	 */
	public String getTickerPrice(String symbol) throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = new LinkedHashMap<>();
		q.put("symbol", sym);
		return publicGET("/api/v3/ticker/price", q);
	}

	/**
	 * Order book (depth). limit ∈ {5,10,20,50,100,500,1000,5000}
	 */
	public String getOrderBook(String symbol, Integer limit) throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = new LinkedHashMap<>();
		q.put("symbol", sym);
		if (limit != null) {
			q.put("limit", String.valueOf(limit));
		}
		return publicGET("/api/v3/depth", q);
	}

	/**
	 * Klines (velas). interval: 1m,3m,5m,15m,30m,1h,2h,4h,6h,8h,12h,1d,3d,1w,1M
	 * startTime/endTime en ms; limit hasta 1000.
	 */
	public String getKlines(String symbol, String interval, Long startTime, Long endTime, Integer limit)
			throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = new LinkedHashMap<>();
		q.put("symbol", sym);
		q.put("interval", interval);
		if (startTime != null) {
			q.put("startTime", String.valueOf(startTime));
		}
		if (endTime != null) {
			q.put("endTime", String.valueOf(endTime));
		}
		if (limit != null) {
			q.put("limit", String.valueOf(limit));
		}
		return publicGET("/api/v3/klines", q);
	}

	// =============== Firmados (Spot) ===============
	/**
	 * Información de cuenta (incluye balances)
	 */
	public String getAccountInfo() throws Exception {
		Map<String, String> q = baseSignedParams();
		return signedGET("/api/v3/account", q);
	}

	/**
	 * Atajo para balances desde account
	 */
	public String getBalances() throws Exception {
		return getAccountInfo(); // idéntico endpoint (parsea balances[] en tu capa)
	}

	/**
	 * Crear orden. side: BUY | SELL type: LIMIT | MARKET | STOP_LOSS_LIMIT |
	 * TAKE_PROFIT_LIMIT | etc. timeInForce (requerido para LIMIT): GTC | IOC | FOK
	 * quantity, price como String para evitar problemas de formato/locale.
	 */
	public String newOrder(String symbol, String side, String type, String timeInForce, String quantity, String price,
			String newClientOrderId) throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = baseSignedParams();
		q.put("symbol", sym);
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
		return signedPOST("/api/v3/order", q);
	}

	/**
	 * Consultar orden por orderId o origClientOrderId
	 */
	public String getOrder(String symbol, Long orderId, String origClientOrderId) throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = baseSignedParams();
		q.put("symbol", sym);
		if (orderId != null) {
			q.put("orderId", String.valueOf(orderId));
		}
		if (origClientOrderId != null) {
			q.put("origClientOrderId", origClientOrderId);
		}
		return signedGET("/api/v3/order", q);
	}

	/**
	 * Cancelar orden por orderId u origClientOrderId
	 */
	public String cancelOrder(String symbol, Long orderId, String origClientOrderId) throws Exception {
		String sym = normalizeSymbol(symbol);
		Map<String, String> q = baseSignedParams();
		q.put("symbol", sym);
		if (orderId != null) {
			q.put("orderId", String.valueOf(orderId));
		}
		if (origClientOrderId != null) {
			q.put("origClientOrderId", origClientOrderId);
		}
		return signedDELETE("/api/v3/order", q);
	}

	/**
	 * Órdenes abiertas (opcionalmente por símbolo)
	 */
	public String getOpenOrders(String symbol) throws Exception {
		Map<String, String> q = baseSignedParams();
		if (symbol != null && !symbol.isBlank()) {
			q.put("symbol", normalizeSymbol(symbol));
		}
		return signedGET("/api/v3/openOrders", q);
	}

	// =============== Internos HTTP ===============
	private String publicGET(String path, Map<String, String> query) throws Exception {
		String qs = buildQuery(query);
		String url = baseUrl + path + (qs.isEmpty() ? "" : ("?" + qs));
		HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
		con.setRequestMethod("GET");
		con.setConnectTimeout(15000);
		con.setReadTimeout(20000);
		return readResponse(con);
	}

	private String signedGET(String path, Map<String, String> query) throws Exception {
		attachTimestamp(query);
		String qs = buildQuery(query);
		String sig = hmacSha256Hex(qs, secretKey);
		String url = baseUrl + path + "?" + qs + "&signature=" + sig;
		HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
		con.setRequestMethod("GET");
		con.setRequestProperty("X-MBX-APIKEY", apiKey);
		con.setConnectTimeout(15000);
		con.setReadTimeout(30000);
		return readResponse(con);
	}

	private String signedPOST(String path, Map<String, String> form) throws Exception {
		attachTimestamp(form);
		String body = buildQuery(form);
		String sig = hmacSha256Hex(body, secretKey);
		String url = baseUrl + path + "?signature=" + sig;
		HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
		con.setRequestMethod("POST");
		con.setRequestProperty("X-MBX-APIKEY", apiKey);
		con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
		con.setDoOutput(true);
		try (OutputStream os = con.getOutputStream()) {
			os.write(body.getBytes(StandardCharsets.UTF_8));
		}
		return readResponse(con);
	}

	private String signedDELETE(String path, Map<String, String> query) throws Exception {
		attachTimestamp(query);
		String qs = buildQuery(query);
		String sig = hmacSha256Hex(qs, secretKey);
		String url = baseUrl + path + "?" + qs + "&signature=" + sig;
		HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
		con.setRequestMethod("DELETE");
		con.setRequestProperty("X-MBX-APIKEY", apiKey);
		con.setConnectTimeout(15000);
		con.setReadTimeout(30000);
		return readResponse(con);
	}

	private static String readResponse(HttpURLConnection con) throws Exception {
		int code = con.getResponseCode();
		BufferedReader br = new BufferedReader(new InputStreamReader(
				(code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream(), StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder();
		for (String line; (line = br.readLine()) != null;) {
			sb.append(line);
		}
		br.close();
		return sb.toString();
	}

	// =============== Firma y helpers ===============
	private Map<String, String> baseSignedParams() {
		Map<String, String> q = new LinkedHashMap<>();
		q.put("recvWindow", String.valueOf(defaultRecvWindowMs));
		return q;
	}

	private void attachTimestamp(Map<String, String> q) {
		if (q == null) {
			return;
		}
		q.put("timestamp", String.valueOf(System.currentTimeMillis()));
		if (!q.containsKey("recvWindow")) {
			q.put("recvWindow", String.valueOf(defaultRecvWindowMs));
		}
	}

	/**
	 * Construye query en orden de inserción; encode robusto (sin '+').
	 */
	public static String buildQuery(Map<String, String> params) throws Exception {
		if (params == null || params.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		boolean first = true;
		for (Map.Entry<String, String> e : params.entrySet()) {
			if (!first) {
				sb.append('&');
			}
			first = false;
			sb.append(urlEncode(e.getKey())).append('=').append(urlEncode(Objects.toString(e.getValue(), "")));
		}
		return sb.toString();
	}

	/**
	 * URLEncoder estándar pero sustituyendo '+' por "%20" para espacios
	 */
	public static String urlEncode(String s) throws Exception {
		String enc = URLEncoder.encode(s, StandardCharsets.UTF_8.name());
		// Binance acepta %20 sin problemas; evita errores en algunas lib/servidores
		return enc.replace("+", "%20");
	}

	private static String hmacSha256Hex(String data, String key) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
		return bytesToHex(raw);
	}

	private static String bytesToHex(byte[] bytes) {
		final char[] HEX = "0123456789abcdef".toCharArray();
		char[] out = new char[bytes.length * 2];
		for (int i = 0, j = 0; i < bytes.length; i++) {
			int v = bytes[i] & 0xFF;
			out[j++] = HEX[v >>> 4];
			out[j++] = HEX[v & 0x0F];
		}
		return new String(out);
	}

	private String normalizeSymbol(String symbol) {
		if (symbol == null) {
			return null;
		}
		String s = symbol.trim().toUpperCase();
		// Si viene en formato Bittrex "BTC-ETH", conviértelo
		if (s.contains("-")) {
			return bittrexToBinanceSymbol(s);
		}
		return s;
	}

	// Opcional: ajustar recvWindow
	public void setDefaultRecvWindowMs(long ms) {
		this.defaultRecvWindowMs = ms;
	}

	// Utilidad extra: SHA-512 (si migras lógica de hashing de Bittrex v1/v3 u otras
	// firmas internas)
	public static String sha512Hex(String text) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-512");
		byte[] dig = md.digest(text.getBytes(StandardCharsets.UTF_8));
		return bytesToHex(dig);
	}

	/**
	 * Traduce los intervalos antiguos de Bittrex/Personalizados al formato estricto
	 * de Binance
	 */
	private static String mapIntervalToBinance(String oldInterval) {
		if (oldInterval == null)
			return "1d";

		// Quitamos la barra "/" si viene incluida y lo pasamos a minúsculas
		String cleanInterval = oldInterval.replace("/", "").toLowerCase();

		switch (cleanInterval) {
		case "day_1":
		case "day":
		case "oneday":
			return "1d";
		case "hour_1":
		case "hour":
		case "onehour":
			return "1h";
		case "min_30":
		case "thirtymin":
			return "30m";
		case "min_15":
			return "15m";
		case "min_5":
		case "fivemin":
			return "5m";
		case "min_1":
		case "onemin":
			return "1m";
		default:
			// Si ya viene en formato correcto (ej: "1h", "1d"), lo dejamos igual
			return cleanInterval;
		}
	}
}
