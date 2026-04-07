package tor.strategy.bitbotcoins.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author aitor.alcañiz
 */
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "User")
public class User implements Serializable {

	private static final long serialVersionUID = 69L;

	@Id
	@Column(name = "userId")
	private int userId;

	@Column(name = "level")
	private int level;

	@Column(name = "status")
	private String status;

	@Column(name = "endDate")
	private String endDate;

	@Column(name = "apiKey")
	private String apiKey;

	@Column(name = "apiKeySecret")
	private String apiKeySecret;

	@OneToMany(mappedBy = "user")
	private List<Configuration> configuration;

	@Column(name = "email")
	private String email;

	@Column(name = "name")
	private String name;

}
