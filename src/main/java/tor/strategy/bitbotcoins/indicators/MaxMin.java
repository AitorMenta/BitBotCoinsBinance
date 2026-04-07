package tor.strategy.bitbotcoins.indicators;

/**
 *
 * @author aitor.alcañiz
 */
public class MaxMin
{

    public double max;
    public double min;

    public MaxMin()
    {
	this.max = -1.0;
	this.min = 9999999.0;
    }

    public MaxMin(double max, double min)
    {
	this.max = max;
	this.min = min;
    }
}
