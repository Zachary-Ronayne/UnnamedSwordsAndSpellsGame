package zgame.settings.num;

/** Represents a range that a number is allowed to be in */
public abstract class NumberRange<N extends Number>{
	
	/** The minimum value this can have, or null for no minimum */
	private final N min;
	/** The maximum value this can have, or null for no maximum */
	private final N max;
	
	public NumberRange(N min, N max){
		if(min == null) throw new IllegalArgumentException("A number range cannot have a null minimum");
		if(max == null) throw new IllegalArgumentException("A number range cannot have a null maximum");
		
		this.min = min;
		this.max = max;
	}
	
	/**
	 * Keep the given number inside this range
	 * @param v The number to restrict
 	 * @return The restricted number
	 */
	public N restrict(N v){
		var min = this.getMin();
		var max = this.getMax();
		if(this.lessThan(v, min)) v = min;
		if(this.greaterThan(v, max)) v = max;
		return v;
	}
	
	/** @return See {@link #min} */
	public N getMin(){
		return this.min;
	}
	
	/** @return See {@link #max} */
	public N getMax(){
		return this.max;
	}
	
	/**
	 * @param n1 The first number
	 * @param n2 The second number
	 * @return true if n1 is less than n2, false otherwise
	 */
	public abstract boolean lessThan(N n1, N n2);
	/**
	 * @param n1 The first number
	 * @param n2 The second number
	 * @return true if n1 is greater than n2, false otherwise
	 */
	public abstract boolean greaterThan(N n1, N n2);
	
}
