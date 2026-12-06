package zusass.setting;

import zgame.settings.IntTypeSetting;
import zgame.settings.num.IntRange;

public class ZusassSettingI extends IntTypeSetting{
	
	public static final ZusassSettingI Z_TEST = new ZusassSettingI("Z_TEST", 88, new IntRange(-100, 230), false);
	public static final ZusassSettingI Z_TEST_2 = new ZusassSettingI("Z_TEST_2", 4, null, false);
	
	/**
	 * Create an integer setting for the Zusass game
	 * @param name{@link #name}
	 * @param defaultVal {@link #defaultVal}
	 * @param range {@link #range}
	 * @param exclusiveGlobal See {@link #exclusiveGlobal}
	 */
	protected ZusassSettingI(String name, int defaultVal, IntRange range, boolean exclusiveGlobal){
		super(name, defaultVal, range, exclusiveGlobal);
	}
	
	/** A dummy method to allow this class to be called on start up, so that its static members are initialized */
	public static void init(){
	}
	
}
