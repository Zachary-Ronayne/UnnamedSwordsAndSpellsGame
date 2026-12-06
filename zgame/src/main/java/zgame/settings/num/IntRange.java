package zgame.settings.num;

/** A {@link NumberRange} for integers */
public class IntRange extends NumberRange<Integer>{
	
	/**
	 * Create a new range
	 * @param min See {@link #min}
	 * @param max See {@link #max}
	 */
	public IntRange(int min, int max){
		super(min, max);
	}
	
	@Override
	public boolean lessThan(Integer n1, Integer n2){
		return n1 < n2;
	}
	
	@Override
	public boolean greaterThan(Integer n1, Integer n2){
		return n1 > n2;
	}
}
