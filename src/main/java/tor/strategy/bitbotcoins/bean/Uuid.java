package tor.strategy.bitbotcoins.bean;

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
public class Uuid
{

    private String uuid;

    public Uuid(String uuid)
    {
	this.uuid = uuid;
    }

    public Uuid()
    {
	this.uuid = "";
    }
}
