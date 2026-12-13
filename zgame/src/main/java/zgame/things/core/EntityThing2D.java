package zgame.things.core;

import zgame.core.Game;
import zgame.core.annotations.PackagePrivate;
import zgame.core.graphics.Renderer;
import zgame.core.utils.ZRect2D;
import zgame.physics.V2D;
import zgame.physics.ZVector;
import zgame.things.entity.state.EntityState;
import zgame.things.entity.state.collision.CollisionUpdate;
import zgame.things.entity.state.EntityState2D;
import zgame.things.type.bounds.twoDee.bounds.Bounds2D;

/**
 * An {@link EntityThing} in 2D
 */
public abstract class EntityThing2D extends EntityThing<V2D> implements Bounds2D{
	
	// issue#21 allow for multiple hitboxes, so a hitbox for collision and one for rendering, and one for hit detection
	
	/**
	 * Create a new empty entity at (0, 0) with a mass of 100
	 */
	public EntityThing2D(){
		this(0, 0);
	}
	
	/**
	 * Create a new empty entity with a mass of 100
	 *
	 * @param x The x coordinate of the entity
	 * @param y The y coordinate of the entity
	 */
	public EntityThing2D(double x, double y){
		this(x, y, 100);
	}
	
	/**
	 * Create a new empty entity
	 *
	 * @param x The x coordinate of the entity
	 * @param y The y coordinate of the entity
	 * @param mass The initial mass of the entity
	 */
	public EntityThing2D(double x, double y, double mass){
		super(mass);
		this.initPosition(new V2D(x, y));
	}
	
	@Override
	protected EntityState<V2D> initEntityState(V2D zeroVector, double gravityAcceleration, double clampVelocity){
		return new EntityState2D(this, zeroVector, gravityAcceleration, clampVelocity){};
	}
	
	@Override
	public void touchWall(CollisionUpdate<V2D> collision){
		super.touchWall(collision);
		// TODO test this formally and make sure this new approach makes sense
//		this.setHorizontalVel(-this.getHorizontalVel() * result.material().getWallBounce() * this.getMaterial().getWallBounce());
		this.scaleVelocity(-1 * collision.material().getWallBounce() * this.getMaterial().getWallBounce());
	}
	
	@Override
	public void checkEntityCollisionDimension(EntityThing<V2D> entity, double dt){
		super.checkEntityCollisionDimension(entity, dt);
		this.checkEntityCollision((EntityThing2D)entity, dt);
	}
	
	/**
	 * Called each this {@link EntityThing} has its entity collision handled.
	 * Does nothing by default, override to add custom behavior
	 *
	 * @param entity The entity that was collided with this entity
	 * @param dt The amount of time, in seconds, which passed in the tick where this collision took place
	 */
	public void checkEntityCollision(EntityThing2D entity, double dt){
		// TODO implement entity collision? should this just call the collide method on the bounds
	}
	
	
	@Override
	public V2D zeroVector(){
		return new V2D();
	}
	
	/** @return The velocity of this {@link EntityThing} on the x axis */
	public double getVX(){
		return this.getVelocity().getX();
	}
	
	/** @return The velocity of this {@link EntityThing} on the y axis */
	public double getVY(){
		return this.getVelocity().getY();
	}
	
	@Override
	public double getHorizontalVel(){
		return this.getVX();
	}
	
	@Override
	public double getVerticalVel(){
		return this.getVY();
	}
	
	@Override
	public double getGravityAcceleration(){
		return 800;
	}
	
	@Override
	public boolean shouldRender(Renderer r){
		// TODO implement properly, for now always rendering
//		return Game.get().getWindow().gameBoundsInScreen(this.getRectBounds());
		return true;
	}
	
	/**
	 * Center the camera of the given {@link Game} to the center of this object
	 */
	public void centerCamera(){
		var center = this.getCenterPosition();
		Game.get().centerCamera(center.getX(), center.getY());
	}
	
	@Override
	@PackagePrivate
	final <V extends  ZVector<V>> void onThingRoomAdd(Room<V> to){
		this.onRoomAdd((Room2D)to);
	}
	
	/**
	 * Run when this thing enters a room, does nothing by default, provide custom implementation for behavior
	 * @param to The room this was added to
	 */
	public void onRoomAdd(Room2D to){}
	
	// TODO potentially move this to an abstract get bounds method
	public ZRect2D getRectBounds(){
		var pos = this.getMinPosition();
		var dims = this.getDimensions();
		return new ZRect2D(pos.getX(), pos.getY(), dims.getWidth(), pos.getHeight());
	}
	
}
