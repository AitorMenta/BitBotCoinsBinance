package tor.strategy.bitbotcoins.motor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author Tor
 */
public class ConexionMYSQL {

	private String bd; // "aitor";
	private String login;// = "root";
	private String password;// = "";
	private String url;// = "jdbc:mysql://localhost:3306/" + bd;
	private Statement query;
	private Connection conn = null;
	private PreparedStatement sentenciaPreparada;

	public ConexionMYSQL(String db, String login, String password, String url) {
		this.bd = db;
		this.login = login;
		this.password = password;
		this.url = url;
	}

	public void conectar() {
		// com.mysql.jdbc.Driver//com.mysql.cj.jdbc.Driver

		try {
			Class.forName("com.mysql.cj.jdbc.Driver").newInstance();
			conn = DriverManager.getConnection(url.concat(bd), login, password);
			if (conn != null) {
				// Help.print("Conexión BD Ok");
			}
		} catch (InstantiationException | IllegalAccessException | ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public boolean isValid(int timeout) throws SQLException {
		return conn.isValid(timeout);
	}

	public boolean isClosed() throws SQLException {
		return conn.isClosed();
	}

	public void desconectar() throws SQLException {
		conn.close();
	}

	public void entradas(String consulta) throws SQLException {
		conn.setAutoCommit(false);

		this.query = conn.createStatement();
		this.query.executeUpdate(consulta);

		conn.commit();
	}

	public ResultSet salidas(String consulta) throws SQLException {
		ResultSet resultado;
		this.query = conn.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
		resultado = this.query.executeQuery(consulta);
		return resultado;
	}

	public void prepararSentencias(String sentencia) throws SQLException {
		this.sentenciaPreparada = conn.prepareStatement(sentencia);

		/**
		 * EJEMPLO PreparedStatement sentenciaPreparada = conn.prepareStatement("update
		 * facturas set serie=? where id=?"); a.prepararSentencias("update alumnos set
		 * nom=? where codigo=?"); PreparedStatement x=a.getSentenciaPreparada();
		 * x.setString(1,"alumnos"); x.setString(2,"6"); x.executeUpdate();
		 */
	}

	public PreparedStatement getSentenciaPreparada() {
		return sentenciaPreparada;
	}
}
