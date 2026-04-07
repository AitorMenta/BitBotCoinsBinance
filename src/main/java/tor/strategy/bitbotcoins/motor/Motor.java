package tor.strategy.bitbotcoins.motor;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import javax.mail.MessagingException;
import javax.mail.internet.AddressException;

import tor.strategy.bitbotcoins.api.BinanceApi;
import tor.strategy.bitbotcoins.bean.Candle;
import tor.strategy.bitbotcoins.bean.MarketBean;
import tor.strategy.bitbotcoins.bean.MarketSummaryBean;
import tor.strategy.bitbotcoins.bean.Summary_v1;
import tor.strategy.bitbotcoins.bean.UserBean;
import tor.strategy.bitbotcoins.bean.UserMemberShip;
import tor.strategy.bitbotcoins.entity.Configuration;
import tor.strategy.bitbotcoins.entity.Market;
import tor.strategy.bitbotcoins.helper.AppConstants;
import tor.strategy.bitbotcoins.helper.CalculatorHelper;
import tor.strategy.bitbotcoins.helper.Help;
import tor.strategy.bitbotcoins.helper.HistorialHelper;
import tor.strategy.bitbotcoins.helper.MarketFilter;
import tor.strategy.bitbotcoins.helper.SqlHelper;
import tor.strategy.bitbotcoins.indicators.Macd;
import tor.strategy.bitbotcoins.indicators.Rsi;
import tor.strategy.bitbotcoins.indicators.Williams;

public class Motor {

	private String db;
	private String activeProfile;

	public Motor(String activeProfile) {
		this.activeProfile = activeProfile;

		if (this.activeProfile.equals("dev")) {
			db = "BitBotCoinsDev";
		} else {
			db = "BitBotCoinsPro";
		}

		// scheduleTimerHour();
		scheduleTimer24Hour(); // Mantengo este comentado por si prefieres activarlo
		// manualmente
	}

	private void scheduleTimerHour() {
		Timer timerBot = new Timer();
		TimerTask taskBot = createTaskUers();
		timerBot.scheduleAtFixedRate(taskBot, new Date(), 3600 * 1000);
	}

	private void scheduleTimer24Hour() {
		Timer timerBot = new Timer();
		TimerTask taskBot = createTaskBotMarkets();
		timerBot.scheduleAtFixedRate(taskBot, new Date(), 86400 * 1000);
	}

