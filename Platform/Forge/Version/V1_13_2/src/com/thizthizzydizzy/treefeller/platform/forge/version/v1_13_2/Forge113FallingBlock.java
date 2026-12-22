package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.world.WorldServer;
final class Forge113FallingBlock implements FallingBlockHandle{
    @SuppressWarnings("unchecked")
    private static EntityType<EntityFallingBlock> fallingBlockType(){
        return (EntityType<EntityFallingBlock>)Forge113Ops.entityType("minecraft:falling_block");
    }
    final TreeFellerFallingBlock entity;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    Forge113FallingBlock(WorldServer level, long pos, Double feetY, IBlockState state, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.impact = impact;
        this.failed = failed;
        this.entity = new TreeFellerFallingBlock(level, BlockPos.getX(pos)+0.5, feetY==null?BlockPos.getY(pos):feetY, BlockPos.getZ(pos)+0.5, state, this);
        Forge113Ops.setVelocity(this.entity, velocity.x, velocity.y, velocity.z);
        this.entity.field_145813_c = false;
        this.entity.func_184530_a(new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
    }
    @Override public FallVector position(){
        return new FallVector(Forge113Ops.entityX(entity), Forge113Ops.entityY(entity), Forge113Ops.entityZ(entity));
    }
    @Override public FallVector velocity(){
        double[] v = Forge113Ops.getVelocity(entity);
        return new FallVector(v[0], v[1], v[2]);
    }
    @Override public void hold(FallVector position){
        entity.func_189654_d(true);
        Forge113Ops.setVelocity(entity, 0, 0, 0);
        entity.func_70107_b(position.x, position.y, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        entity.func_189654_d(false);
        Forge113Ops.setVelocity(entity, velocity.x, velocity.y, velocity.z);
    }
    @Override public boolean alive(){
        return pendingLanding || (!Forge113Ops.isEntityRemoved(entity) && entity.func_70089_S());
    }
    @Override public void keepAlive(){entity.field_145812_b = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            Forge113Backend.instance.falling.remove(Forge113Ops.entityUuid(entity));
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        Forge113Backend.instance.falling.remove(Forge113Ops.entityUuid(entity));
        net.minecraft.util.math.BlockPos p = Forge113Ops.entityBlockPos(entity);
        if(!Forge113Ops.isEntityRemoved(entity))entity.func_70106_y();
        failed.accept(BlockPos.toPos(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()));
    }
    @Override public void remove(){
        impactReported = true;
        Forge113Backend.instance.falling.remove(Forge113Ops.entityUuid(entity));
        if(!Forge113Ops.isEntityRemoved(entity))entity.func_70106_y();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        WorldServer level = (WorldServer)Forge113Ops.entityLevel(entity);
        for(EntityLivingBase target : level.func_72872_a(EntityLivingBase.class, Forge113Ops.entityBox(entity))){
            Forge113Ops.damageFalling(level, entity, target, damage);
        }
    }
    static final class TreeFellerFallingBlock extends EntityFallingBlock{
        private static final Field BLOCK_STATE_FIELD;
        static{
            Field f = null;
            try{
                f = EntityFallingBlock.class.getDeclaredField("field_175132_d");
                f.setAccessible(true);
            }catch(ReflectiveOperationException ignored){}
            BLOCK_STATE_FIELD = f;
        }
        private final IBlockState customState;
        private final Forge113FallingBlock handle;
        TreeFellerFallingBlock(WorldServer level, double x, double y, double z, IBlockState state, Forge113FallingBlock handle){
            super(level);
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
        @Override public IBlockState func_195054_l(){return customState;}
        @Override public void func_70071_h_(){
            if(customState.func_196958_f()){
                func_70106_y();
                return;
            }
            this.field_145812_b++;
            if(!this.func_189652_ae())Forge113Ops.applyFallingGravity(this);
            Forge113Ops.moveEntitySelf(this);
            if(!Forge113Ops.entityOnClient(this) && this.func_70089_S()){
                WorldServer serverLevel = (WorldServer)Forge113Ops.entityLevel(this);
                net.minecraft.util.math.BlockPos blockPos = Forge113Ops.entityBlockPos(this);
                if(Forge113Ops.isOnGround(this)){
                    double[] v = Forge113Ops.getVelocity(this);
                    Forge113Ops.setVelocity(this, v[0]*0.7, v[1]*-0.5, v[2]*0.7);
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(blockPos.func_177958_n(), blockPos.func_177956_o(), blockPos.func_177952_p());
                        float distance = (float)Forge113Ops.getFallDistance(this);
                        this.func_70106_y();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        Forge113Backend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            Forge113Backend.instance.falling.remove(Forge113Ops.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if(this.field_145812_b>100 && (blockPos.func_177956_o()<=Forge113Ops.minHeight(serverLevel) || blockPos.func_177956_o()>Forge113Ops.maxHeight(serverLevel)) || this.field_145812_b>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(blockPos.func_177958_n(), blockPos.func_177956_o(), blockPos.func_177952_p());
                        this.func_70106_y();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        Forge113Backend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            Forge113Backend.instance.falling.remove(Forge113Ops.entityUuid(this));
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }
            }
            double[] v = Forge113Ops.getVelocity(this);
            Forge113Ops.setVelocity(this, v[0]*0.98, v[1]*0.98, v[2]*0.98);
        }
        @Override public void func_70106_y(){
            super.func_70106_y();
            if(!handle.impactReported && !Forge113Ops.entityOnClient(this)){
                handle.finalizeOnUnload();
            }
        }
    }
}
