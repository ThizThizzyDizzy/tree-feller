package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
final class SrgModernFallingBlock implements FallingBlockHandle{
    @SuppressWarnings("unchecked")
    private static EntityType<FallingBlockEntity> fallingBlockType(){
        return (EntityType<FallingBlockEntity>)SrgModernVersions.registries.entityType("minecraft:falling_block");
    }
    final TreeFellerFallingBlock entity;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    SrgModernFallingBlock(ServerLevel level, long pos, Double feetY, BlockState state, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.impact = impact;
        this.failed = failed;
        this.entity = new TreeFellerFallingBlock(level, BlockPos.getX(pos)+0.5, feetY==null?BlockPos.getY(pos):feetY, BlockPos.getZ(pos)+0.5, state, this);
        this.entity.m_20256_(new Vec3(velocity.x, velocity.y, velocity.z));
        this.entity.f_31943_ = false;
        this.entity.m_31959_(new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
    }
    @Override public FallVector position(){
        return new FallVector(entity.m_20185_(), entity.m_20186_(), entity.m_20189_());
    }
    @Override public FallVector velocity(){
        Vec3 v = entity.m_20184_();
        return new FallVector(v.f_82479_, v.f_82480_, v.f_82481_);
    }
    @Override public void hold(FallVector position){
        entity.m_20242_(true);
        entity.m_20256_(Vec3.f_82478_);
        entity.m_6034_(position.x, position.y, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        entity.m_20242_(false);
        entity.m_20256_(new Vec3(velocity.x, velocity.y, velocity.z));
    }
    @Override public boolean alive(){
        return pendingLanding || (!SrgModernVersions.player.isEntityRemoved(entity) && entity.m_6084_());
    }
    @Override public void keepAlive(){entity.f_31942_ = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            SrgModernBackend.instance.falling.remove(SrgModernVersions.player.entityUuid(entity));
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        SrgModernBackend.instance.falling.remove(SrgModernVersions.player.entityUuid(entity));
        net.minecraft.core.BlockPos p = SrgModernVersions.player.entityBlockPos(entity);
        if(!SrgModernVersions.player.isEntityRemoved(entity))entity.m_146870_();
        failed.accept(BlockPos.toPos(p.m_123341_(), p.m_123342_(), p.m_123343_()));
    }
    @Override public void remove(){
        impactReported = true;
        SrgModernBackend.instance.falling.remove(SrgModernVersions.player.entityUuid(entity));
        if(!SrgModernVersions.player.isEntityRemoved(entity))entity.m_146870_();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        ServerLevel level = (ServerLevel)SrgModernVersions.player.entityLevel(entity);
        for(LivingEntity target : level.m_45976_(LivingEntity.class, SrgModernVersions.player.entityBox(entity))){
            SrgModernVersions.player.damageFalling(level, entity, target, damage);
        }
    }
    static final class TreeFellerFallingBlock extends FallingBlockEntity{
        private static final Field BLOCK_STATE_FIELD;
        static{
            Field f = null;
            try{
                f = FallingBlockEntity.class.getDeclaredField("f_31946_");
                f.setAccessible(true);
            }catch(ReflectiveOperationException ignored){}
            BLOCK_STATE_FIELD = f;
        }
        private final BlockState customState;
        private final SrgModernFallingBlock handle;
        TreeFellerFallingBlock(ServerLevel level, double x, double y, double z, BlockState state, SrgModernFallingBlock handle){
            super(fallingBlockType(), level);
            this.customState = state;
            this.handle = handle;
            if(BLOCK_STATE_FIELD!=null){
                try{BLOCK_STATE_FIELD.set(this, state);}
                catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
            }
            this.f_19850_ = true;
            this.m_6034_(x, y, z);
            this.f_19854_ = x;
            this.f_19855_ = y;
            this.f_19856_ = z;
            this.f_31943_ = false;
        }
        @Override public BlockState m_31980_(){return customState;}
        @Override public void m_8119_(){
            if(customState.m_60795_()){
                m_146870_();
                return;
            }
            this.f_31942_++;
            if(!this.m_20068_())SrgModernVersions.player.applyFallingGravity(this);
            this.m_6478_(MoverType.SELF, this.m_20184_());
            SrgModernVersions.player.checkInsideBlocks(this);
            if(!SrgModernVersions.player.entityOnClient(this) && this.m_6084_()){
                ServerLevel serverLevel = (ServerLevel)SrgModernVersions.player.entityLevel(this);
                net.minecraft.core.BlockPos blockPos = SrgModernVersions.player.entityBlockPos(this);
                if(this.m_20096_()){
                    this.m_20256_(this.m_20184_().m_82542_(0.7, -0.5, 0.7));
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(blockPos.m_123341_(), blockPos.m_123342_(), blockPos.m_123343_());
                        float distance = (float)SrgModernVersions.player.getFallDistance(this);
                        this.m_146870_();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        SrgModernBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            SrgModernBackend.instance.falling.remove(SrgModernVersions.player.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if(this.f_31942_>100 && (blockPos.m_123342_()<=SrgModernVersions.world.minHeight(serverLevel) || blockPos.m_123342_()>SrgModernVersions.world.maxHeight(serverLevel)) || this.f_31942_>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(blockPos.m_123341_(), blockPos.m_123342_(), blockPos.m_123343_());
                        this.m_146870_();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        SrgModernBackend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            SrgModernBackend.instance.falling.remove(SrgModernVersions.player.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }
            }
            this.m_20256_(this.m_20184_().m_82490_(0.98));
        }
        @Override public boolean m_142391_(){return false;}
        @Override public void m_142687_(RemovalReason reason){
            super.m_142687_(reason);
            if(!handle.impactReported && reason!=RemovalReason.DISCARDED && !SrgModernVersions.player.entityOnClient(this)){
                handle.finalizeOnUnload();
            }
        }
        @Override public boolean m_6097_(){return false;}
        @Override protected boolean m_7310_(Entity passenger){return false;}
    }
}
