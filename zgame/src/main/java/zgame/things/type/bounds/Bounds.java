package zgame.things.type.bounds;

import zgame.physics.ZVector;
import zgame.physics.collision.Collision;

/** An object which has a bounds that can be defined in a vector space */
public interface Bounds<V extends ZVector<V>> extends Shape<V>{
	
	/** @return The minimum coordinate of an axis aligned bounding box containing this bounds */
	V getMinPosition();
	
	/** @return The maximum coordinate of an axis aligned bounding box containing this bounds */
	V getMaxPosition();
	
	/** @return The center coordinate of an axis aligned bounding box containing this bounds */
	V getCenterPosition();
	
	/** @return The coordinate that defines the real position of this bounds */
	V getReferencePosition();
	
	// TODO use the diff of the entity current position and the dims and whatever position it's currently at to find where it should be set
	//		i.e. if setting to bottom center and it stores min position, then subtract current position and bottom center to get an offset to add to the given coordinate
	//		then each entity thing implements the one position method needed for it's bounds type, where that method returns the entity state's position
	
	/**
	 * @param bounds The bounds to check
	 * @return true if the given bounds intersects this at the given position, false otherwise
	 */
	boolean intersectsDimensions(Bounds<V> bounds);
	/**
	 * @param bounds The bounds that does not move during this collision
	 * @return The collision representing how this bounds will need to be moved to no longer be colliding with the given bounds
	 */
	Collision<V> collideDimensions(Bounds<V> bounds);
	
	/** @return A shape representing this bounds */
	ShapedBounds<V> asShapedBoundsDimension();
	
	// TODO does this value need to be defined as a part of entity state?
	
	/** @return The surface area of this hitbox as it moves down */
	double getGravityDragReferenceArea();
}