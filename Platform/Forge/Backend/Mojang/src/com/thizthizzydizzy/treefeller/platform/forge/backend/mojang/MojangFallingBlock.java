package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
final class MojangFallingBlock implements FallingBlockHandle{
    @SuppressWarnings("unchecked")
    private static EntityType<FallingBlockEntity> fallingBlockType(){
        return (EntityType<FallingBlockEntity>)MojangVersions.registries.entityType("minecraft:falling_block");
    }
    final TreeFellerFallingBlock entity;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    MojangFallingBlock(ServerLevel level, long pos, Double feetY, BlockState state, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.impact = impact;
        this.failed = failed;
        this.entity = new TreeFellerFallingBlock(level, BlockPos.getX(pos)+0.5, feetY==null?BlockPos.getY(pos):feetY, BlockPos.getZ(pos)+0.5, state, this);
        this.entity.setDeltaMovement(new Vec3(velocity.x, velocity.y, velocity.z));
        this.entity.dropItem = false;
        this.entity.setStartPos(new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
    }
    @Override public FallVector position(){
        return new FallVector(entity.getX(), entity.getY(), entity.getZ());
    }
    @Override public FallVector velocity(){
        Vec3 v = entity.getDeltaMovement();
        return new FallVector(v.x, v.y, v.z);
    }
    @Override public void hold(FallVector position){
        entity.setNoGravity(true);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setPos(position.x, position.y, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        entity.setNoGravity(false);
        entity.setDeltaMovement(new Vec3(velocity.x, velocity.y, velocity.z));
    }
    @Override public boolean alive(){
        return pendingLanding || (!entity.isRemoved() && entity.isAlive());
    }
    @Override public void keepAlive(){entity.time = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            MojangBackend.instance.falling.remove(entity.getUUID());
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        MojangBackend.instance.falling.remove(entity.getUUID());
        net.minecraft.core.BlockPos p = entity.blockPosition();
        if(!entity.isRemoved())entity.discard();
        failed.accept(BlockPos.toPos(p.getX(), p.getY(), p.getZ()));
    }
    @Override public void remove(){
        impactReported = true;
        MojangBackend.instance.falling.remove(entity.getUUID());
        if(!entity.isRemoved())entity.discard();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        ServerLevel level = (ServerLevel)entity.level();
        for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox())){
            MojangVersions.player.damageFalling(level, entity, target, damage);
        }
    }
    static final class TreeFellerFallingBlock extends FallingBlockEntity{
        private static final Field BLOCK_STATE_FIELD;
        static{
            Field f = null;
            try{
                f = FallingBlockEntity.class.getDeclaredField("blockState");
                f.setAccessible(true);
            }catch(ReflectiveOperationException ignored){}
            BLOCK_STATE_FIELD = f;
        }
        private final BlockState customState;
        private final MojangFallingBlock handle;
        TreeFellerFallingBlock(ServerLevel level, double x, double y, double z, BlockState state, MojangFallingBlock handle){
            super(fallingBlockType(), level);
            this.customState = state;
            this.handle = handle;
            if(BLOCK_STATE_FIELD!=null){
                try{BLOCK_STATE_FIELD.set(this, state);}
                catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
            }
            this.blocksBuilding = true;
            this.setPos(x, y, z);
            this.xo = x;
            this.yo = y;
            this.zo = z;
            this.dropItem = false;
        }
        @Override public BlockState getBlockState(){return customState;}
        @Override public void tick(){
            if(customState.isAir()){
                discard();
                return;
            }
            this.time++;
            if(!this.isNoGravity())MojangVersions.player.applyFallingGravity(this);
            this.move(MoverType.SELF, this.getDeltaMovement());
            MojangVersions.player.checkInsideBlocks(this);
            if(!MojangVersions.player.entityOnClient(this) && this.isAlive()){
                ServerLevel serverLevel = (ServerLevel)this.level();
                net.minecraft.core.BlockPos blockPos = this.blockPosition();
                if(this.onGround()){
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                        float distance = (float)MojangVersions.player.getFallDistance(this);
                        this.discard();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        MojangBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            MojangBackend.instance.falling.remove(this.getUUID());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if(this.time>100 && (blockPos.getY()<=MojangVersions.world.minHeight(serverLevel) || blockPos.getY()>MojangVersions.world.maxHeight(serverLevel)) || this.time>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                        this.discard();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        MojangBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            MojangBackend.instance.falling.remove(this.getUUID());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }
        @Override public boolean shouldBeSaved(){return false;}
        @Override public void remove(RemovalReason reason){
            super.remove(reason);
            if(!handle.impactReported && reason!=RemovalReason.DISCARDED && !MojangVersions.player.entityOnClient(this)){
                handle.finalizeOnUnload();
            }
        }
        @Override public boolean isAttackable(){return false;}
        @Override protected boolean canAddPassenger(Entity passenger){return false;}
    }
}
