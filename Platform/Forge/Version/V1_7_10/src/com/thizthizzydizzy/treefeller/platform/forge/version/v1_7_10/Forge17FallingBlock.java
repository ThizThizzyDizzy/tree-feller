package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.world.World;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.block.Block;
import net.minecraft.world.WorldServer;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.item.EntityFallingBlock;
final class Forge17FallingBlock implements FallingBlockHandle{
    final TreeFellerFallingBlock entity;
    final WorldServer world;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    boolean held;
    Forge17FallingBlock(WorldServer world, long pos, Double feetY, Block block, int meta, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.world = world;
        this.impact = impact;
        this.failed = failed;
        // This version positions falling blocks at their vertical center.
        double y = feetY==null?BlockPos.getY(pos)+0.5:feetY+0.49f;
        this.entity = new TreeFellerFallingBlock(world, BlockPos.getX(pos)+0.5, y, BlockPos.getZ(pos)+0.5, block, meta, this);
        this.entity.field_70159_w = velocity.x;
        this.entity.field_70181_x = velocity.y;
        this.entity.field_70179_y = velocity.z;
        this.entity.field_145813_c = false;
    }
    @Override public FallVector position(){return new FallVector(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);}
    @Override public FallVector velocity(){return new FallVector(entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);}
    @Override public void hold(FallVector position){
        held = true;
        entity.field_70159_w = 0;
        entity.field_70181_x = 0;
        entity.field_70179_y = 0;
        entity.func_70107_b(position.x, position.y + 0.5, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        held = false;
        entity.field_70159_w = velocity.x;
        entity.field_70181_x = velocity.y;
        entity.field_70179_y = velocity.z;
    }
    @Override public boolean alive(){return pendingLanding || !entity.field_70128_L;}
    @Override public void keepAlive(){entity.field_145812_b = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            Forge17Backend.instance.falling.remove(entity.func_110124_au());
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        Forge17Backend.instance.falling.remove(entity.func_110124_au());
        int bx = (int)Math.floor(entity.field_70165_t);
        int by = (int)Math.floor(entity.field_70163_u);
        int bz = (int)Math.floor(entity.field_70161_v);
        entity.func_70106_y();
        failed.accept(BlockPos.toPos(bx, by, bz));
    }
    @Override public void remove(){
        impactReported = true;
        Forge17Backend.instance.falling.remove(entity.func_110124_au());
        entity.func_70106_y();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        List<?> list = world.func_72839_b(entity, entity.field_70121_D);
        for(Object obj : list){
            if(obj instanceof EntityLivingBase){
                ((EntityLivingBase)obj).func_70097_a(DamageSource.field_82728_o, damage);
            }
        }
    }
    static final class TreeFellerFallingBlock extends EntityFallingBlock{
        final Block customBlock;
        final int customMeta;
        final Forge17FallingBlock handle;
        TreeFellerFallingBlock(World world, double x, double y, double z, Block block, int meta, Forge17FallingBlock handle){
            super(world, x, y, z, block, meta);
            this.customBlock = block;
            this.customMeta = meta;
            this.handle = handle;
            this.field_145813_c = false;
        }
        @Override public void func_70071_h_(){
            this.field_145812_b++;
            if(handle.held)return;
            this.field_70181_x -= 0.04;
            this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
            this.field_70159_w *= 0.98;
            this.field_70181_x *= 0.98;
            this.field_70179_y *= 0.98;
            if(!this.field_70128_L){
                int bx = (int)Math.floor(this.field_70165_t);
                int by = (int)Math.floor(this.field_70163_u);
                int bz = (int)Math.floor(this.field_70161_v);
                if(this.field_70122_E){
                    this.field_70159_w *= 0.7;
                    this.field_70179_y *= 0.7;
                    this.field_70181_x *= -0.5;
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(bx, by, bz);
                        float distance = this.field_70143_R;
                        this.func_70106_y();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        Forge17Backend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            Forge17Backend.instance.falling.remove(this.func_110124_au());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if((this.field_145812_b>100 && (by<1 || by>256)) || this.field_145812_b>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(bx, by, bz);
                        this.func_70106_y();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        Forge17Backend.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            Forge17Backend.instance.falling.remove(this.func_110124_au());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                }
            }
        }
    }
}
