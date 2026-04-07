package tor.strategy.bitbotcoins.api;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import tor.strategy.bitbotcoins.helper.AppConstants;

/**
 * Cliente mínimo para Binance Spot REST.
 *
 * Soporta tres entornos resueltos por propiedad/env:
 * - live
 * - testnet
 * - demo
 *
 * Prioridad de configuración:
 * 1) argumentos explícitos del constructor
 * 2) -Dbitbotcoins.binance.*
 * 3) variables de entorno BINANCE_*
 * 4) compat legacy en AppConstants
 */
public class BinanceSignedClient {

    public static final String LIVE_BASE_URL = "https://api.binance.com";
    public static final String TESTNET_BASE_URL = "https://testnet.binance.vision";
    public static final String DEMO_BASE_URL = "https://demo-api.binance.com";

    private static final String PROP_BASE_URL = "bitbotcoins.binance.base-url";
    private static final String PROP_MODE = "bitbotcoins.binance.mode";
    private static final String PROP_API_KEY = "bitbotcoins.binance.api-key";
    private static final String PROP_SECRET_KEY = "bitbotcoins.binance.secret-key";
    private static final String PROP_VALIDATE_DEMO = "bitbotcoins.binance.demo.validate-orders";

    private final String apiKey;
    private final String secretKey;
    private final String baseUrl;
    private long defaultRecvWindowMs = 5000L;

    public BinanceSignedClient(String baseUrl) {
        this(resolveApiKey(null), resolveSecretKey(null), resolveBaseUrl(baseUrl));
    }

    public BinanceSignedClient(String apiKey, String secretKey, String baseUrl) {
        this.apiKey = resolveApiKey(apiKey);
        this.secretKey = resolveSecretKey(secretKey);
        this.baseUrl = normalizeBaseUrl(resolveBaseUrl(baseUrl));
    }

    public void setDefaultRecvWindowMs(long ms) {
        this.defaultRecvWindowMs = ms;
    }

