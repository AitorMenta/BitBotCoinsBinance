package tor.strategy.bitbotcoins.bean;

public class UserMemberShip {

	private int user_id;
	private int membership_id;
	private String status;
	private String enddate;
	private int ID;
	private String email;
	private String name;

//	public UserMemberShip(int user_id, int membership_id, String status, String enddate, int ID) {
//		super();
//		this.user_id = user_id;
//		this.membership_id = membership_id;
//		this.status = status;
//		this.enddate = enddate;
//		this.ID = ID;
//	}

	public UserMemberShip(int user_id, int membership_id, String status, String enddate, String email, String name) {
		super();
		this.user_id = user_id;
		this.membership_id = membership_id;
		this.status = status;
		this.enddate = enddate;
		this.email = email;
		this.name = name;
	}

	public int getUser_id() {
		return user_id;
	}

	public void setUser_id(int user_id) {
		this.user_id = user_id;
	}

	public int getMembership_id() {
		return membership_id;
	}

	public void setMembership_id(int membership_id) {
		this.membership_id = membership_id;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getEnddate() {
		return enddate;
	}

	public void setEnddate(String enddate) {
		this.enddate = enddate;
	}

	public int getID() {
		return ID;
	}

	public void setID(int iD) {
		ID = iD;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
