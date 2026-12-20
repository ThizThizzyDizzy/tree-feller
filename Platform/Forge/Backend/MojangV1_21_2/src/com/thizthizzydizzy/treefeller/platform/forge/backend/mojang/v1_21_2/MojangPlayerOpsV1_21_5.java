package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import net.minecraft.world.entity.Entity;
public class MojangPlayerOpsV1_21_5 extends MojangPlayerOpsV1_21_2{
    @Override public double getFallDistance(Entity entity){return entity.fallDistance;}
    @Override public void setFallDistance(Entity entity, double distance){entity.fallDistance = distance;}
}
