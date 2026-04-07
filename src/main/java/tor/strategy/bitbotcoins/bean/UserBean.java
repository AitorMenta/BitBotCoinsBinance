package tor.strategy.bitbotcoins.bean;

public class UserBean {

	private int id;
	private String display_name;
	private String user_email;

	public UserBean(int id, String display_name, String user_email) {
		super();
		this.id = id;
		this.display_name = display_name;
		this.user_email = user_email;
	}

	public int getID() {
		return id;
	}

	public void setID(int id) {
		this.id = id;
	}

	public String getDisplay_name() {
		return display_name;
	}

	public void setDisplay_name(String display_name) {
		this.display_name = display_name;
	}

	public String getUser_email() {
		return user_email;
	}

	public void setUser_email(String user_email) {
		this.user_email = user_email;
	}
}