	private TimerTask createTaskBotMarkets() {

		TimerTask taskBot = new TimerTask() {

			boolean key = true;

			private void cargarHistorial(List<Market> markets, ConexionMYSQL calculationsConnexion) {

				if (key) {

					for (Market market : markets) {

						Thread historial = new Thread(new Runnable() {

							@Override
							public void run() {

								try {

									HistorialHelper.cargarHistorialAnual(market, calculationsConnexion);

								} catch (SQLException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}

								try {
									Thread.sleep(10000);
								} catch (InterruptedException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
						});

						historial.start();
					}
				}
				key = false;
			}

			@Override
			public void run() {
				Thread usersSuscription = new Thread(new Runnable() {
					@Override
					public void run() {
						ConexionMYSQL bitBotConnexion = SqlHelper.getBotConnexion("BitBot");
						try {
							updateSuscriptions(bitBotConnexion);
						} catch (SQLException | ParseException | MessagingException e) {
							StringWriter sw = new StringWriter();
							e.printStackTrace(new PrintWriter(sw));
							String errmsg = sw.toString();
							try {
								Help.sendEmail(AppConstants.EMAIL_ADMIN, "Error en Motor UpdateSuscription", errmsg);
							} catch (MessagingException e1) {
								e1.printStackTrace();
							}
						}
					}

					private void updateSuscriptions(ConexionMYSQL bitBotConnexion)
							throws SQLException, ParseException, AddressException, MessagingException {
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						List<UserBean> users = SqlHelper.getUserIds(bitBotConnexion);

						for (UserBean user : users) {
							UserMemberShip userMemberShip = SqlHelper.getBitBotUser(bitBotConnexion, user.getID());
							if (userMemberShip != null && userMemberShip.getStatus().equals("active")) {
								Date date = formatter.parse(userMemberShip.getEnddate());
								if (is7DaysBeforeDateEnd(date)) {
									if (activeProfile.equals("pro")) {
										Help.sendEmailRenewSuscription(user);
									}
								}
								if (now().getTime().after(date)) {
									SqlHelper.updateUsersMemberShip(bitBotConnexion, userMemberShip);
								}
							}
						}
					}

					private boolean is7DaysBeforeDateEnd(Date now) {
						Calendar c = dateIn7Days();
						Date d = c.getTime();
						return d.after(now);
					}

					private Calendar now() {
						return Calendar.getInstance();
					}

					private Calendar dateIn7Days() {
						Calendar c = Calendar.getInstance();
						c.add(Calendar.DATE, +7);
						return c;
					}
				});

				Thread calculations = new Thread(new Runnable() {
					@Override
					public void run() {
						ConexionMYSQL calculationsConnexion = SqlHelper.getBotConnexion(db);
						List<Market> markets = SqlHelper.getMarkets(calculationsConnexion);

						markets = MarketFilter.filterBtcMarkets(markets);

						try {
							SqlHelper.deleteMarketSummary(calculationsConnexion);
						} catch (SQLException e1) {
							e1.printStackTrace();
						}

						Configuration configuration = new Configuration(14, 30, 70, 14, -80, -20, 12, 26, 9, 24);

						for (Market market : markets) {
							if (BinanceApi.isAvailable_(market.getMarketName())) {
								try {
									Summary_v1 summary_v1 = BinanceApi.getMarketSummary_(market.getMarketName());
									if (summary_v1 != null) {
										double last = summary_v1.getLast();
										MarketSummaryBean marketSummaryBean = createMarketSummaryBean(configuration,
												last, market.getMarketName());
										if (marketSummaryBean != null) {
											SqlHelper.insertMarketSummary(calculationsConnexion, marketSummaryBean,
													configuration.getTimeRange());
										}
									}
								} catch (IOException | SQLException e) {
									e.printStackTrace();
								}
							}
						}
					}

					private List<Candle> getCandleSumary(String merketSymbol, int timeRange) {
						List<Candle> candleList = new ArrayList<>();
						try {
							candleList = BinanceApi.getCandleSummary_(merketSymbol,
									CalculatorHelper.getCandleIntervalByTimeRange(timeRange));
						} catch (IOException e) {
							try {
								candleList = BinanceApi.getCandleSummary_(merketSymbol,
										CalculatorHelper.getCandleIntervalByTimeRange(timeRange));
							} catch (IOException e1) {
								e1.printStackTrace();
							}
						}
						return candleList;
					}

					private MarketSummaryBean createMarketSummaryBean(Configuration configuration, Double last,
							String marketName) throws IOException {
						
						List<Candle> candleSummary = getCandleSumary(marketName, configuration.getTimeRange());
						
						if (candleSummary != null && !candleSummary.isEmpty()) {
							
							Candle candle = candleSummary.get(candleSummary.size() - 1);
							Macd macd = CalculatorHelper.MACD(candleSummary, configuration);
							Rsi rsi = CalculatorHelper.RSI(candleSummary, configuration);
							Williams williams = CalculatorHelper.WILLIAMS(candleSummary, configuration);

							// Normalización de valores nulos o NaN
							double rsiVal = (rsi.getRsi() == null || Double.isNaN(rsi.getRsi())) ? 0.0 : rsi.getRsi();
							double willVal = (williams.getWilliams() == null || Double.isNaN(williams.getWilliams()))
									? 0.0
									: williams.getWilliams();
							double macdVal = (macd.getMacd() == null || Double.isNaN(macd.getMacd())) ? 0.0
									: macd.getMacd();
							double signalVal = (macd.getSignal_() == null || Double.isNaN(macd.getSignal_())) ? 0.0
									: macd.getSignal_();

							return new MarketSummaryBean(candle, marketName, last, macdVal, signalVal, rsiVal, willVal,
									configuration.getTimeRange());
						}
						return null;
					}
				});

				 calculations.start();
				// usersSuscription.start();

				System.out.println("Mercados");
				List<Market> markets = new ArrayList<>();

				try {
					// 1. Obtenemos la lista de MarketBean desde la API
					List<MarketBean> marketBeans = BinanceApi.getMarket_();

					// 2. Comprobamos que no sea null para evitar NullPointerException
					if (marketBeans != null) {
						for (MarketBean bean : marketBeans) {
							// 3. Convertimos cada bean a Market y lo añadimos a la lista final
							markets.add(bean.toMarket());
						}
					}
				} catch (IOException e) {
					e.printStackTrace();
				}

				markets = MarketFilter.filterBtcMarkets(markets);

				ConexionMYSQL bitBotConnexion = SqlHelper.getBotConnexion(db);

				//cargarHistorial(markets, bitBotConnexion);

				for (Market market : markets) {
					if (BinanceApi.isAvailable_(market.getMarketName())) {
						Market marketBD = SqlHelper.getMarket_(bitBotConnexion, market.getMarketName());
						try {
							if (marketBD != null) {
								SqlHelper.updateMarket(bitBotConnexion, market);
							} else {
								SqlHelper.insertMarket(bitBotConnexion, market);
							}
						} catch (SQLException e) {
							e.printStackTrace();
						}
					} else {
						try {
							SqlHelper.deleteMarket(bitBotConnexion, market);
						} catch (SQLException e) {
							e.printStackTrace();
						}
					}
				}

			}

		};
		return taskBot;
	}

	private TimerTask createTaskUers() {
		return new TimerTask() {
			@Override
			public void run() {
				Thread usersThread = new Thread(new Runnable() {
					@Override
					public void run() {
						ConexionMYSQL bitBotConnexion = SqlHelper.getBotConnexion("BitBot");
						ConexionMYSQL calculationsConnexion = SqlHelper.getBotConnexion(db);
						try {
							updateUsers(bitBotConnexion, calculationsConnexion);
						} catch (SQLException e) {
							StringWriter sw = new StringWriter();
							e.printStackTrace(new PrintWriter(sw));
							String errmsg = sw.toString();
							try {
								Help.sendEmail(AppConstants.EMAIL_ADMIN, "Error en Motor UpdateUsers", errmsg);
							} catch (MessagingException e1) {
								e1.printStackTrace();
							}
						}
					}

					private void updateUsers(ConexionMYSQL bitBotConnexion, ConexionMYSQL calculationsConnexion)
							throws SQLException {
						List<UserBean> users = SqlHelper.getUserIds(bitBotConnexion);
						for (UserBean user : users) {
							UserMemberShip userMemberShip = SqlHelper.getBitBotUser(bitBotConnexion, user.getID());
							if (userMemberShip != null) {
								UserMemberShip userMemberShipBot = SqlHelper.getUserBot(calculationsConnexion,
										userMemberShip.getUser_id());
								if (userMemberShipBot != null) {
									SqlHelper.updateUsers(calculationsConnexion, userMemberShip);
								} else {
									SqlHelper.insertUsers(calculationsConnexion, userMemberShip);
								}
							}
						}
					}
				});
				usersThread.start();
				System.out.println("Usuarios");
			}
		};
	}
}