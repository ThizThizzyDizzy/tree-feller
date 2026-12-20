package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangVersions;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_20_5.MojangPlayerOpsV1_20_5;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
public class MojangPlayerOpsV1_21_2 extends MojangPlayerOpsV1_20_5{
    @Override public void damageEntity(ServerLevel level, LivingEntity target, float damage){
        target.hurtServer(level, level.damageSources().generic(), damage);
    }
    @Override public void damageFalling(ServerLevel level, Entity source, LivingEntity target, float damage){
        target.hurtServer(level, level.damageSources().fallingBlock(source), damage);
    }
    @Override protected void observeExplosion(ClientboundExplodePacket packet, PacketSink sink){
        // Handled by MojangWorldOpsV1_21_2.createExplosion
    }
    @Override public Entity spawnVillager(ServerLevel level, double x, double y, double z){
        EntityType<?> type = MojangVersions.registries.entityType("minecraft:villager");
        Mob target = (Mob)type.create(level, EntitySpawnReason.COMMAND);
        if(target==null)throw new IllegalStateException("Cannot spawn villager target");
        target.setPos(x, y, z);
        target.setNoAi(true);
        target.setHealth(20.0f);
        level.addFreshEntity(target);
        return target;
    }
}
