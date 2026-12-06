package zgame.settings;

import zgame.settings.num.NumberRange;

import java.util.function.BiConsumer;

/** A {@link Setting} holding a number. See {@link SettingType} */
public abstract class NumberTypeSetting<N extends Number> extends SettingType<N>{
	
	/** The minimum and maximum value this setting can have, or null for no range */
	private final NumberRange<N> range;
	
	/**
	 * Initialize a new number setting.
	 *
	 * @param name See {@link #name}
	 * @param defaultVal See {@link #defaultVal}
	 * @param range See {@link #range}
	 * @param exclusiveGlobal See {@link #exclusiveGlobal}
	 * @param onChange See {@link #onChange}
	 */
	protected NumberTypeSetting(String name, N defaultVal, NumberRange<N> range, boolean exclusiveGlobal, BiConsumer<N, N> onChange){
		super(name, defaultVal, exclusiveGlobal, onChange);
		this.range = range;
	}
	
	@Override
	public N sanitize(N v){
		var r = this.getRange();
		if(r == null) return v;
		else return r.restrict(v);
	}
	
	/** @return See {@link #range} */
	public NumberRange<N> getRange(){
		return this.range;
	}
}
