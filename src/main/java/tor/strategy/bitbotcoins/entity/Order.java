package tor.strategy.bitbotcoins.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import tor.strategy.bitbotcoins.bean.OrderBean;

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
@Table(name = "Orders")
public class Order implements Serializable {

	private static final long serialVersionUID = 34L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "marketName")
	private String marketName;

	@Column(name = "timeRange")
	private int timeRange;

	@Column(name = "direction")
	private String direction;

	@Column(name = "status")
	private String status;

	@Column(name = "quantity")
	private Double quantity;

	@Column(name = "fillQuantity")
	private Double fillQuantity;

	@Column(name = "limit_")
	private Double limit_;

	@Column(name = "commission")
	private Double commission;

	@Column(name = "proceeds")
	private Double proceeds;

	@Column(name = "totals")
	private Double totals;

	@Column(name = "uuid")
	private String uuid;

	@Column(name = "father")
	private String father;

	@Column(name = "updatedAt")
	private String updatedAt;

	@Column(name = "createdAt")
	private String createdAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "configurationId", referencedColumnName = "id")
	private Configuration configuration;

	@Column(name = "toSell")
	private boolean toSell;

	public void map(OrderBean order) {

		this.uuid = order.getId();

		this.marketName = order.getMarketSymbol();
		this.direction = order.getDirection();

		this.quantity = order.getQuantity();
		this.limit_ = order.getLimit();

		this.fillQuantity = order.getFillQuantity();
		this.commission = order.getCommission();
		this.proceeds = order.getProceeds();
		this.status = order.getStatus();
		this.createdAt = order.getCreatedAt();
		this.updatedAt = order.getUpdatedAt();
//		this.closedAt = order.getClosedAt();

	}

	public OrderBean getOrderBean() {

		return new OrderBean(uuid, marketName, direction, null, quantity, limit_, null, null, null, fillQuantity,
				commission, proceeds, status, createdAt, updatedAt, null);
	}

	public Order(OrderBean order, String marketName, int timeRange, String uuid, Double totals, String father) {

		this.marketName = marketName;
		this.uuid = uuid;
		this.totals = totals;
		this.father = father;
		this.timeRange = timeRange;

		this.direction = order.getDirection();
		this.quantity = order.getQuantity();
		this.limit_ = order.getLimit();

		this.fillQuantity = order.getFillQuantity();
		this.commission = order.getCommission();
		this.proceeds = order.getProceeds();
		this.status = order.getStatus();
		this.createdAt = order.getCreatedAt();
		this.updatedAt = order.getUpdatedAt();

	}

	public Order(Long id, String marketName, int timeRange, String direction, String status, Double quantity,
			Double fillQuantity, Double limit_, Double commission, Double proceeds, Double totals, String uuid,
			String father, String updatedAt, String createdAt, Configuration configuration) {
		super();
		this.id = id;
		this.marketName = marketName;
		this.timeRange = timeRange;
		this.direction = direction;
		this.status = status;
		this.quantity = quantity;
		this.fillQuantity = fillQuantity;
		this.limit_ = limit_;
		this.commission = commission;
		this.proceeds = proceeds;
		this.totals = totals;
		this.uuid = uuid;
		this.father = father;
		this.updatedAt = updatedAt;
		this.createdAt = createdAt;
		// this.configuration = new Configuration(configuration.getId());
		this.configuration = configuration;
	}
}
