package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import org.spongepowered.api.entity.living.Living;
import org.spongepowered.api.util.Ticks;
import org.spongepowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import org.spongepowered.api.data.Keys;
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
            if(!impactReported&&!pendingLanding&&entity.isRemoved()&&entity.get(Keys.ON_GROUND).orElse(false)){
                impactReported=true;FallVector p=position();
                impact.accept(BlockPos.toPos((int)Math.floor(p.x),(int)Math.floor(p.y),(int)Math.floor(p.z)),entity.get(Keys.FALL_DISTANCE).orElse(0d).floatValue());
            }
            action.run();
        });
    }
    private FallVector vector(Vector3d v){return new FallVector(v.x(),v.y(),v.z());}
    @Override public boolean alive(){return pendingLanding||!entity.isRemoved();}
    @Override public FallVector position(){return vector(entity.serverLocation().position());}
    @Override public FallVector velocity(){return vector(entity.get(Keys.VELOCITY).get());}
    @Override public void hold(FallVector p){entity.offer(Keys.IS_GRAVITY_AFFECTED,false);entity.offer(Keys.VELOCITY,Vector3d.ZERO);entity.setPosition(new Vector3d(p.x,p.y,p.z));keepAlive();}
    @Override public void release(FallVector v){entity.offer(Keys.IS_GRAVITY_AFFECTED,true);entity.offer(Keys.VELOCITY,new Vector3d(v.x,v.y,v.z));}
    @Override public void keepAlive(){entity.offer(Keys.FALL_TIME,Ticks.single());}
    @Override public void remove(){impactReported=true;TreeFellerSponge.instance.falling.remove(entity.uniqueId());entity.remove();}
    @Override public void damageOverlappingEntities(float damage){entity.boundingBox().ifPresent(box -> entity.world().entities(box,e -> e instanceof Living).forEach(e -> e.damage(damage,DamageSources.GENERIC)));}
}
