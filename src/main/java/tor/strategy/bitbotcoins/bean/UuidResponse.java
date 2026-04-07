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
public class UuidResponse
{

    private boolean success;
    private String message;
    private Uuid result;

    public UuidResponse(Uuid result)
    {
	this.result = result;
    }

    public UuidResponse()
    {
    }
}
