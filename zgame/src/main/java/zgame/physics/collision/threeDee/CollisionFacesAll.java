package zgame.physics.collision.threeDee;

import zgame.world.Direction3D;

/** Represents where all faces can collide */
public class CollisionFacesAll implements CollisionFaces{
	
	/** A singleton for where all faces can collide */
	public static final CollisionFacesAll INSTANCE = new CollisionFacesAll();
	
	@Override
	public boolean collides(Direction3D direction){
		return true;
	}
}
