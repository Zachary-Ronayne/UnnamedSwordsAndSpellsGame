package zgame.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import zgame.core.Game;
import zgame.settings.num.IntRange;

import java.util.function.BiConsumer;

/** A {@link Setting} holding an integer See {@link SettingType} */
public class IntTypeSetting extends NumberTypeSetting<Integer>{
	
	public static final IntTypeSetting FPS_LIMIT = new IntTypeSetting("FPS_LIMIT", 100, new IntRange(1, 300), false, (oldD, newD) -> Game.get().setMaxFps(newD));
	
	/**
	 * Initialize a new int setting.
	 * @param name See {@link #name}
	 * @param defaultVal See {@link #defaultVal}
	 * @param range See {@link #range}
	 * @param exclusiveGlobal See {@link #exclusiveGlobal}
	 */
	protected IntTypeSetting(String name, int defaultVal, IntRange range, boolean exclusiveGlobal){
		this(name, defaultVal, range, exclusiveGlobal, null);
	}
	
	/**
	 * Initialize a new int setting.
	 * @param name See {@link #name}
	 * @param defaultVal See {@link #defaultVal}
	 * @param range See {@link #range}
	 * @param exclusiveGlobal See {@link #exclusiveGlobal}
	 * @param onChange See {@link #onChange}
	 */
	protected IntTypeSetting(String name, int defaultVal, IntRange range, boolean exclusiveGlobal, BiConsumer<Integer, Integer> onChange){
		super(name, defaultVal, range, exclusiveGlobal, onChange);
	}
	
	@Override
	public JsonElement toJson(Setting<Integer> setting){
		return new JsonPrimitive(setting.get());
	}
	
	@Override
	public Integer fromJson(JsonElement e){
		try{
			return e.getAsInt();
		} catch(Exception ex){
			return this.getDefault();
		}
	}
	
	/** A dummy method to allow this class to be called on start up, so that its static members are initialized */
	public static void init(){
	}
	
}
