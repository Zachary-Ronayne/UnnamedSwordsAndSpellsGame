package zgame.physics.collision.threeDee;

import zgame.world.Direction3D;

import java.util.Arrays;

/** Ab object tracking a separate flag for each collision face */
public class CollisionFacesPer implements CollisionFaces{
	
	/**
	 * The faces of this that will collide, indexed using {@link Direction3D}, true for allowing collision, false for no collision
	 */
	private final boolean[] collisionFaces;
	
	/** A new {@link CollisionFaces} where all faces initially will collide */
	public CollisionFacesPer(){
		this.collisionFaces = new boolean[]{true, true, true, true, true, true};
	}
	
	@Override
	public boolean collides(Direction3D direction){
		return this.collisionFaces[direction.i()];
	}
	
	/**
	 * @param direction The direction to set
	 * @param collides true if it should collide, false otherwise
	 */
	public void set(Direction3D direction, boolean collides){
		this.collisionFaces[direction.i()] = collides;
	}
	
	/**
	 * @param collides true if it all faces should collide, false if no faces should collide
	 */
	public void setAll(boolean collides){
		Arrays.fill(this.collisionFaces, collides);
	}
	
}
