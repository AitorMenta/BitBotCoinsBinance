package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author aitor.alcañiz
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MarketInfoBean implements Serializable {

	private static final long serialVersionUID = 4265L;

	private String MarketName;
	private double Last;
	private double TimeStamp;

}
