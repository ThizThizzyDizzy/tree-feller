package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_6;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2.MojangPlayerOpsV1_21_5;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.storage.TagValueInput;
public class MojangPlayerOpsV1_21_6 extends MojangPlayerOpsV1_21_5{
    @Override public ServerLevel playerWorld(ServerPlayer player){return player.level();}
    @Override public void setArmorStandMarker(Entity entity, ServerLevel level, double x, double y, double z){
        ArmorStand stand = (ArmorStand)entity;
        stand.setInvisible(true);
        stand.setInvulnerable(true);
        stand.setNoGravity(true);
        CompoundTag nbt = new CompoundTag();
        nbt.putBoolean("Marker", true);
        nbt.putBoolean("Invisible", true);
        nbt.putBoolean("Invulnerable", true);
        nbt.putBoolean("NoGravity", true);
        stand.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), nbt));
        stand.setPos(x, y, z);
    }
}
