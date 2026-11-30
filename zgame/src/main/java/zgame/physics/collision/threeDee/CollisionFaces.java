package zgame.physics.collision.threeDee;

import zgame.world.Direction3D;

/** An object representing which faces of the 6 axis directions can collide */
public interface CollisionFaces{
	
	/**
	 * @param direction A direction to check
	 * @return true if that face can collide, false otherwise
	 */
	boolean collides(Direction3D direction);
	
}
