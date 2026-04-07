package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author aitor.alcañiz
 */
@NoArgsConstructor
@ToString
@Getter
@Setter
public class OrderBean implements Serializable {
	private static final long serialVersionUID = 4567L;

	private String id;
	private String marketSymbol;
	private String direction;
	private String type;
	private Double quantity;
	private Double limit;
	private Double ceiling;
	private String timeInForce;
	private String clientOrderId;
	private Double fillQuantity;
	private Double commission;
	private Double proceeds;
	private String status;
	private String createdAt;
	private String updatedAt;
	private String closedAt;
	private Boolean useAwards;

	public OrderBean(OrderBean order) {
		this.id = order.getId();
		this.marketSymbol = order.getMarketSymbol();
		this.direction = order.getDirection();
		this.type = order.getType();
		this.quantity = order.getQuantity();
		this.limit = order.getLimit();
		this.ceiling = order.getCeiling();
		this.timeInForce = order.getTimeInForce();
		this.clientOrderId = order.getClientOrderId();
		this.fillQuantity = order.getFillQuantity();
		this.commission = order.getCommission();
		this.proceeds = order.getProceeds();
		this.status = order.getStatus();
		this.createdAt = order.getCreatedAt();
		this.updatedAt = order.getUpdatedAt();
		this.closedAt = order.getClosedAt();
	}

	public OrderBean(String id, String marketSymbol, String direction, String type, Double quantity, Double limit,
			Double ceiling, String timeInForce, String clientOrderId, Double fillQuantity, Double commission,
			Double proceeds, String status, String createdAt, String updatedAt, String closedAt) {
		this.id = id;
		this.marketSymbol = marketSymbol;
		this.direction = direction;
		this.type = type;
		this.quantity = quantity;
		this.limit = limit;
		this.ceiling = ceiling;
		this.timeInForce = timeInForce;
		this.clientOrderId = clientOrderId;
		this.fillQuantity = fillQuantity;
		this.commission = commission;
		this.proceeds = proceeds;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.closedAt = closedAt;
	}
}
