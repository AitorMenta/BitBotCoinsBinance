package tor.strategy.bitbotcoins.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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
@Table(name = "Market")
public class Market implements Serializable {

	private static final long serialVersionUID = 66L;

	@Id
	@Column(name = "marketName")
	private String marketName;

	@Column(name = "marketCurrency")
	private String marketCurrency;

	@Column(name = "baseCurrency")
	private String baseCurrency;

	@Column(name = "minTradeSize")
	private double minTradeSize;

	@Column(name = "isActive")
	private boolean isActive;

	@Column(name = "logoUrl")
	private String logoUrl;

	// @OneToOne(mappedBy = "market", cascade = CascadeType.ALL, fetch =
	// FetchType.LAZY, optional = true)
	// private Configuration configuration;
	@OneToMany(mappedBy = "market", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Configuration> configuration;

	
	
	public Market(String marketName, String marketCurrency, String baseCurrency, double minTradeSize,
			boolean isActive) {
		super();
		this.marketName = marketName;
		this.marketCurrency = marketCurrency;
		this.baseCurrency = baseCurrency;
		this.minTradeSize = minTradeSize;
		this.isActive = isActive;
	}



	public Market(String marketName, String marketCurrency, String baseCurrency, double minTradeSize, boolean isActive,
			String logoUrl) {
		super();
		this.marketName = marketName;
		this.marketCurrency = marketCurrency;
		this.baseCurrency = baseCurrency;
		this.minTradeSize = minTradeSize;
		this.isActive = isActive;
		this.logoUrl = logoUrl;

	}
}
