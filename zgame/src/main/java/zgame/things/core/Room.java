package zgame.things.core;

import java.util.ArrayList;
import java.util.List;

import zgame.core.GameTickable;
import zgame.core.annotations.PackagePrivate;
import zgame.core.graphics.Renderer;
import zgame.core.utils.ClassMappedList;
import zgame.core.utils.NotNullList;
import zgame.physics.ZVector;
import zgame.physics.material.Material;
import zgame.things.core.state.Stateable;
import zgame.things.entity.state.collision.CollidedWith;
import zgame.things.entity.state.collision.CollisionUpdate;
import zgame.things.type.bounds.Bounds;

/**
 * An object which represents a location in a game, i.e. something that holds the player, NPCs, the tiles, etc.
 *
 * @param <V> The vectors used by entities in this room
 */
public abstract class Room<V extends ZVector<V>> extends GameThing implements Bounds<V>{
	
	/** All the things in this room */
	private final ClassMappedList thingsMap;
	
	/** All of the {@link GameThing} objects which will be removed on the next game tick */
	private final List<GameThing> thingsToRemove;
	
	/** A list of things to do the next time this room is ticked. Once the tick happens, this list will be emptied */
	private final List<Runnable> nextTickFuncs;
	
	/** The type of entities used by this room */
	private final Class<EntityThing<V>> entityClass;
	/** The type of bounds used by this room */
	private final Class<Bounds<V>> boundsClass;
	
	/**
	 * Create a new empty {@link Room}
	 */
	public Room(){
		this.entityClass = this.initEntityClass();
		this.boundsClass = this.initBoundsType();
		
		this.thingsMap = new ClassMappedList();
		this.thingsMap.addClass(GameThing.class);
		this.thingsMap.addClass(this.boundsClass);
		this.thingsMap.addClass(GameTickable.class);
		this.thingsMap.addClass(this.entityClass);
		this.thingsMap.addClass(Stateable.class);
		
		this.thingsToRemove = new ArrayList<>();
		this.nextTickFuncs = new ArrayList<>();
	}
	
	@Override
	public void destroy(){
		var things = this.getThings();
		for(int i = 0; i < things.size(); i++) things.get(i).destroy();
	}
	
	/** @return See {@link #thingsMap} */
	public ClassMappedList getAllThings(){
		return this.thingsMap;
	}
	
	// TODO consider a better way of handling type parameters for objects in the class map
	/** @return A list of all the things in this room. This is the actual collection holding the things, not a copy. Do not directly update the state of this collection */
	private NotNullList<GameThing> getThings(){
		return getThingsForClass(GameThing.class);
	}
	
	// TODO is this necessary now?
	/** @return Same as {@link #getThings()}, but must provide a type for java weirdness */
	@SuppressWarnings("unchecked")
	private <T extends GameThing> NotNullList<GameThing> getThingsForClass(Class<T> clazz){
		return (NotNullList<GameThing>)(this.thingsMap.get(clazz));
	}
	
	/** @return A list of all the entities in this room. This is the actual collection holding the things, not a copy. Do not directly update the state of this collection */
	@PackagePrivate
	NotNullList<EntityThing<V>> getClassEntities(){
		return this.thingsMap.get(this.entityClass);
	}
	
	/**
	 * @param uuid The uuid of the entity to get
	 * @return The entity, or null if no entity with that uuid exists in this room
	 */
	public EntityThing<V> getEntity(String uuid){
		return this.thingsMap.getMap(this.entityClass).get(uuid);
	}
	
	/** @return All the tickable things in this room. This is the actual collection holding the things, not a copy. Do not directly update the state of this collection */
	public NotNullList<GameTickable> getTickableThings(){
		return this.thingsMap.get(GameTickable.class);
	}
	
	/** @return All the things in this room which use state. This is the actual collection holding the things, not a copy. Do not directly update the state of this collection */
	public NotNullList<Stateable> getStateThings(){
		return this.thingsMap.get(Stateable.class);
	}
	
	/** @return All the bounded things in this room. This is the actual collection holding the things, not a copy. Do not directly update the state of this collection */
	public NotNullList<Bounds<V>> getBoundsThings(){
		return this.thingsMap.get(this.boundsClass);
	}
	
	/** @return The type of bounds used in this room. Used only for initialization, should always return a constant value */
	public abstract Class<Bounds<V>> initBoundsType();
	
	/** @return The type of entities used in this room. Used only for initialization, should always return a constant value */
	public abstract Class<EntityThing<V>> initEntityClass();
	
	// TODO consider if initial coordinates should be set when adding a thing to a room or not
	/**
	 * Add a {@link GameThing} to this {@link Room}
	 *
	 * @param thing The {@link GameThing} to add
	 */
	public void addThing(GameThing thing){
		this.thingsMap.add(thing);
		thing.onThingRoomAdd(this);
	}
	
