package tor.strategy.bitbotcoins.helper;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import tor.strategy.bitbotcoins.bean.UserBean;
import tor.strategy.bitbotcoins.entity.Transaction;

/**
 *
 * @author aitor.alcañiz
 */
public class Help {

	// private static final ExtLogger logger = ExtLogger.create(Help.class);
	public static void sendEmailRenewSuscription(UserBean user) throws AddressException, MessagingException {

		String FROM = "renew.contract@bitbotcoins.com";
		String TO = user.getUser_email();

		String SUBJECT = "Tu suscripcion a BITBOTCOINS esta a punto de terminar";
		String BODY = "Hola " + user.getDisplay_name()
				+ ",<br> te recordamos renovar la suscripcion de BITBOTCOINS. <a href='https://bitbotcoins.com/cuenta-de-membresia/'>RENOVAR</a>";

		String SMTP_USERNAME = "renew.contract@bitbotcoins.com";
		String SMTP_PASSWORD = "aX4iCRD6qc|#9a$I";

		String HOST = "smtp.ionos.es";

		int PORT = 25;

		Properties props = System.getProperties();
		props.put("mail.transport.protocol", "smtp");
		props.put("mail.smtp.port", PORT);

		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");
		props.put("mail.smtp.starttls.required", "true");

		Session session = Session.getDefaultInstance(props);

		MimeMessage msg = new MimeMessage(session);
		msg.setFrom(new InternetAddress(FROM));
		msg.setRecipient(Message.RecipientType.TO, new InternetAddress(TO));
		msg.setSubject(SUBJECT);
		msg.setContent(BODY, "text/html");

		Transport transport = session.getTransport();

		try {
			// System.out.println("Attempting to send an email through the Amazon SES SMTP
			// interface...");

			transport.connect(HOST, SMTP_USERNAME, SMTP_PASSWORD);
			transport.sendMessage(msg, msg.getAllRecipients());
			System.out.println("Email sent!");
		} catch (Exception ex) {
			System.out.println("The email was not sent.");
			System.out.println("Error message: " + ex.getMessage());
		} finally {
			transport.close();
		}
	}

	public static void sendEmail(String TO, String SUBJECT, String BODY) throws MessagingException {

		String FROM = AppConstants.EMAIL_BITBOTCOINS;

		String SMTP_USERNAME = AppConstants.EMAIL_BITBOTCOINS;
		String SMTP_PASSWORD = AppConstants.PASS_EMAIL_BITBOTCOINS;

		String HOST = AppConstants.MAIL_HOST;

		int PORT = 25;

		Properties props = System.getProperties();
		props.put(AppConstants.MAIL_TRANSPORT_PROTOCOL, AppConstants.MAIL_SMTP);
		props.put(AppConstants.MAIL_SMTP_PORT, PORT);

		props.put(AppConstants.MAIL_SMTP_AUTH, "true");
		props.put(AppConstants.MAIL_STARTLS_ENABLE, "true");
		props.put(AppConstants.MAIL_STARTLS_REQUIRED, "true");

		// try {

		Session session = Session.getDefaultInstance(props);

		MimeMessage msg = new MimeMessage(session);
		Transport transport = null;

		msg.setFrom(new InternetAddress(FROM));
		msg.setRecipient(Message.RecipientType.TO, new InternetAddress(TO));
		msg.setSubject(SUBJECT);
		msg.setContent(BODY, AppConstants.MAIL_BODY_TYPE);

		transport = session.getTransport();

		transport.connect(HOST, SMTP_USERNAME, SMTP_PASSWORD);
		transport.sendMessage(msg, msg.getAllRecipients());
		System.out.println("Email sent!");

		transport.close();

		// } catch (MessagingException e) {

		// e.printStackTrace();
		// }
	}

	public static String buildBody(Transaction transaction, String name, String url, String botName) {

		return "<style>\r\n" + " th{ width:125px;  text-align: center;}\r\n" + " td{ text-align: center;}\r\n"
				+ "</style>\r\n" + "\r\n"
				+ "<img src='https://bitbotcoins.com/wp-content/uploads/brizy/imgs/BitBotCoins_Logo-195x195x23x36x156x126x1637443229.png'  width='120' height='100'/>\r\n"
				+ "<p>Hola " + name + ",</p>\r\n" + "\r\n" + "<p>Se a completado una transaccion nueva del Bitbot "
				+ botName + ".</p>\r\n" + "\r\n" + "<br>  \r\n" + "\r\n"
				+ "<table id='simple_table4' class='display nowrap dataTable dtr-inline collapsed table-striped'>\r\n"
				+ "        <caption><h3>Transaccion</h3></caption>\r\n"
				+ "        <thead style='color: #fff; background-color: #33344b; border-color: #454d55;'>\r\n"
				+ "            <tr>\r\n" + "                <th></th>\r\n" + "                <th>Market</th>\r\n"
				+ "                <th>Buy At</th>\r\n" + "                <th>Sell At</th>\r\n"
				+ "                <th>Cost buy</th>\r\n" + "                <th>Cost sell</th>\r\n"
				+ "                <th>Total</th>\r\n" + "                <th>Moneda</th>\r\n" + "            </tr>\r\n"
				+ "        </thead>\r\n" + "\r\n" + "        <tbody>\r\n" + "\r\n" + "        <tr>\r\n"
				+ "            <td>\r\n" + "                <center><img src='" + url
				+ "'  width='45' height='45'/></center>\r\n" + "            </td>\r\n" + "            <td>"
				+ transaction.getMarketName() + "</td>\r\n" + "            <td style='color:green;'>"
				+ transaction.getBuyAt() + "</td>\r\n" + "            <td style='color:red;'>" + transaction.getSellAt()
				+ "</td>\r\n" + "            <td>" + transaction.getCostBuyAt() + "</td>\r\n" + "            <td>"
				+ transaction.getCostSellAt() + "</td>\r\n" + "            <td><b>" + transaction.getResume()
				+ "</b></td>\r\n" + "            <td>" + transaction.getCurrency() + "</td>\r\n" + "        </tr>\r\n"
				+ "        \r\n" + "        </tbody>\r\n" + "\r\n" + "        </table>\r\n" + "        <br><br>\r\n"
				+ "<a style='text-decoration: none; color:black;' href='https://bitbotcoins.com/'>bitbotcoins.com</a>";
	}

//	public static void print(String text, Console console) {
//		// console.appendText(text);
//		// System.out.println(text);
//	}

	public static void print(String text) {
		System.out.println(text);
	}

//    public static void print(String s)
//    {
//	System.out.println(s);
//	logger.info(s);
//    }

	public static String getDoubleValueFormatted(double value) {
		return String.format("%.8f", value);
	}

	public static double getDoubleFormatted(double value) {
		return Double.parseDouble(String.format("%.8f", value));
	}

	public static String getDoubleValueFormatted(double value, int precision) {
		return String.format("%." + precision + "f", value);
	}

	public static ZonedDateTime now() {
		return ZonedDateTime.now(AppConstants.zone);
	}

	public static String nowFormat() {
		return now().format(AppConstants.normalDateFormat);
	}

	public static String nowFormat(DateTimeFormatter dateTimeFormatter) {
		return now().format(dateTimeFormatter);
	}

	public static long getTimestamp() {
		return Instant.now().toEpochMilli();
	}
}
