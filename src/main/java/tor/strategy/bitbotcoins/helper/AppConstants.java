package tor.strategy.bitbotcoins.helper;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import com.google.gson.Gson;

/**
 *
 * @author aitor.alcañiz
 */
public class AppConstants {

    public final static boolean COMPRA = true;
    public final static Boolean NEUTRO = null;
    public final static boolean VENTA = false;

    public final static DateTimeFormatter normalDateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy - HH:mm:ss");
    public final static ZoneId zone = ZoneId.of("Europe/Paris");

    public final static String BUY = "BUY";
    public final static String SELL = "SELL";
    public final static String OPEN = "OPEN";
    public final static String CLOSED = "CLOSED";

    public static final String GET = "GET";

    public static final String HEADER_API_KEY = "Api-Key";
    public static final String HEADER_API_TIMESTAMP = "Api-Timestamp";
    public static final String HEADER_API_CONTENT_HASH = "Api-Content-Hash";
    public static final String HEADER_API_SIGNATURE = "Api-Signature";

    public static final String EMPTY_STRING = "";

    public static final String PATH = "https://api.bittrex.com/v3";

    public static final String MARKETS = "/markets";
    public static final String CANDLES = "/candles";

    public static final String ORDERS = "/orders";

    public static final String PING = "/ping";
    public static final String RECENT = "/recent";
    public static final String SUMMARY = "/summary";

    public static final String BALANCES = "/balances";

    public static final Gson gson = new Gson();

    public static final char[] HEXA_ALPHABET = "0123456789ABCDEF".toCharArray();

    public static final String PATH_V1 = "https://api.bittrex.com/api/v1.1/public";
    public static final String PATH_V3 = "https://api.bittrex.com/v3";

    public static final String SELL_LIMIT_URL = "https://bittrex.com/api/v1.1/market/selllimit?apikey=";
    public static final String BUY_LIMIT_URL = "https://bittrex.com/api/v1.1/market/buylimit?apikey=";

    public static final String GET_MARKET_SUMMARY_URL = "https://bittrex.com/api/v1.1/public/getmarketsummary?market=";

    public static final String GET_MARKET_NAME_URL = "https://global.bittrex.com/Market/Index?MarketName=";

    public static final String CANCEL_ORDER_URL = "https://bittrex.com/api/v1.1/market/cancel?apikey=";

    public static final String MARKET_SUMMARIES = "/getmarketsummaries";
    public static final String GET_MARKETS = "/getmarkets";

    public static final String CANDLE_INTERVAL_MINUTE_5 = "/MINUTE_5";
    public static final String CANDLE_INTERVAL_HOUR_1 = "/HOUR_1";
    public static final String CANDLE_INTERVAL_DAY_1 = "/DAY_1";

    public static final String MARKET_URL_PARAM = "&market=";
    public static final String QUANTITY_URL_PARAM = "&quantity=";
    public static final String RATE_URL_PARAM = "&rate=";
    public static final String NONCE_URL_PARAM = "&nonce=";
    public static final String UUID_URL_PARAM = "&uuid=";

    public static final String SHA_512 = "SHA-512";
    public static final String HMAC_SHA512 = "HmacSHA512";
    public static final String UTF_8 = "UTF-8";

    public static final String ZONE_ID_EUROPE_PARIS = "Europe/Paris";

    public static final String ERROR_INVALID_MARKET = "INVALID_MARKET";
    public static final String ERROR_MIN_TRADE_REQUIREMENT_NOT_MET = "MIN_TRADE_REQUIREMENT_NOT_MET";
    public static final String ERROR_INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";

    public final static String findByLasOrderSoldSQL = "SELECT * FROM OrderHistoric WHERE configurationId=:configurationId and timeRange=:timeRange and direction='SELL' ORDER BY createdAt DESC LIMIT 1";
    public final static String findAllGroupByMarketNameSQL = "SELECT * FROM Configuration GROUP BY marketName";
    public final static String findAllByMarketNameAndActiveBotSQL = "SELECT * FROM Configuration WHERE marketName=:marketName AND activeBot=true";

    public final static String EMAIL_BITBOTCOINS = "bitbotcoins@bitbotcoins.com";
    public final static String PASS_EMAIL_BITBOTCOINS = "IU6!8*ZGroNH";
    public final static String SUBJECT_BITBOTCOINS = "Nueva transaccion ";

    public final static String MAIL_TRANSPORT_PROTOCOL = "mail.transport.protocol";
    public final static String MAIL_SMTP_PORT = "mail.smtp.port";
    public final static String MAIL_SMTP_AUTH = "mail.smtp.auth";
    public final static String MAIL_STARTLS_ENABLE = "mail.smtp.starttls.enable";
    public final static String MAIL_STARTLS_REQUIRED = "mail.smtp.starttls.required";
    public final static String MAIL_SMTP = "smtp";
    public final static String MAIL_BODY_TYPE = "text/html";
    public final static String MAIL_HOST = "smtp.ionos.es";

    public final static String EMAIL_ADMIN = "aitormenta570@gmail.com";

    public final static String USER_STAUS_ACTIVE = "active";

    public final static String DIRECTORY_BITBOTCOINS = "/home/caramelo/Desktop/BitBotCoins";

    public final static String SQL_ROOT_USER = "root";
    public final static String SQL_CONNEXION_URL = "jdbc:mysql://localhost:3306/";
    public final static String SQL_UPDATE_USERS_MEMBERSHIP = "UPDATE wp_pmpro_memberships_users SET status='expired' where ID=";
    public final static String SQL_DELETE_FROM_MARKETSUMMARY = "DELETE FROM MarketSummary";
    public final static String SQL_SELECT_FROM_MARKET = "SELECT * FROM Market";
    public final static String SQL_SELECT_FROM_USER = "SELECT * FROM User where userId=";
    public final static String SQL_SELECT_FROM_WP_USER = "SELECT ID,display_name,user_email FROM wp_users";

    public final static String API_KEY = "";
    public final static String SECRET_KEY = "";

}
