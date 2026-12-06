package zgame.settings.num;

/** A {@link NumberRange} for doubles */
public class DoubleRange extends NumberRange<Double>{
	
	/**
	 * Create a new range
	 * @param min See {@link #min}
	 * @param max See {@link #max}
	 */
	public DoubleRange(double min, double max){
		super(min, max);
	}
	
	@Override
	public boolean lessThan(Double n1, Double n2){
		return n1 < n2;
	}
	
	@Override
	public boolean greaterThan(Double n1, Double n2){
		return n1 > n2;
	}
}
