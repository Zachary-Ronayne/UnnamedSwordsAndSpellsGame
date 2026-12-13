package zgame.things.core;

import zgame.core.Game;
import zgame.core.graphics.Renderer;
import zgame.core.utils.NotNullList;
import zgame.core.utils.ZMath;
import zgame.physics.V2D;
import zgame.physics.collision.Collision2D;
import zgame.physics.material.Material;
import zgame.physics.material.Materials;
import zgame.things.entity.state.collision.CollisionUpdate;
import zgame.things.still.tiles.twoDee.BaseTiles2D;
import zgame.things.still.tiles.twoDee.Tile2D;
import zgame.things.still.tiles.TileType2D;
import zgame.things.type.bounds.Bounds;
import zgame.things.type.bounds.twoDee.bounds.Bounds2D;
import zgame.things.type.bounds.twoDee.bounds.shape.RectangleBounds;
import zgame.things.type.bounds.twoDee.bounds.shape.ShapedBounds2D;

import java.util.ArrayList;
import java.util.List;

/** A {@link Room} which is made of 2D tiles */
public class Room2D extends Room<V2D> implements Bounds2D{
	
	/** The index for {@link #wallSolid} that represents the left wall */
	public static final int WALL_LEFT = 0;
	/** The index for {@link #wallSolid} that represents the right wall */
	public static final int WALL_RIGHT = 1;
	/** The index for {@link #wallSolid} that represents the ceiling (top wall) */
	public static final int WALL_CEILING = 2;
	/** The index for {@link #wallSolid} that represents the floor (bottom wall) */
	public static final int WALL_FLOOR = 3;
	
	/** The material to use for the walls of this room */
	private Material wallMaterial;
	
	/** The 2D grid of {@link Tile2D} objects defining this {@link Room} */
	private Tile2D[][] tiles;
	
	/** The number of tiles wide this room is, i.e. the number of tiles on the x axis */
	private int xTiles;
	
	/** The number of tiles high this room is, i.e. the number of tiles on the y axis */
	private int yTiles;
	
	/** The width of the room. */
	private double width;
	/** The height of the room */
	private double height;
	
	/**
	 * A 4 element array which determines which of the walls are solid. If a wall is solid, then any entity outside of that wall will be forced back inside the wall
	 * Use {@link #WALL_LEFT}, {@link #WALL_RIGHT}, {@value #WALL_CEILING}, and {@value #WALL_FLOOR} for specifying walls
	 */
	private final boolean[] wallSolid;
	
	
	/** Create a new empty {@link Room} */
	public Room2D(){
		this(0, 0);
	}
	
	/**
	 * Create a new empty {@link Room}
	 *
	 * @param xTiles The number of tiles on the x axis
	 * @param yTiles The number of tiles on the y axis
	 */
	public Room2D(int xTiles, int yTiles){
		super();
		this.setWallMaterial(Materials.BOUNDARY);
		
		this.initTiles(xTiles, yTiles);
		
		this.wallSolid = new boolean[]{true, true, true, true};
	}
	
	/**
	 * Initialize {@link #tiles} to the given size where every tile is the default tile
	 *
	 * @param xTiles The number of tiles on the x axis
	 * @param yTiles The number of tiles on the y axis
	 */
	public void initTiles(int xTiles, int yTiles){
		this.initTiles(xTiles, yTiles, BaseTiles2D.AIR);
	}
	
	/**
	 * Initialize {@link #tiles} to the given size
	 *
	 * @param xTiles The number of tiles on the x axis
	 * @param yTiles The number of tiles on the y axis
	 * @param t The type for every tile
	 */
	public void initTiles(int xTiles, int yTiles, TileType2D t){
		this.xTiles = xTiles;
		this.yTiles = yTiles;
		this.width = xTiles * Tile2D.TILE_SIZE;
		this.height = yTiles * Tile2D.TILE_SIZE;
		this.tiles = new Tile2D[xTiles][yTiles];
		for(int i = 0; i < xTiles; i++){
			for(int j = 0; j < yTiles; j++){
				tiles[i][j] = new Tile2D(i, j, t);
			}
		}
	}
	
	@Override
	public final List<CollisionUpdate<V2D>> collideInsideDimensions(EntityThing<V2D> obj){
		return this.collideInside((EntityThing2D)obj);
	}
	
