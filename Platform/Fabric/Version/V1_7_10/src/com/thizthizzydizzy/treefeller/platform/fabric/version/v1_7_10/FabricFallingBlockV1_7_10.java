package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.class_1150;
import net.minecraft.class_1699;
import net.minecraft.class_197;
import net.minecraft.class_795;
import net.minecraft.class_856;
import net.minecraft.class_963;
final class FabricFallingBlockV1_7_10 implements FallingBlockHandle{
    final TreeFellerFallingBlock entity;
    final class_795 world;
    final BiConsumer<Long, Float> impact;
    final LongConsumer failed;
    boolean impactReported;
    boolean pendingLanding;
    Runnable pendingOutcome;
    boolean held;
    FabricFallingBlockV1_7_10(class_795 world, long pos, Double feetY, class_197 block, int meta, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        this.world = world;
        this.impact = impact;
        this.failed = failed;
        // This version positions falling blocks at their vertical center.
        double y = feetY==null?BlockPos.getY(pos)+0.5:feetY+0.49f;
        this.entity = new TreeFellerFallingBlock(world, BlockPos.getX(pos)+0.5, y, BlockPos.getZ(pos)+0.5, block, meta, this);
        this.entity.field_3255 = velocity.x;
        this.entity.field_3256 = velocity.y;
        this.entity.field_3257 = velocity.z;
        this.entity.field_3891 = false;
    }
    @Override public FallVector position(){return new FallVector(entity.field_3252, entity.field_3253, entity.field_3254);}
    @Override public FallVector velocity(){return new FallVector(entity.field_3255, entity.field_3256, entity.field_3257);}
    @Override public void hold(FallVector position){
        held = true;
        entity.field_3255 = 0;
        entity.field_3256 = 0;
        entity.field_3257 = 0;
        entity.method_2522(position.x, position.y + 0.5, position.z);
        keepAlive();
    }
    @Override public void release(FallVector velocity){
        held = false;
        entity.field_3255 = velocity.x;
        entity.field_3256 = velocity.y;
        entity.field_3257 = velocity.z;
    }
    @Override public boolean alive(){return pendingLanding || !entity.field_3204;}
    @Override public void keepAlive(){entity.field_3890 = 1;}
    void finalizeOnUnload(){
        if(pendingOutcome!=null){
            Runnable action = pendingOutcome;
            pendingOutcome = null;
            pendingLanding = false;
            FabricBackendV1_7_10.instance.falling.remove(entity.method_6099());
            action.run();
            return;
        }
        if(impactReported)return;
        impactReported = true;
        FabricBackendV1_7_10.instance.falling.remove(entity.method_6099());
        int bx = (int)Math.floor(entity.field_3252);
        int by = (int)Math.floor(entity.field_3253);
        int bz = (int)Math.floor(entity.field_3254);
        entity.method_2563();
        failed.accept(BlockPos.toPos(bx, by, bz));
    }
    @Override public void remove(){
        impactReported = true;
        FabricBackendV1_7_10.instance.falling.remove(entity.method_6099());
        entity.method_2563();
    }
    @Override public void damageOverlappingEntities(float damage){
        if(damage<=0f)return;
        List<?> list = world.method_3665(entity, entity.field_3196);
        for(Object obj : list){
            if(obj instanceof class_1699){
                ((class_1699)obj).method_2499(class_856.field_5313, damage);
            }
        }
    }
    static final class TreeFellerFallingBlock extends class_963{
        final class_197 customBlock;
        final int customMeta;
        final FabricFallingBlockV1_7_10 handle;
        TreeFellerFallingBlock(class_1150 world, double x, double y, double z, class_197 block, int meta, FabricFallingBlockV1_7_10 handle){
            super(world, x, y, z, block, meta);
            this.customBlock = block;
            this.customMeta = meta;
            this.handle = handle;
            this.field_3891 = false;
        }
        @Override public void method_2558(){
            this.field_3890++;
            if(handle.held)return;
            this.field_3256 -= 0.04;
            this.method_2539(this.field_3255, this.field_3256, this.field_3257);
            this.field_3255 *= 0.98;
            this.field_3256 *= 0.98;
            this.field_3257 *= 0.98;
            if(!this.field_3204){
                int bx = (int)Math.floor(this.field_3252);
                int by = (int)Math.floor(this.field_3253);
                int bz = (int)Math.floor(this.field_3254);
                if(this.field_3197){
                    this.field_3255 *= 0.7;
                    this.field_3257 *= 0.7;
                    this.field_3256 *= -0.5;
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long landingPos = BlockPos.toPos(bx, by, bz);
                        float distance = this.field_3210;
                        this.method_2563();
                        Runnable action = () -> handle.impact.accept(landingPos, distance);
                        handle.pendingOutcome = action;
                        FabricBackendV1_7_10.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            FabricBackendV1_7_10.instance.falling.remove(this.method_6099());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                    return;
                }else if((this.field_3890>100 && (by<1 || by>256)) || this.field_3890>600){
                    if(!handle.impactReported){
                        handle.impactReported = true;
                        handle.pendingLanding = true;
                        long failPos = BlockPos.toPos(bx, by, bz);
                        this.method_2563();
                        Runnable action = () -> handle.failed.accept(failPos);
                        handle.pendingOutcome = action;
                        FabricBackendV1_7_10.instance.connector.schedule(1, () -> {
                            if(handle.pendingOutcome!=action)return;
                            handle.pendingOutcome = null;
                            FabricBackendV1_7_10.instance.falling.remove(this.method_6099());
                            try{action.run();}
                            finally{handle.pendingLanding = false;}
                        });
                    }
                }
            }
        }
    }
}
