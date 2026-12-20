package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_6.MojangNbtOpsV1_21_6;
import net.minecraft.nbt.CompoundTag;
public class MojangNbtOpsV1_21_11 extends MojangNbtOpsV1_21_6{
    @Override protected void removeKey(CompoundTag tag, String key){tag.remove(key);}
}