	/**
	 * Compute the collisions the given {@link EntityThing} will encounter in this room, i.e. find all the things that will cause a collision to happen
	 *
	 * @param obj The object to collide
	 * @return The {@link CollisionUpdate}s representing the collisions needed
	 */
	public List<CollisionUpdate<V2D>> collideInside(EntityThing2D obj){
		var minPos = obj.getMinPosition();
		var maxPos = obj.getMaxPosition();
		
		double minX = minPos.getX();
		double maxX = maxPos.getX();
		double minY = minPos.getY();
		double maxY = maxPos.getY();
		
		// Find touching tiles and collide with them
		int tMinX = this.tileX(minX);
		int tMinY = this.tileY(minY);
		int tMaxX = this.tileX(maxX);
		int tMaxY = this.tileY(maxY);
		
		ArrayList<CollisionUpdate<V2D>> collisions = new ArrayList<>();
		
		// Go through all tiles, and record all collisions
		for(int x = tMinX; x <= tMaxX; x++){
			for(int y = tMinY; y <= tMaxY; y++){
				var t = this.tiles[x][y];
				collisions.add(this.computeStaticCollision(obj, t, t.getMaterial()));
			}
		}
		
		// Check for colliding with the room
		collisions.add(this.computeStaticCollision(obj, this, this.getWallMaterial()));
		
		// Return final collisions
		return collisions;
	}
	
	/**
	 * Draw this {@link Room} to the given {@link Renderer}
	 *
	 * @param r The {@link Renderer} to draw this {@link Room} on
	 */
	public void render(Renderer r){
		// Determine the indexes of the tiles that need to be rendered
		var game = Game.get();
		int startX = Math.max(0, (int)Math.floor(game.getScreenLeft() / Tile2D.size()));
		int endX = Math.min(this.getXTiles(), (int)Math.ceil(game.getScreenRight() / Tile2D.size()));
		int startY = Math.max(0, (int)Math.floor(game.getScreenTop() / Tile2D.size()));
		int endY = Math.min(this.getYTiles(), (int)Math.ceil(game.getScreenBottom() / Tile2D.size()));
		// Draw all the tiles
		for(int i = startX; i < endX; i++) for(int j = startY; j < endY; j++) this.tiles[i][j].renderWithCheck(r);
		
		super.render(r);
	}
	
	/** Cause every wall to be solid. See {@link #wallSolid} for details */
	public void makeWallsSolid(){
		for(int i = 0; i < this.wallSolid.length; i++) this.makeWallSolid(i);
	}
	
	/** Cause every wall to be not solid. See {@link #wallSolid} for details */
	public void makeWallsNotSolid(){
		for(int i = 0; i < this.wallSolid.length; i++) this.makeWallNotSolid(i);
	}
	
	/**
	 * Determine if the given wall id is a valid wall id
	 *
	 * @param wall The wall id
	 * @return true if the id is valid, false otherwise
	 */
	public boolean isValidWall(int wall){
		return wall >= 0 && wall <= 3;
	}
	
	
	/**
	 * Make the specified wall either solid or not solid
	 *
	 * @param wall The wall to make solid. See {@link #wallSolid} for details.
	 * @param solid true to make the wall solid, false to make it not solid
	 * @return If wall is invalid, this method does nothing and returns false, otherwise it returns true
	 */
	public boolean makeWallState(int wall, boolean solid){
		if(!this.isValidWall(wall)) return false;
		this.wallSolid[wall] = solid;
		return true;
	}
	
	/**
	 * Make the specified wall solid
	 *
	 * @param wall The wall to make solid. See {@link #wallSolid} for details.
	 * @return If wall is invalid, this method does nothing and returns false, otherwise it returns true
	 */
	public boolean makeWallSolid(int wall){
		return this.makeWallState(wall, true);
	}
	
	/**
	 * Make the specified wall not solid
	 *
	 * @param wall The wall to make not solid. See {@link #wallSolid} for details.
	 * @return If wall is invalid, this method does nothing and returns false, otherwise it returns true
	 */
	public boolean makeWallNotSolid(int wall){
		return this.makeWallState(wall, false);
	}
	
	/**
	 * Determine if the given wall is solid
	 *
	 * @param wall The wall. See {@link #wallSolid} for details.
	 * @return true if the given wall is valid and solid, false otherwise
	 */
	public boolean isSolid(int wall){
		if(!this.isValidWall(wall)) return false;
		return this.wallSolid[wall];
	}
	
	/** @return See {@link #xTiles} */
	public int getXTiles(){
		return this.xTiles;
	}
	
	/** @return See {@link #yTiles} */
	public int getYTiles(){
		return this.yTiles;
	}
	
	@Override
	public V2D getReferencePosition(){
		return V2D.EMPTY;
	}
	
	@Override
	public V2D getMinPosition(){
		return this.getReferencePosition();
	}
	
	@Override
	public V2D getMaxPosition(){
		return this.getDimensions();
	}
	
