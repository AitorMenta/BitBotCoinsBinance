package tor.strategy.bitbotcoins.helper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.bean.UserBean;
import tor.strategy.bitbotcoins.bean.UserMemberShip;
import tor.strategy.bitbotcoins.entity.Market;
import tor.strategy.bitbotcoins.motor.ConexionMYSQL;

public class SqlHelper {

	public static void updateUsersMemberShip(ConexionMYSQL bitBotConnexion, UserMemberShip userMemberShip)
			throws SQLException {

		bitBotConnexion.entradas(AppConstants.SQL_UPDATE_USERS_MEMBERSHIP + userMemberShip.getID());

	}

	public static void deleteMarketSummary(ConexionMYSQL calculationsConnexion) throws SQLException {
		calculationsConnexion.entradas(AppConstants.SQL_DELETE_FROM_MARKETSUMMARY);
	}

	public static void insertMarketSummary(ConexionMYSQL calculationsConnexion, MarketSummaryBean marketSummaryBean,
			int timeRange) throws SQLException {

		calculationsConnexion.entradas("INSERT INTO `MarketSummary` (" + " `startsAt`," + " `marketName`,"
				+ " `timeRange`," + " `last`," + " `high`," + " `low`," + " `close`," + " `open`," + " `volume`,"
				+ " `baseVolume`," + " `quoteVolume`, " + "`macd`, " + "`_signal`, " + "`rsi`, "
				+ "`williams`) VALUES ( '" + marketSummaryBean.getStartsAt() + "', '"
				+ marketSummaryBean.getMarketName() + "', " + timeRange + "," + marketSummaryBean.getLast() + ", "
				+ marketSummaryBean.getHigh() + ", " + marketSummaryBean.getLow() + ", " + marketSummaryBean.getClose()
				+ ", " + marketSummaryBean.getOpen() + ", " + marketSummaryBean.getVolume() + ", "
				+ marketSummaryBean.getBaseVolume() + ", " + marketSummaryBean.getQuoteVolume() + ", "
				+ marketSummaryBean.getMacd() + ", " + marketSummaryBean.get_signal() + ", "
				+ marketSummaryBean.getRsi() + ", " + marketSummaryBean.getWilliams() + ")");

	}

	public static List<Market> getMarkets(ConexionMYSQL bitBotConnexion) {

		List<Market> markets = new ArrayList<>();
		try {
			ResultSet rs = bitBotConnexion.salidas(AppConstants.SQL_SELECT_FROM_MARKET);

			while (rs.next()) {

				Market market = new Market(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDouble(4),
						rs.getBoolean(5), rs.getString(6));
				markets.add(market);

			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return markets;
	}

	public static void updateMarket(ConexionMYSQL bitBotConnexion, Market market) throws SQLException {
		bitBotConnexion.entradas(
				"UPDATE Market SET minTradeSize=" + market.getMinTradeSize() + ",isActive=" + market.isActive()
						+ ",logoUrl='" + market.getLogoUrl() + "' WHERE marketName='" + market.getMarketName() + "'");

	}

	public static void insertMarket(ConexionMYSQL bitBotConnexion, Market market) throws SQLException {
		bitBotConnexion.entradas(
				"INSERT INTO `Market` (`marketName`, `marketCurrency`, `baseCurrency`, `minTradeSize`, `isActive`, `logoUrl`) VALUES ('"
						+ market.getMarketName() + "', '" + market.getMarketCurrency() + "', '"
						+ market.getBaseCurrency() + "', " + market.getMinTradeSize() + ", " + market.isActive()
						+ ", '" + market.getLogoUrl() + "')");

	}

	public static void deleteMarket(ConexionMYSQL bitBotConnexion, Market market) throws SQLException {
		String sql = "DELETE FROM Market WHERE marketName ='" + market.getMarketName() + "'";
		bitBotConnexion.entradas(sql);
	}

	public static Market getMarket_(ConexionMYSQL bitBotConnexion, String marketName) {

		Market market = null;
		try {
			ResultSet rs = bitBotConnexion.salidas("SELECT * FROM Market where marketName='" + marketName + "'");

			if (rs.next()) {

				market = new Market(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDouble(4),
						rs.getBoolean(5), rs.getString(6));

			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return market;
	}

	public static void insertUsers(ConexionMYSQL bitBotConnexion, UserMemberShip userMemberShip) throws SQLException {

		String insert = "INSERT INTO User (userId, level, status, endDate, name, email) VALUES ("
				+ userMemberShip.getUser_id() + "," + userMemberShip.getMembership_id() + ", '"
				+ userMemberShip.getStatus() + "', '" + userMemberShip.getEnddate() + "', '" + userMemberShip.getName()
				+ "','" + userMemberShip.getEmail() + "');";

		bitBotConnexion.entradas(insert);

	}

	public static void updateUsers(ConexionMYSQL bitBotConnexion, UserMemberShip userMemberShip) throws SQLException {

		bitBotConnexion.entradas("UPDATE User SET name='" + userMemberShip.getName() + "', email='"
				+ userMemberShip.getEmail() + "', level='" + userMemberShip.getMembership_id() + "'," + "status='"
				+ userMemberShip.getStatus() + "'," + "endDate='" + userMemberShip.getEnddate() + "' where userId="
				+ userMemberShip.getUser_id());

	}

	public static UserMemberShip getUserBot(ConexionMYSQL bitBotConnexion, int id) throws SQLException {

		ResultSet rs = bitBotConnexion.salidas(AppConstants.SQL_SELECT_FROM_USER + id);

		if (rs.next()) {

			return new UserMemberShip(rs.getInt(1), rs.getInt(4), rs.getString(5), rs.getString(6), rs.getString(3),
					rs.getString(2));
		}

		return null;
	}

	public static UserMemberShip getBitBotUser(ConexionMYSQL bitBotConnexion, Integer id) throws SQLException {

		ResultSet rs = bitBotConnexion.salidas("SELECT " + "p.user_id," + "p.membership_id," + "p.status,"
				+ "p.enddate," + "u.user_email," + "u.user_login "
				+ "FROM wp_pmpro_memberships_users p inner join wp_users u on u.ID=p.user_id where p.user_id=" + id
				+ " order by p.id DESC");

		if (rs.next()) {

			return new UserMemberShip(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
					rs.getString(6));

		}

		return null;
	}

	public static List<UserBean> getUserIds(ConexionMYSQL bitBotConnexion) throws SQLException {

		List<UserBean> users = new ArrayList<UserBean>();

		ResultSet rs = bitBotConnexion.salidas(AppConstants.SQL_SELECT_FROM_WP_USER);

		while (rs.next()) {

			users.add(new UserBean(rs.getInt(1), rs.getString(2), rs.getString(3)));

		}

		return users;
	}

	public static ConexionMYSQL getBotConnexion(String db) {

		ConexionMYSQL bitBotConnexion = new ConexionMYSQL(db, AppConstants.SQL_ROOT_USER, AppConstants.EMPTY_STRING,
				AppConstants.SQL_CONNEXION_URL);

		bitBotConnexion.conectar();

		return bitBotConnexion;
	}
}
