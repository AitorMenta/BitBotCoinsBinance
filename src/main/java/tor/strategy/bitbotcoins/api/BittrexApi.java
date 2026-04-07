package tor.strategy.bitbotcoins.api;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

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
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.reflect.TypeToken;

import tor.strategy.bitbotcoins.bean.Balance;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.MarketInfoBean;
import tor.strategy.bitbotcoins.bean.OrderBean;
import tor.strategy.bitbotcoins.bean.Ping;
import tor.strategy.bitbotcoins.bean.Summary;
import tor.strategy.bitbotcoins.bean.Summary_v1;
import tor.strategy.bitbotcoins.bean.UuidResponse;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.helper.AppConstants;
import tor.strategy.bitbotcoins.helper.Help;

/**
 *
 * @author aitor.alcañiz
 */
public class BittrexApi {

	public static boolean isAvailable_(String marketSymbol) {

		boolean exist = true;

		String s = "";

		try {
			s = getResponse(AppConstants.GET_MARKET_NAME_URL + marketSymbol);
		} catch (IOException e) {
			e.printStackTrace();
			exist = false;
		}

		if (s.contains("Market Not Found")) {
			exist = false;
		}

		return exist;
	}

	public static String Cancel_(Configuration configuration, String uuid) throws InvalidKeyException,
			NoSuchAlgorithmException, MalformedURLException, UnsupportedEncodingException, IOException {

		String s = "";

		long timeSeconds = TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis());

		s = BittrexApi
				.getPrivateResponse(
						AppConstants.CANCEL_ORDER_URL + configuration.getUser().getApiKey()
								+ AppConstants.UUID_URL_PARAM + uuid + AppConstants.NONCE_URL_PARAM + timeSeconds,
						configuration.getUser().getApiKeySecret());

