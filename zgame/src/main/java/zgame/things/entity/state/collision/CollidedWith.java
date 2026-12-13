package zgame.things.entity.state.collision;

import zgame.core.utils.Uuidable;
import zgame.physics.ZVector;
import zgame.things.type.bounds.Bounds;

/**
 * An object representing a thing that was collided with
 *
 * @param moving The object that collided and will move during the collision
 * @param unmoving The  that was collided into, i.e. the object that does not move during the collision
 * @param id The object representing the id of what was collided with
 *
 * @param <T> The type of thing collided with
 * @param <V> The type of dimensions this thing collided with
 */
// TODO what is the T type parameter for
// TODO make better names
public record CollidedWith<T, V extends ZVector<V>>(T moving, Bounds<V> unmoving, Uuidable id){
	
	/**
	 * An object where a generic bounds was interacted with
	 * @param bounds The unmoving bounds the thing collided with
	 */
	public CollidedWith(Bounds<V> bounds){
		this(null, bounds, null);
	}
	
}
