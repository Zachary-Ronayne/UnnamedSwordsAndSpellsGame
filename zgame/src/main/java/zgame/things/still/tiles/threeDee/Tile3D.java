package zgame.things.still.tiles.threeDee;

import zgame.core.graphics.Renderer;
import zgame.physics.V3D;
import zgame.physics.collision.Collision3D;
import zgame.physics.collision.threeDee.CollisionFaces;
import zgame.physics.collision.threeDee.CollisionFacesPer;
import zgame.physics.material.Material;
import zgame.things.still.tiles.Tile;
import zgame.things.still.tiles.TileType;
import zgame.things.still.tiles.TileType3D;
import zgame.things.core.GameThing;
import zgame.things.type.bounds.threeDee.bounds.Bounds3D;
import zgame.things.type.bounds.threeDee.bounds.shape.ShapedBounds3D;
import zgame.world.Direction3D;
import zgame.things.core.Room3D;

/** A {@link GameThing} with a position based on indexes in an array. The indexes of this object should directly correlate to its position */
public class Tile3D extends Tile<V3D> implements Bounds3D, CollisionFaces{
	
	/** The default size of tiles */
	public static final double TILE_SIZE = 1;
	
	/** The inverse of {@link #TILE_SIZE} */
	public static final double TILE_SIZE_INVERSE = 1.0 / TILE_SIZE;
	
	/** The index of this tile on the x axis */
	private final int xIndex;
	/** The index of this tile on the y axis */
	private final int yIndex;
	/** The index of this tile on the z axis */
	private final int zIndex;
	
	/** The type of tile in all contexts */
	private TileType3D type;
	
	/** The bottom center position of the full area this tile's index takes up */
	private final V3D minPos;
	
	/** The faces of this tile can cause collisions. Should be set by a {@link Room3D} when a tile is set */
	private final CollisionFacesPer collisionFaces;
	
	/**
	 * Make a new tile at the given index as an air tile
	 *
	 * @param x See {@link #xIndex}
	 * @param y See {@link #yIndex}
	 * @param z See {@link #zIndex}
	 */
	public Tile3D(int x, int y, int z){
		this(x, y, z, BaseTiles3D.AIR);
	}
	
	/**
	 * Make a new tile at the given index and of the given color
	 *
	 * @param x See {@link #xIndex}
	 * @param y See {@link #yIndex}
	 * @param z See {@link #zIndex}
	 * @param type See {@link #type}
	 */
	public Tile3D(int x, int y, int z, TileType3D type){
		super();
		this.collisionFaces = new CollisionFacesPer();
		this.xIndex = x;
		this.yIndex = y;
		this.zIndex = z;
		this.type = type;
		double size = size();
		this.minPos = new V3D(
				(x + 0.5) * size,
				y * size(),
				(z + 0.5) * size
		);
	}
	
	/** @return See {@link #xIndex} */
	public int getXIndex(){
		return this.xIndex;
	}
	
	/** @return See {@link #yIndex} */
	public int getYIndex(){
		return this.yIndex;
	}
	
	/** @return See {@link #zIndex} */
	public int getZIndex(){
		return this.zIndex;
	}
	
	/** @return See {@link #type} */
	public TileType3D getType(){
		return this.type;
	}
	
	/** @param type See {@link #type} */
	public void setType(TileType3D type){
		this.type = type;
	}
	
	@Override
	public Material getMaterial(){
		return this.getType().getMaterial();
	}
	
	@Override
	public void render(Renderer r){
		this.getType().render(this, r);
	}
	
	/** @return The unit size of a tile */
	public static double size(){
		return TILE_SIZE;
	}
	
	/** @return The inverse of {@link #size()} */
	public static double inverseSize(){
		return TILE_SIZE_INVERSE;
	}
	
	/**
	 * @param pos The position to get the index for
	 * @return The index in the tile array that the position represents, can be outside the valid tile range of the position is outside the tile range
	 */
	public static int tileIndex(double pos){
		return (int)Math.floor(pos / inverseSize());
	}
	
	/** @return See {@link #collisionFaces} */
	public CollisionFacesPer getCollisionFaces(){
		return this.collisionFaces;
	}
	
	/**
	 * @param face The face which is being checked
	 * @return true if this tile can collide with things on the given face, false otherwise
	 */
	@Override
	public boolean collides(Direction3D face){
		return this.getType().collides(this, face);
	}
	
	@Override
	public double getWidth(){
		return size();
	}
	
	@Override
	public double getHeight(){
		return size();
	}
	
	@Override
	public double getLength(){
		return size();
	}
	
	@Override
	public V3D getReferencePosition(){
		return this.minPos;
	}
	
	@Override
	public V3D getMinPosition(){
		return this.getReferencePosition();
	}
	
	@Override
	public V3D getMaxPosition(){
		return this.getMinPosition().add(this.getDimensions());
	}
	
	@Override
	public V3D getCenterPosition(){
		return this.getMinPosition().add(this.getDimensions().scale(0.5));
	}
	
	@Override
	public V3D getBottomCenter(){
		var dims = this.getDimensions();
		return this.getMinPosition().add(new V3D(dims.getWidth() * 0.5, 0, dims.getLength() * 0.5));
	}
	
	@Override
	public TileType<V3D> getBoundsType(){
		return this.getType();
	}
	
	@Override
	public boolean intersects(Bounds3D bounds){
		return this.intersectsDimensions(bounds);
	}
	
	@Override
	public ShapedBounds3D atPosition(V3D pos){
		return (ShapedBounds3D)this.atPositionDimension(pos);
	}
	
	@Override
	public ShapedBounds3D asShapedBounds(){
		return (ShapedBounds3D)this.asShapedBoundsDimension();
	}
	
	@Override
	public Collision3D collideWith(Bounds3D bounds){
		return (Collision3D)this.collideWithDimensions(bounds);
	}
}