		// Help.print(s, logger);
		return s;
	}

	public static List<MarketInfoBean> getMarketInfo_() throws IOException {

		String s = getResponse(AppConstants.PATH_V1 + AppConstants.MARKET_SUMMARIES);

		if (s.contains("true")) {

			Type collectionType = new TypeToken<List<MarketInfoBean>>() {
			}.getType();

			return AppConstants.gson.fromJson(s.substring(s.indexOf('['), s.indexOf(']') + 1), collectionType);
		}

		return null;
	}

	public static List<MarketBean> getMarket_() throws IOException {

		String s = getResponse(AppConstants.PATH_V1 + AppConstants.GET_MARKETS);

		if (s.contains("true")) {

			Type collectionType = new TypeToken<List<MarketBean>>() {
			}.getType();

			return AppConstants.gson.fromJson(s.substring(s.indexOf('['), s.indexOf(']') + 1), collectionType);
		}

		return null;
	}

	public static List<Candle> getCandleSummary_(String marketSymbol, String candleInterval) throws IOException {

		String s = getResponse(AppConstants.PATH_V3 + AppConstants.MARKETS + "/" + marketSymbol + AppConstants.CANDLES
				+ candleInterval + AppConstants.RECENT);

		if (s.contains("startsAt")) {

			Type collectionType = new TypeToken<List<Candle>>() {
			}.getType();

			return AppConstants.gson.fromJson(s.substring(s.indexOf('['), s.indexOf(']') + 1), collectionType);
		}

		return null;
	}

	/**
	 *
	 * OK
	 *
	 *
	 */
	public static Summary getMarketSummary_(Configuration configuration, String marketSymbol)
			throws InvalidKeyException, UnsupportedEncodingException, NoSuchAlgorithmException, MalformedURLException {

		String uri = AppConstants.PATH + AppConstants.MARKETS + "/" + marketSymbol + AppConstants.SUMMARY;

		HttpEntity httpEntity = getHttpHeader(configuration, uri, AppConstants.GET, AppConstants.EMPTY_STRING);

		RestTemplate restTemplate = new RestTemplate();

		initHttpMessageConverter(restTemplate);

		ResponseEntity<Summary> response = restTemplate.exchange(new URL(uri).toString(), HttpMethod.GET, httpEntity,
				new ParameterizedTypeReference<Summary>() {
				});

		return (Summary) response.getBody();
	}

	/**
	 *
	 * OK
	 *
	 *
	 */
	public static Summary_v1 getMarketSummary_v1_(String marketSymbol) throws IOException {
		// String s =
		// getResponse("https://bittrex.com/api/v1.1/public/getmarketsummary?market=" +
		// marketSymbolTo_V1(marketSymbol));
		String s = getResponse(AppConstants.GET_MARKET_SUMMARY_URL + marketSymbol);// +
																					// marketSymbolTo_V1(marketSymbol));

		if (s.contains("true")) {
			return AppConstants.gson.fromJson(s.substring(s.indexOf('[') + 1, s.indexOf(']')), Summary_v1.class);
		}

		return null;
	}

	public static UuidResponse BuyLimit_(Configuration configuration, String market, Double q, double r)
			throws MalformedURLException, UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException,
			IOException {
		// Help.print("https://bittrex.com/api/v1.1/market/buylimit?apikey= &market=" +
		// BittrexApi.marketSymbolTo_V1(market) + "&quantity=" + q + "&rate=" + r +
		// "&nonce=");

		String s = BittrexApi.getPrivateResponse(
				AppConstants.BUY_LIMIT_URL + configuration.getUser().getApiKey() + AppConstants.MARKET_URL_PARAM
						+ market + AppConstants.QUANTITY_URL_PARAM + q + AppConstants.RATE_URL_PARAM + r
						+ AppConstants.NONCE_URL_PARAM + TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()),
				configuration.getUser().getApiKeySecret());

		return AppConstants.gson.fromJson(s, UuidResponse.class);

		// if (!uuidResponse.isSuccess())
		// {
		// Help.print(s);
		// }
		// return uuidResponse;
	}

	public static UuidResponse SellLimit_(Configuration configuration, String market, double q, double r, boolean isDemo)
			throws MalformedURLException, UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException,
			IOException, Exception {
		if (!isDemo) {
			String s = BittrexApi.getPrivateResponse(
					AppConstants.SELL_LIMIT_URL + configuration.getUser().getApiKey() + AppConstants.MARKET_URL_PARAM
							+ market + AppConstants.QUANTITY_URL_PARAM + q + AppConstants.RATE_URL_PARAM + r
							+ AppConstants.NONCE_URL_PARAM
							+ TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()),
					configuration.getUser().getApiKeySecret());
			return AppConstants.gson.fromJson(s, UuidResponse.class);
		}

		throw new Exception();

	}


	/**
	 *
	 * NO-CHECK
	 * 
	 * @throws NoSuchAlgorithmException
	 * @throws UnsupportedEncodingException
	 * @throws InvalidKeyException
	 * @throws MalformedURLException
	 * @throws RestClientException
	 *
	 *
	 */
	public static OrderBean getOrderById_(Configuration configuration, String id) throws InvalidKeyException,
			UnsupportedEncodingException, NoSuchAlgorithmException, RestClientException, MalformedURLException {
		// String uri = PATH + ORDERS + ORDERS_OPEN + "?orderId=" + id;
		String uri = AppConstants.PATH + AppConstants.ORDERS + "/" + id;

		HttpEntity httpEntity = getHttpHeader(configuration, uri, AppConstants.GET, AppConstants.EMPTY_STRING);

		RestTemplate restTemplate = new RestTemplate();

		initHttpMessageConverter(restTemplate);

		ResponseEntity<OrderBean> response = restTemplate.exchange(new URL(uri).toString(), HttpMethod.GET, httpEntity,
				new ParameterizedTypeReference<OrderBean>() {
				});

		return (OrderBean) response.getBody();
	}

	/**
	 *
	 * ok
	 *
	 *
	 */
	public static Balance getBalanceByCurrencySymbol_(Configuration configuration, String currencySymbol)
			throws IOException, NoSuchAlgorithmException, InvalidKeyException {
		// String uri = PATH + ORDERS + ORDERS_OPEN + "?orderId=" + id;
		String uri = AppConstants.PATH + AppConstants.BALANCES + "/" + currencySymbol;

		HttpEntity httpEntity = getHttpHeader(configuration, uri, AppConstants.GET, AppConstants.EMPTY_STRING);

		RestTemplate restTemplate = new RestTemplate();

		initHttpMessageConverter(restTemplate);

		ResponseEntity<Balance> response = restTemplate.exchange(new URL(uri).toString(), HttpMethod.GET, httpEntity,
				new ParameterizedTypeReference<Balance>() {
				});

		return (Balance) response.getBody();
	}

	/**
	 *
	 * OK
	 *
	 *
	 */
	public static Ping getPing_(Configuration configuration)
			throws IOException, NoSuchAlgorithmException, InvalidKeyException {
		String uri = AppConstants.PATH + AppConstants.PING;

		HttpEntity httpEntity = getHttpHeader(configuration, uri, AppConstants.GET, AppConstants.EMPTY_STRING);

		RestTemplate restTemplate = new RestTemplate();

		initHttpMessageConverter(restTemplate);

		ResponseEntity<Ping> response = restTemplate.exchange(new URL(uri).toString(), HttpMethod.GET, httpEntity,
				new ParameterizedTypeReference<Ping>() {
				});

		return (Ping) response.getBody();
	}



	private static void initHttpMessageConverter(RestTemplate restTemplate) {
		List<HttpMessageConverter<?>> messageConverters = new ArrayList<HttpMessageConverter<?>>();
		MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
		converter.setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));
		messageConverters.add(converter);
		restTemplate.setMessageConverters(messageConverters);
	}

	private static HttpEntity getHttpHeader(Configuration configuration, String uri, String method, String content)
			throws InvalidKeyException, UnsupportedEncodingException, NoSuchAlgorithmException {
		String contentHash = Crypto_SHA512(content);

		// System.out.println("content hash .> "+contentHash);
		String timeStamp = String.valueOf(Help.getTimestamp());// Help.now().

		String preSign = String.join(AppConstants.EMPTY_STRING, timeStamp, uri, method, contentHash,
				AppConstants.EMPTY_STRING);

		// System.out.println("preSign .> "+preSign);
		String signature = Crypto_HmacSHA512(preSign, configuration.getUser().getApiKeySecret());

		// System.out.println("signature .> "+signature);
		return getHttpHeadersSign(configuration.getUser().getApiKey(), signature, contentHash, timeStamp);
	}

	private static HttpEntity getHttpHeadersSign(String apiKey, String signature, String contentHash,
			String timestamp) {
		HttpHeaders httpHeaders = new HttpHeaders();

		httpHeaders.set(AppConstants.HEADER_API_KEY, apiKey);

		httpHeaders.set(AppConstants.HEADER_API_TIMESTAMP, timestamp);

		httpHeaders.set(AppConstants.HEADER_API_CONTENT_HASH, contentHash);

		httpHeaders.set(AppConstants.HEADER_API_SIGNATURE, signature);

		// httpHeaders.set(HEADER_API_SUB_ACCOUNT, EMPTY_STRING);
		List<MediaType> media = new ArrayList<MediaType>();

		media.add(MediaType.APPLICATION_JSON);

		httpHeaders.setAccept(media);

		httpHeaders.setContentType(MediaType.APPLICATION_JSON);

		return new HttpEntity<>(httpHeaders);
	}

	/**
	 *
	 * RESPONSE
	 *
	 * @throws UnsupportedEncodingException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 */
	public static String getPrivateResponse(String stringUrl, String apiKeySecret) throws IOException,
			MalformedURLException, UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
		URLConnection uc = null;

		uc = initPrivateUrlResponse(stringUrl, uc, apiKeySecret);

		return readResponse(uc);
	}

	public static String getResponse(String stringUrl) throws MalformedURLException, IOException {
		URLConnection uc = null;

		uc = initUrlResponse(stringUrl, uc);

		return readResponse(uc);
	}

	private static URLConnection initUrlResponse(String stringUrl, URLConnection uc)
			throws MalformedURLException, IOException {
		uc = new URL(stringUrl).openConnection();
		uc.setRequestProperty("X-Requested-With", "Curl");
		return uc;
	}

	private static URLConnection initPrivateUrlResponse(String stringUrl, URLConnection uc, String apiKeySecret)
			throws MalformedURLException, IOException, UnsupportedEncodingException, NoSuchAlgorithmException,
			InvalidKeyException {
		uc = initUrlResponse(stringUrl, uc);
		uc.setRequestProperty("apisign", HMAC(stringUrl, apiKeySecret));
		return uc;
	}

	private static String readResponse(URLConnection uc) throws IOException {
		InputStreamReader inputStreamReader = new InputStreamReader(uc.getInputStream());

		int data;
		StringBuilder resultBuf = new StringBuilder();

		while ((data = inputStreamReader.read()) != -1) {
			resultBuf.append((char) data);
		}
		inputStreamReader.close();

		return resultBuf.toString();
	}

	/**
	 *
	 * CRYPTO
	 *
	 * @throws UnsupportedEncodingException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 */

	private static String Crypto_SHA512(String preSign)
			throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
		MessageDigest md = MessageDigest.getInstance(AppConstants.SHA_512);

		byte[] bytes = md.digest(preSign.getBytes(AppConstants.UTF_8));

		return bytesToHex(bytes);
	}

	private static String Crypto_HmacSHA512(String preSign, String apiKeySecret)
			throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
		Mac sha512_HMAC = Mac.getInstance(AppConstants.HMAC_SHA512);

		SecretKeySpec keySpec = new SecretKeySpec(apiKeySecret.getBytes(AppConstants.UTF_8), AppConstants.HMAC_SHA512);

		sha512_HMAC.init(keySpec);

		return bytesToHex(sha512_HMAC.doFinal(preSign.getBytes(AppConstants.UTF_8)));
	}

	private static String HMAC(String url, String apiKeySecret)
			throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
		SecretKeySpec keySpec = new SecretKeySpec(apiKeySecret.getBytes(AppConstants.UTF_8), AppConstants.HMAC_SHA512);
		Mac sha512_HMAC = Mac.getInstance(AppConstants.HMAC_SHA512);
		sha512_HMAC.init(keySpec);
		return bytesToHex(sha512_HMAC.doFinal(url.getBytes(AppConstants.UTF_8)));
	}

	private static String bytesToHex(byte[] bytes) {
		char[] hexChars = new char[bytes.length * 2];
		for (int j = 0; j < bytes.length; j++) {
			int v = bytes[j] & 0xFF;
			hexChars[j * 2] = AppConstants.HEXA_ALPHABET[v >>> 4];
			hexChars[j * 2 + 1] = AppConstants.HEXA_ALPHABET[v & 0x0F];
		}
		return new String(hexChars);// .toLowerCase();
	}

	public static String get_SHA_512_SecurePassword(String passwordToHash, String salt)
			throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance(AppConstants.SHA_512);
		md.update(salt.getBytes(StandardCharsets.UTF_8));
		byte[] bytes = md.digest(passwordToHash.getBytes(StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < bytes.length; i++) {
			sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16).substring(1));
		}
		return sb.toString();
	}


}
