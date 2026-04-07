package tor.strategy.bitbotcoins.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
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
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "Configuration")
public class Configuration implements Serializable {

	private static final long serialVersionUID = 34L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "userId")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "marketName")
	private Market market;

	@OneToMany(mappedBy = "configuration", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Order> orders;

//	@OneToMany(mappedBy = "configuration", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//	private List<StopLost> stopLosts;

	@Column(name = "botName")
	private String botName;

	@Column(name = "demo")
	private boolean demo;

	@Column(name = "activeBot")
	private boolean activeBot;

	@Column(name = "maxNumOrders")
	private int maxNumOrders;

	@Column(name = "maxBidOrder")
	private double maxBidOrder;

	@Column(name = "timeRange")
	private int timeRange;

	@Column(name = "rsiPeriod")
	private int rsiPeriod;

	@Column(name = "rsiBuy")
	private double rsiBuy;

	@Column(name = "rsiSell")
	private double rsiSell;

	@Column(name = "williamsPeriod")
	private int williamsPeriod;

	@Column(name = "williamsBuy")
	private double williamsBuy;// 12

	@Column(name = "williamsSell")
	private double williamsSell;// 16

	@Column(name = "macdFastPeriod")
	private int macdFastPeriod;

	@Column(name = "macdSlowPeriod")
	private int macdSlowPeriod;

	@Column(name = "macdSignalPeriod")
	private int macdSignalPeriod;

	@Column(name = "minGainOrder")
	private double minGainOrder;

	@Column(name = "stopLost")
	private double stopLost;

	@Column(name = "marginOrder")
	private double marginOrder;

	@Column(name = "marginAfterSellOrder")
	private double marginAfterSellOrder;

	@Column(name = "sleepAfterSell")
	private int sleepAfterSell;

	@Column(name = "stopBuy")
	private boolean stopBuy;

	@Column(name = "afterStopLostBuy")
	private Double afterStopLostBuy;

	@Column(name = "afterStopLostSell")
	private Double afterStopLostSell;

	@Column(name = "email")
	private Boolean email;

	@Column(name = "mas")
	private int mas;

	public Configuration(Long id) {
		this.id = id;
	}

	public Configuration(int rsiPeriod, double rsiBuy, double rsiSell, int williamsPeriod, double williamsBuy,
			double williamsSell, int macdFastPeriod, int macdSlowPeriod, int macdSignalPeriod, int timeRange) {
		super();
		this.rsiPeriod = rsiPeriod;
		this.rsiBuy = rsiBuy;
		this.rsiSell = rsiSell;
		this.williamsPeriod = williamsPeriod;
		this.williamsBuy = williamsBuy;
		this.williamsSell = williamsSell;
		this.macdFastPeriod = macdFastPeriod;
		this.macdSlowPeriod = macdSlowPeriod;
		this.macdSignalPeriod = macdSignalPeriod;

		this.timeRange = timeRange;
	}
}