	// TODO make this happen using current and next
	/**
	 * Remove a {@link GameTickable} from this {@link Room} on the next tick
	 *
	 * @param thing The {@link GameTickable} to remove
	 */
	public final void removeThing(GameThing thing){
		this.thingsToRemove.add(thing);
	}
	
	/**
	 * Compute the collisions the given {@link EntityThing} will encounter in this room, i.e. find all the things that will cause a collision to happen
	 *
	 * @param obj The object to collide
	 * @return The {@link CollisionUpdate}s representing the collisions needed
	 */
	public abstract List<CollisionUpdate<V>> collideInsideDimensions(EntityThing<V> obj);
	
	/**
	 * Compute a collision update for the given moving bounds colliding with the given unmoving bounds representing a static non-identifiable object
	 * @param moving The bounds that can move as a result of the collision
	 * @param unmoving The bounds that will not move
	 * @param unmovingMaterial The material of the bounds that will not move
	 * @return The resulting update
	 */
	protected CollisionUpdate<V> computeStaticCollision(Bounds<V> moving, Bounds<V> unmoving, Material unmovingMaterial){
		// TODO should this method move out of room?
		var collidedWith = new CollidedWith<>(unmoving);
		var collision = unmoving.collideWithDimensions(moving);
		return new CollisionUpdate<>(collision, moving, collidedWith, unmovingMaterial);
	}
	
	/**
	 * Collide the given {@link EntityThing} with the entities in the given room
	 *
	 * @param checkEntity The entity to check collision for
	 * @param dt The amount of time, in seconds, which passed in the tick where this collision took place
	 */
	public List<CollisionUpdate<V>> checkEntityCollisions(EntityThing<V> checkEntity, double dt){
		// issue#21 make this more efficient by reducing redundant checks, and not doing the same collision calculation for each pair of entities
		// Probably just rewrite the actual entity collision outside on intersection, the commented out code is copied and modified from the EntityThing class, which was originally just for 2D
		// TODO probably can implement entity collision properly with using the state system, will need to call computeCollision
		
		// Check any stored entities, and remove them if they are not intersecting or are not in the room
//		ArrayList<String> toRemove = new ArrayList<>(checkEntity.collidingUuids.size());
//		for(String eUuid : checkEntity.collidingUuids){
//			var e = room.getEntity(eUuid);
//			if(e == null || !checkEntity,get().intersects(e.get())) toRemove.add(eUuid);
//		}
//		for(String uuid : toRemove){
//			checkEntity.collidingUuids.remove(uuid);
//
//			// Set the velocity so that it will move the entity an amount to cancel out the current force applied on the next tick, then remove the force on the next tick
//			var removed = checkEntity.removeForce(uuid);
//			if(removed != null) checkEntity.addVelocity(removed.scale(-dt / checkEntity.getMass()));
//		}
		// Get all entities
		var entities = this.getClassEntities();
		
		// Iterate through all entities, ignoring the given entity, and find the ones intersecting the given entity
		for(int i = 0; i < entities.size(); i++){
			var e = entities.get(i);
			if(e == checkEntity || e.isNoClip() || !checkEntity.intersectsDimensions(e)) continue;
			checkEntity.checkEntityCollisionDimension(e, dt);

			// TODO make a real attempt at entity collision again
//			// If they intersect, determine the force they should have against each other, and apply it to both entities
//			String eUuid = e.getUuid();
//			ZPoint checkEntityP = new ZPoint(checkEntity.centerX(), checkEntity.maxY());
//			ZPoint eP = new ZPoint(e.centerX(), e.maxY());
//			// Find the distance between the center bottom of the entities, to determine how much force should be applied
//			double dist = checkEntityP.distance(eP);
//
//			// Find a distance where, if the bottom centers of the entities are further than checkEntity distance, they are definitely not intersecting
//			double maxDist = (checkEntity.getWidth() + checkEntity.getHeight() + e.getWidth() + e.getHeight()) * .5;
//			// The maximum amount of force that can be applied
//			double maxMag = (checkEntity.getForce().getMagnitude() + e.getForce().getMagnitude());
//
//			// In the equation f(x) = mx^2 + b, so that f(x) = 0 is the maximum amount of force, and 0 = mx^2 + b is the maximum distance to use
//			double b = maxMag;
//			double m = b / (maxDist * maxDist);
//
//			// Use that equation to find the force
//			double mag = m * dist * dist + b;
//			double angle = ZMath.lineAngle(eP.getX(), eP.getY(), checkEntityP.getX(), checkEntityP.getY());
//
//			// Find the initial amount of force to set
//			ZVector newForce = new ZVector(angle, mag, false);
//
//			// Apply most of the force as the x component, and less as the y component
//			newForce = new ZVector(newForce.getX(), newForce.getY() * 0.1);
//
//			//issue#21
//
//			// Try keeping track of the total velocity an entity collision has added to another entity, and then remove that much velocity when the entities stop colliding
//
//			// If that amount of force would move the entity too far away, set it so that the entities will only be touching on the next tick
//			// double xForce = newForce.getX();
//			// double xMoved = xForce / checkEntity.getMass() * dt * dt;
//			// double xDiff;
//			// if(checkEntity.getX() < e.getX()) xDiff = Math.abs(checkEntity.getX() + checkEntity.getWidth() - e.getX());
//			// else xDiff = Math.abs(e.getX() + e.getWidth() - checkEntity.getX());
//			// if(ZMath.sameSign(xMoved, xDiff) && Math.abs(xMoved) > xDiff){
//			// 	double newMoved = xMoved < 0 ? -xDiff : xDiff;
//			// 	newForce = new ZVector(newMoved / (dt * dt) * checkEntity.getMass(), newForce.getY());
//			// }
//
//			double limit = 10000;
//			if(newForce.getX() > limit) newForce = new ZVector(limit, newForce.getY());
//			else if(newForce.getX() < -limit) newForce = new ZVector(-limit, newForce.getY());
//
//			// Apply the force to both entities, not just the given entity
//			checkEntity.setForce(eUuid, newForce);
//			checkEntity.collidingUuids.add(eUuid);
//			e.setForce(checkEntity.getUuid(), newForce.scale(-1));
//			e.collidingUuids.add(checkEntity.getUuid());
			// TODO call the generic bounds and or entity collide method?
		}
		
		return List.of();
	}
	
