package zgame.things.core.state;

// TODO adjust all uses to have a type parameter
/** The base object representing a game thing's state */
public abstract class GameThingState<T extends GameThingState<T>>{
	
	// TODO make all things implement this, it will need to copy over all fields as needed
	
	/**
	 * Copy the values from the given state to this state
	 *
	 * @param source The state to copy data from
	 */
	public void copyState(T source){
		// TODO figure out what processing should be here
	}
	
}
