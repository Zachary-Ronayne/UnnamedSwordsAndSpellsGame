package zgame.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import zgame.core.Game;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * An interface to be used for generating settings, should be implemented by an enum.
 * All subclasses of this class must be used before an instance of {@link Settings} or {@link Game} is created,
 * to ensure the static collections holding settings are initialized.
 * The easiest way to do this is to create an empty static init method on each implementation, and call that init method on start up
 * @param <T> The type of data used by the setting
 */
public abstract class SettingType<T>{
	
	/** Mapping a setting type string to the setting */
	public static final Map<String, SettingType<?>> nameMap = new HashMap<>();
	/** Mapping a setting id to the setting */
	public static final Map<Integer, SettingType<?>> idMap = new HashMap<>();
	
	/** The name representing this setting, should be unique from every other setting */
	private final String name;
	/**
	 * The id representing this setting, auto generated.
	 * This id is only for the specific runtime when the program is executed, and is used for efficiently indexing an array.
	 * There is no guarantee that the same id will refer to the same setting on different instances of running the program,
	 * especially when those instances have different amounts of settings
	 */
	private final int id;
	/** The default value of the setting if it hasn't been overridden */
	private final T defaultVal;
	/** true if this setting should only ever be changed globally, never per save file, false otherwise */
	private final boolean exclusiveGlobal;
	/** Functions tp run each time the setting changes, can be an empty list to do nothing on change. First parameter is the old value, second parameter is the new value */
	private final ArrayList<BiConsumer<T, T>> onChange;
	
	/** A setting used to obtain as a generic instance of a setting, mostly used for initialization, and to ensure at least one setting exists */
	public static final SettingType<?> ROOT = new SettingType<>("ROOT", null, true){
		@Override
		public JsonElement toJson(Setting<Object> setting){
			return new JsonPrimitive("");
		}
		@Override
		public Object fromJson(JsonElement e){
			return "";
		}
	};
	
	/**
	 * Initialize a new setting.
	 * Only direct implementations of this class are permitted to create settings, and all settings must be initialized before any instances of {@link Settings} are created
	 * @param name See {@link #name}
	 * @param defaultVal See {@link #defaultVal}
	 */
	protected SettingType(String name, T defaultVal, boolean exclusiveGlobal){
		this(name, defaultVal, exclusiveGlobal, null);
	}
	
	/**
	 * Initialize a new setting.
	 * Only direct implementations of this class are permitted to create settings, and all settings must be initialized before any instances of {@link Settings} are created
	 * @param name See {@link #name}
	 * @param defaultVal See {@link #defaultVal}
	 * @param exclusiveGlobal See {@link #exclusiveGlobal}
	 * @param onChange See {@link #onChange}
	 */
	protected SettingType(String name, T defaultVal, boolean exclusiveGlobal, BiConsumer<T, T> onChange){
		this.name = name;
		this.id = SettingId.next();
		this.defaultVal = defaultVal;
		this.exclusiveGlobal = exclusiveGlobal;
		this.onChange = new ArrayList<>();
		if(onChange != null) this.onChange.add(onChange);
		
		add(this);
	}
	
	/** @return See {@link #name} */
	public String name(){
		return this.name;
	}
	
	/** @return The unique integer id to assign to this {@link SettingType}. Is obtained on init by calling {@link SettingId#next()} */
	public int id(){
		return this.id;
	}
	
	/** @return The default value used by this setting */
	public T getDefault(){
		return this.defaultVal;
	}
	
	/** @return See {@link #exclusiveGlobal} */
	public boolean isExclusiveGlobal(){
		return this.exclusiveGlobal;
	}
	
	/**
	 * A function that should be run any time this setting's value is changed
	 * @param newValue The new value of the setting
	 */
	public void runOnChange(T oldValue, T newValue){
		for(var fun : this.onChange) fun.accept(oldValue, newValue);
	}
	
	/** @param onChange An additional function to run when the setting changes */
	public void registerOnChange(BiConsumer<T, T> onChange){
		if(onChange == null) return;
		this.onChange.add(onChange);
	}
	
	/**
	 * Get the type from the id. Primarily should be used for debugging, or when performance doesn't matter
	 * @param id The id of the setting to get
	 * @return The type, or null if none exists from the origin of this call
	 */
	@SuppressWarnings("unchecked")
	public SettingType<T> getFromId(int id){
		return (SettingType<T>)idMap.get(id);
	}
	
	/**
	 * Get the setting of the given name
	 * @param name The name of the type to load
	 * @return The setting type, or null if none exists
	 */
	@SuppressWarnings("unchecked")
	public static <T> SettingType<T> get(String name){
		return (SettingType<T>)nameMap.get(name);
	}
	
	/**
	 * Create a version of the value for this setting that is valid
	 * @param v The value to sanitize
	 * @return The corrected version of the value, by default directly returns v
	 */
	public T sanitize(T v){
		return v;
	}
	
	/**
	 * Add the given types to the static mapping of all settings.
	 *
	 * @param t The type to add
	 */
	public void add(SettingType<T> t){
		nameMap.put(t.name(), t);
		idMap.put(t.id(), t);
	}
	
	/**
	 * Determine if the given object is the default setting
	 * @param obj The object to check
	 * @return true if it is the default, false otherwise
	 */
	public boolean isDefault(Object obj){
		return Objects.equals(obj, this.getDefault());
	}
	
	/**
	 * Save the value of the given setting of this type to a jason element used for saving
	 * @param setting The setting to convert
	 * @return The Json element to save
	 */
	public abstract JsonElement toJson(Setting<T> setting);
	
	/**
	 * Load the value of this setting from the given Json element
	 * @param e The element to load from
	 * @return The value of the setting
	 */
	public abstract T fromJson(JsonElement e);
	
	/** Calls all core settings classes to ensure they are initialized */
	public static void init(){
		BooleanTypeSetting.init();
		IntTypeSetting.init();
		DoubleTypeSetting.init();
		StringTypeSetting.init();
	}
	
}
