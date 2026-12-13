package tester;

import zgame.core.graphics.Renderer;
import zgame.physics.V2D;
import zgame.things.type.bounds.twoDee.bounds.shape.CircleBounds;

public class PlayerTesterCircle extends PlayerTester implements CircleBounds{
	
	private final double radius;
	
	/**
	 * Create a new {@link PlayerTesterCircle} of the given size
	 *
	 * @param x The x coordinate of the {@link PlayerTesterCircle}
	 * @param y The y coordinate of the {@link PlayerTesterCircle}
	 * @param r The radius of the hitbox
	 */
	public PlayerTesterCircle(double x, double y, double r){
		super(x, y, r * 2, r * 2);
		this.radius = r;
	}
	
	@Override
	public double getRadius(){
		return this.radius;
	}
	
	@Override
	public void render(Renderer r){
		r.setColor(1, 0, 0);
		r.drawCircle(this.centerX(), this.centerY(), this.radius);
	}
	
	@Override
	public V2D getCenterPosition(){
		// TODO make this make sense with the state system and how it uses position
		return this.getStatePosition();
	}
}