	@Override
	public V2D getCenterPosition(){
		return this.getMinPosition().add(this.getDimensions().scale(0.5));
	}
	
	@Override
	public V2D getDimensions(){
		return new V2D(this.getWidth(), this.getHeight());
	}
	
	@Override
	public double getWidth(){
		return this.width;
	}
	
	@Override
	public double getHeight(){
		return this.height;
	}
	
	/**
	 * Get the tile at the specified index
	 *
	 * @param x The tile index on the x axis
	 * @param y The tile on the y axis
	 * @return The tile, or null if the tile is outside the range of the grid
	 */
	public Tile2D getTile(int x, int y){
		if(!ZMath.in(0, x, this.tiles.length - 1) || !ZMath.in(0, y, this.tiles[x].length - 1)) return null;
		return this.getTileUnchecked(x, y);
	}
	
	/**
	 * Get the tile at the specified index
	 * Will cause an {@link IndexOutOfBoundsException} if the indexes are outside the range of the grid.
	 * Only call this method if the bounds are being checked separately. Use {@link #getTile(int, int)} instead to return null if the indexes go out of bounds
	 *
	 * @param x The tile index on the x axis
	 * @param y The tile on the y axis
	 * @return The tile
	 */
	public Tile2D getTileUnchecked(int x, int y){
		return this.tiles[x][y];
	}
	
	/**
	 * Set the tile at the specified index
	 *
	 * @param x The x index
	 * @param y The y index
	 * @param t The type of tile to set
	 * @return true if the tile was set, false if it was not i.e. the index was outside the grid
	 */
	public boolean setTile(int x, int y, TileType2D t){
		if(!this.inTiles(x, y)) return false;
		this.tiles[x][y] = new Tile2D(x, y, t);
		return true;
	}
	
	/**
	 * Set the back tile type for the tile at the specified index
	 *
	 * @param x The x index
	 * @param y The y index
	 * @param t The type of tile to use as the back type
	 * @return true if the tile was set, false if it was not i.e. the index was outside the grid
	 */
	public boolean setBackTile(int x, int y, TileType2D t){
		if(!this.inTiles(x, y)) return false;
		this.tiles[x][y].setBackType(t);
		return true;
	}
	
	
	/**
	 * Set the front tile type for the tile at the specified index
	 *
	 * @param x The x index
	 * @param y The y index
	 * @param t The type of tile to use as the front type
	 * @return true if the tile was set, false if it was not i.e. the index was outside the grid
	 */
	public boolean setFrontTile(int x, int y, TileType2D t){
		if(!this.inTiles(x, y)) return false;
		this.tiles[x][y].setFrontType(t);
		return true;
	}
	
	/**
	 * Set the front and back tile types at the specified index
	 *
	 * @param x The x index
	 * @param y The y index
	 * @param back The type of tile for the back
	 * @param front The type of tile for the front
	 * @return true if the tile was set, false if it was not i.e. the index was outside the grid
	 */
	public boolean setTile(int x, int y, TileType2D back, TileType2D front){
		if(!this.inTiles(x, y)) return false;
		this.tiles[x][y] = new Tile2D(x, y, back, front);
		return true;
	}
	
	/**
	 * Find the index in the x axis of {@link #tiles} which contains the given coordinate
	 *
	 * @param x The coordinate
	 * @return The index, or if the coordinate is outside the bounds, then the index of the closest tile to the side the coordinate is out of bounds on
	 */
	public int tileX(double x){
		return (int)ZMath.minMax(0, this.getXTiles() - 1, Math.floor(x * Tile2D.inverseSize()));
	}
	
	/**
	 * Find the index in the y axis of {@link #tiles} which contains the given coordinate
	 *
	 * @param y The coordinate
	 * @return The index, or if the coordinate is outside the bounds, then the index of the closest tile to the side the coordinate is out of bounds on
	 */
	public int tileY(double y){
		return (int)ZMath.minMax(0, this.getYTiles() - 1, Math.floor(y * Tile2D.inverseSize()));
	}
	
	/**
	 * Determine if the given index is within the tile bounds
	 *
	 * @param x The index to check
	 * @return true if the index is in the x axis range of the tile grid
	 */
	public boolean inTilesX(int x){
		return x >= 0 && x < this.getXTiles();
	}
	
	/**
	 * Determine if the given index is within the tile bounds
	 *
	 * @param y The index to check
	 * @return true if the index is in the y axis range of the tile grid
	 */
	public boolean inTilesY(int y){
		return y >= 0 && y < this.getYTiles();
	}
	
