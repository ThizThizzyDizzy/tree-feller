package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1313;
import net.minecraft.class_1540;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
final class FabricFallingBlockV1_14 implements FallingBlockHandle{
    final TreeFellerFallingBlock entity;
    final class_3218 world;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    @SuppressWarnings("unchecked")
    FabricFallingBlockV1_14(class_3218 world, long pos, Double feetY, class_2680 state, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.world = world;
        this.impact = impact;
        this.failed = failed;
        class_1299<class_1540> type = (class_1299<class_1540>)IntermediaryVersions.registries.entityType("minecraft:falling_block");
        this.entity = new TreeFellerFallingBlock(type, world, BlockPos.getX(pos)+0.5, feetY==null?BlockPos.getY(pos):feetY, BlockPos.getZ(pos)+0.5, state, this);
        IntermediaryVersions.player.setEntityVelocity(this.entity, velocity.x, velocity.y, velocity.z);
        this.entity.field_7193 = false;
        this.entity.method_6963(new class_2338(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
    }
    @Override public FallVector position(){return IntermediaryVersions.player.entityPos(entity);}
    @Override public FallVector velocity(){return IntermediaryVersions.player.entityVelocity(entity);}
    @Override public void hold(FallVector position){
        entity.method_5875(true);
        entity.trackedFallDistance = 0;
        IntermediaryVersions.player.setEntityVelocity(entity, 0, 0, 0);
        IntermediaryVersions.player.setEntityPos(entity, position.x, position.y, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        entity.method_5875(false);
        IntermediaryVersions.player.setEntityVelocity(entity, velocity.x, velocity.y, velocity.z);
    }
    @Override public boolean alive(){
        return pendingLanding || !IntermediaryVersions.player.isEntityRemoved(entity);
    }
    @Override public void keepAlive(){entity.field_7192 = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            FabricBackendV1_14.instance.falling.remove(entity.method_5667());
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        FabricBackendV1_14.instance.falling.remove(entity.method_5667());
        FallVector p = IntermediaryVersions.player.entityPos(entity);
        if(!IntermediaryVersions.player.isEntityRemoved(entity))IntermediaryVersions.player.removeEntity(entity);
        failed.accept(BlockPos.toPos((int)Math.floor(p.x), (int)Math.floor(p.y), (int)Math.floor(p.z)));
    }
    @Override public void remove(){
        impactReported = true;
        FabricBackendV1_14.instance.falling.remove(entity.method_5667());
        if(!IntermediaryVersions.player.isEntityRemoved(entity))IntermediaryVersions.player.removeEntity(entity);
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        for(class_1309 target : world.method_8390(class_1309.class, entity.method_5829(), e -> !IntermediaryVersions.player.isEntityRemoved(e))){
            IntermediaryVersions.player.damageEntity(world, target, damage);
        }
    }
    static final class TreeFellerFallingBlock extends class_1540{
        private static final Field BLOCK_STATE_FIELD = IntermediaryPlayerOpsV1_14.declaredField(class_1540.class, "field_7188");
        private final class_2680 customState;
        private final FabricFallingBlockV1_14 handle;
        private double trackedFallDistance;
        TreeFellerFallingBlock(class_1299<class_1540> type, class_3218 world, double x, double y, double z, class_2680 state, FabricFallingBlockV1_14 handle){
            super(type, world);
            this.customState = state;
            this.handle = handle;
            if(BLOCK_STATE_FIELD!=null){
                try{BLOCK_STATE_FIELD.set(this, state);}
                catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
            }
            IntermediaryVersions.player.setEntityPos(this, x, y, z);
            this.field_7193 = false;
        }
        @Override public class_2680 method_6962(){return customState;}
        @Override public void method_5773(){
            if(IntermediaryVersions.world.isAir(customState)){
                IntermediaryVersions.player.removeEntity(this);
                return;
            }
            this.field_7192++;
            if(!this.method_5740()){
                FallVector v = IntermediaryVersions.player.entityVelocity(this);
                IntermediaryVersions.player.setEntityVelocity(this, v.x, v.y - 0.04, v.z);
            }
            double prevY = IntermediaryVersions.player.entityPos(this).y;
            FallVector curV = IntermediaryVersions.player.entityVelocity(this);
            this.method_5784(class_1313.field_6308, new class_243(curV.x, curV.y, curV.z));
            if(!IntermediaryVersions.player.isEntityRemoved(this)){
                FallVector p = IntermediaryVersions.player.entityPos(this);
                if(p.y<prevY)trackedFallDistance += prevY - p.y;
                int bx = (int)Math.floor(p.x);
                int by = (int)Math.floor(p.y);
                int bz = (int)Math.floor(p.z);
                if(IntermediaryVersions.player.isOnGround(this)){
                    FallVector v2 = IntermediaryVersions.player.entityVelocity(this);
                    IntermediaryVersions.player.setEntityVelocity(this, v2.x * 0.7, v2.y * -0.5, v2.z * 0.7);
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(bx, by, bz);
                        double curFall = IntermediaryVersions.player.getFallDistance(this);
                        float distance = (float)Math.max(curFall, trackedFallDistance);
                        IntermediaryVersions.player.removeEntity(this);
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        FabricBackendV1_14.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            FabricBackendV1_14.instance.falling.remove(this.method_5667());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if((this.field_7192>100 && (by<=IntermediaryVersions.world.minHeight(handle.world) || by>IntermediaryVersions.world.maxHeight(handle.world))) || this.field_7192>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(bx, by, bz);
                        IntermediaryVersions.player.removeEntity(this);
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        FabricBackendV1_14.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            FabricBackendV1_14.instance.falling.remove(this.method_5667());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }
            }
            FallVector v3 = IntermediaryVersions.player.entityVelocity(this);
            IntermediaryVersions.player.setEntityVelocity(this, v3.x * 0.98, v3.y * 0.98, v3.z * 0.98);
        }
        @Override public boolean method_5732(){return false;}
        @Override protected boolean method_5818(class_1297 passenger){return false;}
    }
}
