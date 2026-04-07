package tor.strategy.bitbotcoins.api;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import tor.strategy.bitbotcoins.entity.Configuration;
// IMPORTANTE: Asegúrate de importar tus beans (UuidResponse, Ping, etc.)
// import tor.strategy.bitbotcoins.bean.UuidResponse;

public class BinanceApiV2 {

    // URL base de Binance
    private static final String BINANCE_BASE_URL = "https://api.binance.com";

    /**
     * PING: Comprueba si la API de Binance está online.
     */
    public static boolean ping() {
        String uri = BINANCE_BASE_URL + "/api/v3/ping";
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(uri, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * COMPRA LÍMITE (Spot)
     */
    public static Object BuyLimit(Configuration configuration, String symbol, double quantity, double price)
            throws Exception {
        return createOrder(configuration, symbol, "BUY", quantity, price);
    }

    /**
     * VENTA LÍMITE (Spot)
     */
    public static Object SellLimit(Configuration configuration, String symbol, double quantity, double price, boolean isDemo)
            throws Exception {
        if (!isDemo) {
            return createOrder(configuration, symbol, "SELL", quantity, price);
        }
        throw new Exception("Modo Demo activado, orden no enviada.");
    }

    /**
     * MÉTODO CENTRAL PARA CREAR ÓRDENES EN BINANCE
     */
    private static Object createOrder(Configuration configuration, String symbol, String side, double quantity, double price)
            throws Exception {
        
        String endpoint = "/api/v3/order";
        long timestamp = System.currentTimeMillis();

        // 1. Preparamos los parámetros de la orden (Query String)
        // Binance requiere type=LIMIT, timeInForce=GTC para órdenes límite
        String queryString = String.format("symbol=%s&side=%s&type=LIMIT&timeInForce=GTC&quantity=%s&price=%s&timestamp=%d",
                symbol, side, String.valueOf(quantity), String.valueOf(price), timestamp);

        // 2. Firmamos los parámetros con HMAC SHA-256
        String signature = Crypto_HmacSHA256(queryString, configuration.getUser().getApiKeySecret());

        // 3. Montamos la URL final añadiendo la firma
        String finalUrl = BINANCE_BASE_URL + endpoint + "?" + queryString + "&signature=" + signature;

        // 4. Preparamos el Header con la API Key
        HttpEntity<String> httpEntity = getBinanceHttpHeader(configuration.getUser().getApiKey());

        RestTemplate restTemplate = new RestTemplate();
        initHttpMessageConverter(restTemplate);

        // 5. Enviamos la orden por POST
        ResponseEntity<String> response = restTemplate.exchange(
                new URL(finalUrl).toString(),
                HttpMethod.POST,
                httpEntity,
                String.class // Aquí puedes cambiar String.class por tu UuidResponse.class una vez adaptado el JSON
        );

        // Retorna el JSON de Binance. 
        // TODO: Adaptar con Gson a la clase que corresponda
        return response.getBody(); 
    }

    /**
     * CANCELAR ORDEN EN BINANCE
     */
    public static String Cancel(Configuration configuration, String symbol, String orderId) throws Exception {
        String endpoint = "/api/v3/order";
        long timestamp = System.currentTimeMillis();

        String queryString = "symbol=" + symbol + "&orderId=" + orderId + "&timestamp=" + timestamp;
        String signature = Crypto_HmacSHA256(queryString, configuration.getUser().getApiKeySecret());

        String finalUrl = BINANCE_BASE_URL + endpoint + "?" + queryString + "&signature=" + signature;

        HttpEntity<String> httpEntity = getBinanceHttpHeader(configuration.getUser().getApiKey());
        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<String> response = restTemplate.exchange(
                new URL(finalUrl).toString(),
                HttpMethod.DELETE,
                httpEntity,
                String.class
        );

        return response.getBody();
    }

    /**
     * CREACIÓN DEL HEADER DE BINANCE (Solo requiere X-MBX-APIKEY)
     */
    private static HttpEntity<String> getBinanceHttpHeader(String apiKey) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("X-MBX-APIKEY", apiKey);
        
        List<MediaType> media = new ArrayList<>();
        media.add(MediaType.APPLICATION_JSON);
        httpHeaders.setAccept(media);
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        return new HttpEntity<>(httpHeaders);
    }

    private static void initHttpMessageConverter(RestTemplate restTemplate) {
        List<HttpMessageConverter<?>> messageConverters = new ArrayList<>();
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));
        messageConverters.add(converter);
        restTemplate.setMessageConverters(messageConverters);
    }

    /**
     * NUEVO ALGORITMO DE FIRMA: HMAC SHA-256 (Binance no usa SHA-512)
     */
    private static String Crypto_HmacSHA256(String data, String secret)
            throws NoSuchAlgorithmException, InvalidKeyException {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        sha256_HMAC.init(secret_key);

        byte[] bytes = sha256_HMAC.doFinal(data.getBytes());
        return bytesToHex(bytes);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}