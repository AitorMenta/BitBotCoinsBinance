package tor.strategy.bitbotcoins.bean;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author aitor.alcañiz
 */
@ToString
@Getter
@Setter
public class Ping implements Serializable
{

    private static final long serialVersionUID = 45L;

    private long serverTime;
}