    public long getDefaultRecvWindowMs() {
        return defaultRecvWindowMs;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public static boolean shouldValidateDemoOrders() {
        String configured = firstNonBlank(
                System.getProperty(PROP_VALIDATE_DEMO),
                System.getenv("BINANCE_DEMO_VALIDATE_ORDERS")
        );
        return configured != null && Boolean.parseBoolean(configured);
    }

    public static String resolveBaseUrl(String requestedBaseUrl) {
        String explicitBaseUrl = firstNonBlank(
                requestedBaseUrl,
                System.getProperty(PROP_BASE_URL),
                System.getenv("BINANCE_BASE_URL")
        );
        if (explicitBaseUrl != null) {
            return normalizeBaseUrl(explicitBaseUrl);
        }

        String mode = firstNonBlank(
                System.getProperty(PROP_MODE),
                System.getenv("BINANCE_MODE")
        );
        if (mode == null) {
            return LIVE_BASE_URL;
        }

        switch (mode.trim().toLowerCase(Locale.ROOT)) {
            case "demo":
                return DEMO_BASE_URL;
            case "test":
            case "testnet":
                return TESTNET_BASE_URL;
            case "prod":
            case "production":
            case "live":
            default:
                return LIVE_BASE_URL;
        }
    }

    public static String resolveDemoBaseUrl() {
        return resolveBaseUrl(DEMO_BASE_URL);
    }

    public static String resolveTestnetBaseUrl() {
        return resolveBaseUrl(TESTNET_BASE_URL);
    }

    public static String resolveApiKey(String requestedApiKey) {
        String resolved = firstNonBlank(
                requestedApiKey,
                System.getProperty(PROP_API_KEY),
                System.getenv("BINANCE_API_KEY"),
                AppConstants.API_KEY
        );
        return resolved == null ? "" : resolved.trim();
    }

    public static String resolveSecretKey(String requestedSecretKey) {
        String resolved = firstNonBlank(
                requestedSecretKey,
                System.getProperty(PROP_SECRET_KEY),
                System.getenv("BINANCE_SECRET_KEY"),
                AppConstants.SECRET_KEY
        );
        return resolved == null ? "" : resolved.trim();
    }

    // ---- Public
    public String get(String path, Map<String, String> q) throws Exception {
        String qs = buildQuery(q);
        String url = baseUrl + normalizePath(path) + (qs.isEmpty() ? "" : ("?" + qs));
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");
        con.setConnectTimeout(15000);
        con.setReadTimeout(20000);
        return read(con);
    }

    // ---- Signed
    public String getSigned(String path, Map<String, String> q) throws Exception {
        requireCredentials();
        attachSigned(q);
        String qs = buildQuery(q);
        String sig = hmacSha256Hex(qs, secretKey);
        String url = baseUrl + normalizePath(path) + "?" + qs + "&signature=" + sig;
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("X-MBX-APIKEY", apiKey);
        con.setConnectTimeout(15000);
        con.setReadTimeout(30000);
        return read(con);
    }

    public String postSigned(String path, Map<String, String> form) throws Exception {
        requireCredentials();
        attachSigned(form);
        String body = buildQuery(form);
        String sig = hmacSha256Hex(body, secretKey);
        String url = baseUrl + normalizePath(path) + "?signature=" + sig;
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("X-MBX-APIKEY", apiKey);
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        con.setDoOutput(true);
        try (OutputStream os = con.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return read(con);
    }

    public String deleteSigned(String path, Map<String, String> q) throws Exception {
        requireCredentials();
        attachSigned(q);
        String qs = buildQuery(q);
        String sig = hmacSha256Hex(qs, secretKey);
        String url = baseUrl + normalizePath(path) + "?" + qs + "&signature=" + sig;
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("DELETE");
        con.setRequestProperty("X-MBX-APIKEY", apiKey);
        con.setConnectTimeout(15000);
        con.setReadTimeout(30000);
        return read(con);
    }

    private void requireCredentials() {
        if (apiKey == null || apiKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException(
                    "Binance API key/secret no configuradas. Usa el usuario de la BD o las propiedades/env bitbotcoins.binance.* / BINANCE_*"
            );
        }
    }

    private void attachSigned(Map<String, String> q) {
        if (q == null) {
            return;
        }
        q.putIfAbsent("recvWindow", String.valueOf(defaultRecvWindowMs));
        q.put("timestamp", String.valueOf(System.currentTimeMillis()));
    }

    private static String read(HttpURLConnection con) throws Exception {
        int code = con.getResponseCode();
        BufferedReader br = new BufferedReader(new InputStreamReader(
                (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream(),
                StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (String line; (line = br.readLine()) != null;) {
            sb.append(line);
        }
        br.close();
        return sb.toString();
    }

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
            sb.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue() == null ? "" : e.getValue()));
        }
        return sb.toString();
    }

    public static String urlEncode(String s) throws Exception {
        String enc = URLEncoder.encode(Objects.toString(s, ""), StandardCharsets.UTF_8.name());
        return enc.replace("+", "%20");
    }

    private static String hmacSha256Hex(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        final char[] HEX = "0123456789abcdef".toCharArray();
        char[] out = new char[raw.length * 2];
        for (int i = 0, j = 0; i < raw.length; i++) {
            int v = raw[i] & 0xFF;
            out[j++] = HEX[v >>> 4];
            out[j++] = HEX[v & 0x0F];
        }
        return new String(out);
    }

    private static String normalizeBaseUrl(String rawBaseUrl) {
        if (rawBaseUrl == null || rawBaseUrl.isBlank()) {
            return LIVE_BASE_URL;
        }
        String normalized = rawBaseUrl.trim();
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("/api")) {
            normalized = normalized.substring(0, normalized.length() - 4);
        }
        return normalized;
    }

    private static String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "";
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
