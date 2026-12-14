package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_6;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2.IntermediaryPlayerOpsV1_21_5;
import net.minecraft.class_11352;
import net.minecraft.class_1297;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_8942;
public class IntermediaryPlayerOpsV1_21_6 extends IntermediaryPlayerOpsV1_21_5{
    @Override public void setArmorStandMarker(class_1297 stand, class_3218 world, double x, double y, double z){
        stand.method_5648(true);
        stand.method_5684(true);
        stand.method_5875(true);
        class_2487 nbt = new class_2487();
        nbt.method_10556("Marker", true);
        nbt.method_10556("Invisible", true);
        nbt.method_10556("Invulnerable", true);
        nbt.method_10556("NoGravity", true);
        stand.method_5651(class_11352.method_71417(class_8942.field_60348, world.method_30349(), nbt));
        setEntityPos(stand, x, y, z);
    }
}
