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

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "OrderHistoric")
public class OrderHistoric implements Serializable {

	private static final long serialVersionUID = 34L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "orderId")
	private Long orderId;

	@Column(name = "marketName")
	private String marketName;

	@Column(name = "configurationId")
	private Long configurationId;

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

	@Column(name = "stopLostId")
	private Long stopLostId;

	public OrderHistoric(Order order) {

		this.orderId = order.getId();
		this.marketName = order.getMarketName();
		this.configurationId = order.getConfiguration().getId();
		this.timeRange = order.getTimeRange();
		this.direction = order.getDirection();
		this.status = order.getStatus();
		this.quantity = order.getQuantity();
		this.limit_ = order.getLimit_();
		this.fillQuantity = order.getFillQuantity();
		this.commission = order.getCommission();
		this.proceeds = order.getProceeds();
		this.totals = order.getTotals();
		this.uuid = order.getUuid();
		this.father = order.getFather();
		this.createdAt = order.getCreatedAt();
		this.updatedAt = order.getUpdatedAt();

	}

	public Order getOrder(Configuration configuration) {

		return new Order(this.orderId, this.marketName, this.timeRange, this.direction, this.status, this.quantity,
				this.fillQuantity, this.limit_, this.commission, this.proceeds, this.totals, this.uuid, this.father,
				this.updatedAt, this.createdAt, configuration, false);
	}

//	public Order getOrder(Configuration configuration) {
//
//		return new Order(this.orderId, this.marketName, this.timeRange, this.direction, this.status, this.quantity,
//				this.fillQuantity, this.limit_, this.commission, this.proceeds, this.totals, this.uuid, this.father,
//				this.updatedAt, this.createdAt, configuration);
//	}
}
