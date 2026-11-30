package zgame.things.type.bounds.threeDee.shape;

import zgame.physics.V3D;
import zgame.physics.collision.threeDee.CollisionFaces;
import zgame.things.type.bounds.threeDee.bounds.shape.RectPrismBounds;
import zgame.things.type.bounds.threeDee.bounds.shape.ShapedBounds3D;
import zgame.world.Direction3D;

/** An axis aligned rectangular prism with no position */
public interface RectPrismShape extends Shape3D{
	
	/** The object indicating which faces can be collided with */
	CollisionFaces getCollisionFaces();
	
	@Override
	default ShapedBounds3D atPosition(V3D pos){
		final var r = this;
		return new RectPrismBounds(){
			@Override
			public V3D getBottomCenter(){
				return pos;
			}
			
			@Override
			public CollisionFaces getCollisionFaces(){
				return r.getCollisionFaces();
			}
			
			@Override
			public V3D getDimensions(){
				return r.getDimensions();
			}
		};
	}
}
