package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_14;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15.SrgFlattenedNbtOpsV1_15;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.StringNBT;
public class SrgFlattenedNbtOpsV1_14 extends SrgFlattenedNbtOpsV1_15{
    @Override protected INBT stringTag(String value){return new StringNBT(value);}
}
