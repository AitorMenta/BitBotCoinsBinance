package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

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
@Getter
@Setter
@ToString
public class Balance implements Serializable {

	private static final long serialVersionUID = 45645L;

	private String currencySymbol;
	private double total;
	private double available;
	private String updatedAt;

}