	/**
	 * Determine if the given indexes are within the tile bounds
	 *
	 * @param x The x index to check
	 * @param y The y index to check
	 * @return true if the index is in the y axis range of the tile grid
	 */
	public boolean inTiles(int x, int y){
		return this.inTilesX(x) && this.inTilesY(y);
	}
	
	/** @return See {@link #wallMaterial} */
	public Material getWallMaterial(){
		return this.wallMaterial;
	}
	
	/** @param wallMaterial See {@link #wallMaterial} */
	public void setWallMaterial(Material wallMaterial){
		this.wallMaterial = wallMaterial;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public Class<Bounds<V2D>> initBoundsType(){
		return (Class<Bounds<V2D>>) (Class<?>) Bounds.class;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public Class<EntityThing<V2D>> initEntityClass(){
		return (Class<EntityThing<V2D>>) (Class<?>) EntityThing.class;
	}
	
	/**
	 * @return A copy of all the entities in this room
	 */
	public NotNullList<EntityThing2D> getEntities(){
		var entities = super.getClassEntities();
		
		// This is dumb, copying each individual entity one by one in a list, this is only done for type conversion safety, can probably find a way to improve this
		var copy = new NotNullList<EntityThing2D>();
		for(var entity : entities) copy.add((EntityThing2D)entity);
		return copy;
	}
	
	@Override
	public boolean intersects(Bounds2D bounds){
		// Treat this as intersecting the bounds of the room if the min position is outside the enabled walls
		var bMinPos = bounds.getMinPosition();
		var bMaxPos = bounds.getMaxPosition();
		
		var tMinPos = this.getMinPosition();
		var tMaxPos = this.getMaxPosition();
		
		// Check each wall
		if(this.isSolid(WALL_LEFT)){
			if(bMinPos.getX() < tMinPos.getX()) return true;
		}
		if(this.isSolid(WALL_RIGHT)){
			if(bMaxPos.getX() > tMaxPos.getX()) return true;
		}
		if(this.isSolid(WALL_CEILING)){
			if(bMinPos.getY() < tMinPos.getY()) return true;
		}
		if(this.isSolid(WALL_FLOOR)){
			if(bMaxPos.getY() > tMaxPos.getY()) return true;
		}
		
		// Otherwise, no intersection
		return false;
	}
	
	/*
	 TODO next, make this collide method "collideWith", and instead of this.collide(b) meaning this moves and b stays still, reverse it,
	  this.collideWith(b) means this doesn't move, and b moves based on how the collideWith implementation of this decides it should be moved
	 */
	@Override
	public Collision2D collide(Bounds2D bounds){
		var bMinPos = bounds.getMinPosition();
		var bMaxPos = bounds.getMaxPosition();
		
		var tMinPos = this.getMinPosition();
		var tMaxPos = this.getMaxPosition();
		
		double newX = 0;
		double newY = 0;
		boolean left = false;
		boolean right = false;
		boolean ceiling = false;
		boolean floor = false;
		
		// Check x axis
		if(this.isSolid(WALL_LEFT)){
			left = true;
			double diff = tMinPos.getX() - bMinPos.getX();
			if(diff > 0) newX = diff;
		}
		else if(this.isSolid(WALL_RIGHT)){
			right = true;
			double diff = bMaxPos.getX() - tMaxPos.getX();
			if(diff < 0) newX = diff;
		}
		
		// Check y axis
		if(this.isSolid(WALL_CEILING)){
			ceiling = true;
			double diff = tMinPos.getY() - bMinPos.getY();
			if(diff > 0) newY = diff;
		}
		else if(this.isSolid(WALL_FLOOR)){
			floor = true;
			double diff = bMaxPos.getY() - tMaxPos.getY();
			if(diff < 0) newY = diff;
		}
		
		// Final collision from all walls
		var newMinPos = new V2D(newX, newY);
		var currentRefPos = this.getReferencePosition();
		return new Collision2D(currentRefPos, newMinPos.add(currentRefPos.inverse()), left, right, ceiling, floor);
	}
	
	// TODO does it make sense to return a rectangle bounds? May need to make another shape that's an "inverse" rectangle, i.e. only colliding on the inside
	@Override
	public ShapedBounds2D asShapedBounds(){
		return this.atPosition(new V2D(this.getWidth(), this.getHeight()));
	}
	
	@Override
	public double getGravityDragReferenceArea(){
		return this.getWidth();
	}
	
	@Override
	public ShapedBounds2D atPosition(V2D pos){
		final var t = this;
		return new RectangleBounds(){
			@Override
			public V2D getMinPosition(){
				return pos;
			}
			
			@Override
			public V2D getDimensions(){
				return t.getDimensions();
			}
		};
	}
	
}
