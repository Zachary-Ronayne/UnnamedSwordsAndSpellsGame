package zgame.things.still.tiles.twoDee;

import zgame.core.graphics.Renderer;
import zgame.physics.V2D;
import zgame.physics.collision.Collision2D;
import zgame.physics.material.Material;
import zgame.things.core.GameThing;
import zgame.things.still.tiles.Tile;
import zgame.things.still.tiles.TileType;
import zgame.things.still.tiles.TileType2D;
import zgame.things.type.bounds.twoDee.bounds.Bounds2D;
import zgame.things.type.bounds.twoDee.bounds.shape.ShapedBounds2D;

/** A {@link GameThing} with a position based on an index in an array. The indexes of this object should directly correlate to its position */
public class Tile2D extends Tile<V2D> implements Bounds2D{
	
	/** The default size of tiles */
	public static final double TILE_SIZE = 64;
	
	/** The inverse of {@link #TILE_SIZE} */
	public static final double TILE_SIZE_INVERSE = 1.0 / TILE_SIZE;
	
	/** The index of this tile on the x axis */
	private final int xIndex;
	/** The index of this tile on the y axis */
	private final int yIndex;
	
	/** The type of this tile used for rendering the background of this tile. This is only used for rendering */
	private TileType2D backType;
	
	/** The type of this tile used for rendering the front, foreground, of this tile */
	private TileType2D frontType;
	
	/** The upper left hand x coordinate of the full area this tile's index takes up */
	private final double x;
	/** The upper left hand y coordinate of the full area this tile's index takes up */
	private final double y;
	
	/**
	 * Make a new air tile at the given index
	 *
	 * @param x See {@link #xIndex}
	 * @param y See {@link #yIndex}
	 */
	public Tile2D(int x, int y){
		this(x, y, BaseTiles2D.AIR);
	}
	
	/**
	 * Make a new tile at the given index of the default color
	 *
	 * @param x See {@link #xIndex}
	 * @param y See {@link #yIndex}
	 * @param type See {@link #frontType}
	 */
	public Tile2D(int x, int y, TileType2D type){
		this(x, y, BaseTiles2D.AIR, type);
	}
	
	/**
	 * Make a new tile at the given index and of the given color
	 *
	 * @param x See {@link #xIndex}
	 * @param y See {@link #yIndex}
	 * @param frontType See {@link #frontType}
	 */
	public Tile2D(int x, int y, TileType2D backType, TileType2D frontType){
		super();
		this.xIndex = x;
		this.yIndex = y;
		this.backType = backType;
		this.frontType = frontType;
		this.x = x * size();
		this.y = y * size();
	}
	
	/** @return See {@link #xIndex} */
	public int getXIndex(){
		return this.xIndex;
	}
	
	/** @return See {@link #yIndex} */
	public int getYIndex(){
		return this.yIndex;
	}
	
	/** @return See {@link #backType} */
	public TileType2D getBackType(){
		return this.backType;
	}
	
	/** @param backType See {@link #backType} */
	public void setBackType(TileType2D backType){
		this.backType = backType;
	}
	
	/** @return See {@link #frontType} */
	public TileType2D getFrontType(){
		return this.frontType;
	}
	
	/** @param frontType See {@link #frontType} */
	public void setFrontType(TileType2D frontType){
		this.frontType = frontType;
	}
	
	@Override
	public Material getMaterial(){
		return this.getFrontType().getMaterial();
	}
	
	@Override
	public void render(Renderer r){
		this.getBackType().render(this, r);
		this.getFrontType().render(this, r);
	}
	
	/** @return The unit size of a tile */
	public static double size(){
		return TILE_SIZE;
	}
	
	/** @return The inverse of {@link #size()} */
	public static double inverseSize(){
		return TILE_SIZE_INVERSE;
	}
	
	@Override
	public V2D getMinPosition(){
		return this.getReferencePosition();
	}
	
	@Override
	public V2D getMaxPosition(){
		return this.getMinPosition().add(this.getDimensions());
	}
	
	@Override
	public V2D getCenterPosition(){
		return this.getMinPosition().add(this.getDimensions().scale(0.5));
	}
	
	@Override
	public V2D getReferencePosition(){
		return new V2D(this.x, this.y).add(this.getFrontType().getShapeOffset());
	}
	
	// Dimensions will come from the front type shape
	@Override
	public TileType<V2D> getBoundsType(){
		return this.getFrontType();
	}
	
	@Override
	public boolean intersects(Bounds2D bounds){
		return this.intersectsDimensions(bounds);
	}
	
	@Override
	public ShapedBounds2D atPosition(V2D pos){
		return (ShapedBounds2D)this.atPositionDimension(pos);
	}
	
	@Override
	public ShapedBounds2D asShapedBounds(){
		return (ShapedBounds2D)this.asShapedBoundsDimension();
	}
	
	@Override
	public Collision2D collideWith(Bounds2D bounds){
		return (Collision2D)this.collideWithDimensions(bounds);
	}
}
