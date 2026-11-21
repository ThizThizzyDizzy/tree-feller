package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import org.spongepowered.api.entity.living.Living;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.event.cause.entity.damage.source.DamageSources;
final class SpongeFallingBlock implements FallingBlockHandle{
    final Entity entity;
    boolean pendingLanding,impactReported;
    final BiConsumer<Long,Float> impact;
    final LongConsumer failed;
    SpongeFallingBlock(Entity entity,BiConsumer<Long,Float> impact,LongConsumer failed){this.entity=entity;this.impact=impact;this.failed=failed;}
    @Override public void schedule(int delay,Runnable action){
        TreeFellerSponge.instance.connector.schedule(delay,() -> {
            // Edge collisions can retire native falling blocks without a placement transaction.
            if(!impactReported&&!pendingLanding&&entity.isRemoved()&&((net.minecraft.entity.Entity)entity).field_70122_E){
                impactReported=true;FallVector p=position();
                impact.accept(BlockPos.toPos((int)Math.floor(p.x),(int)Math.floor(p.y),(int)Math.floor(p.z)),entity.get(Keys.FALL_DISTANCE).orElse(0f));
            }
            action.run();
        });
    }
    private FallVector vector(Vector3d v){return new FallVector(v.getX(),v.getY(),v.getZ());}
    @Override public boolean alive(){return pendingLanding||!entity.isRemoved();}
    @Override public FallVector position(){return vector(entity.getLocation().getPosition());}
    @Override public FallVector velocity(){return vector(entity.getVelocity());}
    @Override public void hold(FallVector p){entity.offer(Keys.HAS_GRAVITY,false);entity.setVelocity(Vector3d.ZERO);entity.setLocation(entity.getLocation().setPosition(new Vector3d(p.x,p.y,p.z)));keepAlive();}
    @Override public void release(FallVector v){entity.offer(Keys.HAS_GRAVITY,true);entity.setVelocity(new Vector3d(v.x,v.y,v.z));}
    @Override public void keepAlive(){entity.offer(Keys.FALL_TIME,1);}
    @Override public void remove(){impactReported=true;TreeFellerSponge.instance.falling.remove(entity.getUniqueId());entity.remove();}
    @Override public void damageOverlappingEntities(float damage){entity.getBoundingBox().ifPresent(box -> entity.getWorld().getIntersectingEntities(box,e -> e instanceof Living).forEach(e -> e.damage(damage,DamageSources.GENERIC)));}
}
