package zgame.physics.collision.threeDee;

import zgame.world.Direction3D;

/** Represents where no face can collide */
public class CollisionFacesNone implements CollisionFaces{
	
	/** A singleton for where no faces can collide */
	public static final CollisionFacesNone INSTANCE = new CollisionFacesNone();
	
	@Override
	public boolean collides(Direction3D direction){
		return false;
	}
}
