package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.world.server.ServerWorld;
final class SrgFlattenedFallingBlock implements FallingBlockHandle{
    @SuppressWarnings("unchecked")
    private static EntityType<FallingBlockEntity> fallingBlockType(){
        return (EntityType<FallingBlockEntity>)SrgFlattenedVersions.registries.entityType("minecraft:falling_block");
    }
    final TreeFellerFallingBlock entity;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    SrgFlattenedFallingBlock(ServerWorld level, long pos, Double feetY, BlockState state, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.impact = impact;
        this.failed = failed;
        this.entity = new TreeFellerFallingBlock(level, BlockPos.getX(pos)+0.5, feetY==null?BlockPos.getY(pos):feetY, BlockPos.getZ(pos)+0.5, state, this);
        SrgFlattenedVersions.player.setVelocity(this.entity, velocity.x, velocity.y, velocity.z);
        this.entity.field_145813_c = false;
        this.entity.func_184530_a(new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
    }
    @Override public FallVector position(){
        return new FallVector(SrgFlattenedVersions.player.entityX(entity), SrgFlattenedVersions.player.entityY(entity), SrgFlattenedVersions.player.entityZ(entity));
    }
    @Override public FallVector velocity(){
        double[] v = SrgFlattenedVersions.player.getVelocity(entity);
        return new FallVector(v[0], v[1], v[2]);
    }
    @Override public void hold(FallVector position){
        entity.func_189654_d(true);
        SrgFlattenedVersions.player.setVelocity(entity, 0, 0, 0);
        entity.func_70107_b(position.x, position.y, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        entity.func_189654_d(false);
        SrgFlattenedVersions.player.setVelocity(entity, velocity.x, velocity.y, velocity.z);
    }
    @Override public boolean alive(){
        return pendingLanding || (!SrgFlattenedVersions.player.isEntityRemoved(entity) && entity.func_70089_S());
    }
    @Override public void keepAlive(){entity.field_145812_b = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            SrgFlattenedBackend.instance.falling.remove(SrgFlattenedVersions.player.entityUuid(entity));
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        SrgFlattenedBackend.instance.falling.remove(SrgFlattenedVersions.player.entityUuid(entity));
        net.minecraft.util.math.BlockPos p = SrgFlattenedVersions.player.entityBlockPos(entity);
        if(!SrgFlattenedVersions.player.isEntityRemoved(entity))entity.func_70106_y();
        failed.accept(BlockPos.toPos(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()));
    }
    @Override public void remove(){
        impactReported = true;
        SrgFlattenedBackend.instance.falling.remove(SrgFlattenedVersions.player.entityUuid(entity));
        if(!SrgFlattenedVersions.player.isEntityRemoved(entity))entity.func_70106_y();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        ServerWorld level = (ServerWorld)SrgFlattenedVersions.player.entityLevel(entity);
        for(LivingEntity target : level.func_217357_a(LivingEntity.class, SrgFlattenedVersions.player.entityBox(entity))){
            SrgFlattenedVersions.player.damageFalling(level, entity, target, damage);
        }
    }
    static final class TreeFellerFallingBlock extends FallingBlockEntity{
        private static final Field BLOCK_STATE_FIELD;
        static{
            Field f = null;
            try{
                f = FallingBlockEntity.class.getDeclaredField("field_175132_d");
                f.setAccessible(true);
            }catch(ReflectiveOperationException ignored){}
            BLOCK_STATE_FIELD = f;
        }
        private final BlockState customState;
        private final SrgFlattenedFallingBlock handle;
        TreeFellerFallingBlock(ServerWorld level, double x, double y, double z, BlockState state, SrgFlattenedFallingBlock handle){
            super(fallingBlockType(), level);
            this.customState = state;
            this.handle = handle;
            if(BLOCK_STATE_FIELD!=null){
                try{BLOCK_STATE_FIELD.set(this, state);}
                catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
            }
            this.field_70156_m = true;
            this.func_70107_b(x, y, z);
            this.field_70169_q = x;
            this.field_70167_r = y;
            this.field_70166_s = z;
            this.field_145813_c = false;
        }
        @Override public BlockState func_195054_l(){return customState;}
        @Override public void func_70071_h_(){
            if(customState.func_196958_f()){
                func_70106_y();
                return;
            }
            this.field_145812_b++;
            if(!this.func_189652_ae())SrgFlattenedVersions.player.applyFallingGravity(this);
            SrgFlattenedVersions.player.moveEntitySelf(this);
            if(!SrgFlattenedVersions.player.entityOnClient(this) && this.func_70089_S()){
                ServerWorld serverLevel = (ServerWorld)SrgFlattenedVersions.player.entityLevel(this);
                net.minecraft.util.math.BlockPos blockPos = SrgFlattenedVersions.player.entityBlockPos(this);
                if(SrgFlattenedVersions.player.isOnGround(this)){
                    double[] v = SrgFlattenedVersions.player.getVelocity(this);
                    SrgFlattenedVersions.player.setVelocity(this, v[0]*0.7, v[1]*-0.5, v[2]*0.7);
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(blockPos.func_177958_n(), blockPos.func_177956_o(), blockPos.func_177952_p());
                        float distance = (float)SrgFlattenedVersions.player.getFallDistance(this);
                        this.func_70106_y();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        SrgFlattenedBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            SrgFlattenedBackend.instance.falling.remove(SrgFlattenedVersions.player.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if(this.field_145812_b>100 && (blockPos.func_177956_o()<=SrgFlattenedVersions.world.minHeight(serverLevel) || blockPos.func_177956_o()>SrgFlattenedVersions.world.maxHeight(serverLevel)) || this.field_145812_b>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(blockPos.func_177958_n(), blockPos.func_177956_o(), blockPos.func_177952_p());
                        this.func_70106_y();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        SrgFlattenedBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            SrgFlattenedBackend.instance.falling.remove(SrgFlattenedVersions.player.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }
            }
            double[] v = SrgFlattenedVersions.player.getVelocity(this);
            SrgFlattenedVersions.player.setVelocity(this, v[0]*0.98, v[1]*0.98, v[2]*0.98);
        }
        @Override public void func_70106_y(){
            super.func_70106_y();
            if(!handle.impactReported && !SrgFlattenedVersions.player.entityOnClient(this)){
                handle.finalizeOnUnload();
            }
        }
    }
}
