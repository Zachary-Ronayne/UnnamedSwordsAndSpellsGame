package zusass.menu.settings;

import zgame.settings.IntTypeSetting;
import zusass.menu.comp.ZusassTextBox;

/** A button for selecting an integer setting */
public class IntSettingsButton extends NumberSettingsButton<Integer>{
	
	/**
	 * Create a new {@link ZusassTextBox} with the given values
	 *
	 * @param x See {@link #getX()}
	 * @param y See {@link #getY()}
	 * @param setting See {@link #setting}
	 * @param name The display text of the setting
	 */
	public IntSettingsButton(double x, double y, IntTypeSetting setting, String name, BaseSettingsMenu menu){
		super(x, y, setting, name, false, menu);
	}
	
	@Override
	public Integer getSettingTextInputValue(){
		return this.getTextAsInt();
	}
	
	@Override
	public String scrollPercentToText(double value){
		return String.valueOf((int)value);
	}
	
}
