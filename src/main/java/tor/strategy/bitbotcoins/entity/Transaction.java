package tor.strategy.bitbotcoins.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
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
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table(name = "Transaction")
public class Transaction implements Serializable {
	private static final long serialVersionUID = -5574463211319702205L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "marketName")
	private String marketName;

	@Column(name = "configurationId")
	private Long configurationId;

	@Column(name = "buyAt")
	private double buyAt;

	@Column(name = "sellAt")
	private double sellAt;

	@Column(name = "costBuyAt")
	private double costBuyAt;

	@Column(name = "costSellAt")
	private double costSellAt;

	@Column(name = "resume")
	private double resume;

	@Column(name = "currency")
	private String currency;

	@Column(name = "createdAt")
	private String createdAt;

}