	/**
	 * Make something happen to this {@link GameThing} the next time it is ticked
	 *
	 * @param r The function to run
	 */
	public void onNextTick(Runnable r){
		this.nextTickFuncs.add(r);
	}
	
	/**
	 * Update this {@link Room}
	 *
	 * @param dt The amount of time passed in this update
	 */
	public void tick(double dt){
		// Update all updatable objects
		var tickable = this.getTickableThings();
		for(int i = 0; i < tickable.size(); i++){
			var t = tickable.get(i);
			t.tick(dt);
		}
		
		// Check the collisions for entities
		var entities = this.getClassEntities();
		for(int i = 0; i < entities.size(); i++){
			// Skip if entity has no collision
			var e = entities.get(i);
			if(e.isNoClip()) continue;
			
			// Check entity collision
			e.collide(this.checkEntityCollisions(e, dt));
			
			// TODO maybe make this two separate method calls
			// Check for tile and boundary collisions
			e.collide(this.collideInsideDimensions(e));
		}
		
		// TODO consolidate this to the current and next state system
		// Remove all things that need to be removed
		for(var thing : this.thingsToRemove) this.tickRemoveThing(thing);
		this.thingsToRemove.clear();
		
		// TODO consolidate this to the current and next state system
		// Run any functions which need to happen
		for(int i = 0; i < this.nextTickFuncs.size(); i++) this.nextTickFuncs.get(i).run();
		this.nextTickFuncs.clear();
		
		// Move all things to the next state
		for(var thing : this.getStateThings()){
			thing.updateState();
		}
	}
	
	// TODO move this concept of removing on the tick to the state system
	/**
	 * Called each time a thing is removed via {@link #tick(double)}, i.e. the thing was added to {@link #thingsToRemove}, and now it's being removed
	 *
	 * @param thing The thing to remove
	 */
	private void tickRemoveThing(GameThing thing){
		this.thingsMap.remove(thing);
		thing.onRoomRemove();
	}
	
	/**
	 * Draw this {@link Room} to the given {@link Renderer}
	 *
	 * @param r The {@link Renderer} to draw this {@link Room} on
	 */
	public void render(Renderer r){
		// Draw all the things
		var things = this.getThings();
		for(int i = 0; i < things.size(); i++) things.get(i).renderWithCheck(r);
	}
	
	/**
	 * Determine if the given {@link GameThing} is allowed to enter this {@link Room} using a {@link Door}
	 *
	 * @param thing The thing to check for
	 * @return true if it can enter, false otherwise. Always true by default, override to provide custom behavior
	 */
	public boolean canEnter(GameThing thing){
		return true;
	}
	
	/**
	 * Determine if the given {@link GameThing} is allowed to leave this {@link Room} using a {@link Door}
	 *
	 * @param thing The thing to check for
	 * @return true if it can leave, false otherwise. Always true by default, override to provide custom behavior
	 */
	public boolean canLeave(GameThing thing){
		return true;
	}
	
}
