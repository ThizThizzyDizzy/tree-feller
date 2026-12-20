package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_14;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15.SrgFlattenedPlayerOpsV1_15;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
public class SrgFlattenedPlayerOpsV1_14 extends SrgFlattenedPlayerOpsV1_15{
    @Override public double entityX(Entity entity){return entity.field_70165_t;}
    @Override public double entityY(Entity entity){return entity.field_70163_u;}
    @Override public double entityZ(Entity entity){return entity.field_70161_v;}
    @Override public boolean isSneaking(ServerPlayerEntity player){return player.func_70093_af();}
    @Override public void setSneaking(ServerPlayerEntity player, boolean sneaking){player.func_70095_a(sneaking);}
}
