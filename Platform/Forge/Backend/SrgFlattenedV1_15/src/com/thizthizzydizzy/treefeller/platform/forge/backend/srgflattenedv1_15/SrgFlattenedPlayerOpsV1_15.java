package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
public class SrgFlattenedPlayerOpsV1_15 extends SrgFlattenedPlayerOpsV1_16_1{
    @Override public void applyFallingGravity(Entity entity){
        entity.func_213317_d(entity.func_213322_ci().func_72441_c(0.0, -0.04, 0.0));
    }
    @Override public void moveEntitySelf(Entity entity){
        entity.func_213315_a(MoverType.SELF, entity.func_213322_ci());
    }
    @Override public double[] getVelocity(Entity entity){
        Vec3d v = entity.func_213322_ci();
        return new double[]{v.field_72450_a, v.field_72448_b, v.field_72449_c};
    }
    @Override public void setVelocity(Entity entity, double x, double y, double z){
        entity.func_213317_d(new Vec3d(x, y, z));
    }
    @Override public BlockPos entityBlockPos(Entity entity){return entity.func_180425_c();}
    @Override public boolean isOnGround(Entity entity){return entity.field_70122_E;}
}
