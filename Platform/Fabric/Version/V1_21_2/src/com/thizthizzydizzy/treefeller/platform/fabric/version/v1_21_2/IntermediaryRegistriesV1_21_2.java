package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21.IntermediaryRegistriesV1_21;
import net.minecraft.class_1299;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_7923;
public class IntermediaryRegistriesV1_21_2 extends IntermediaryRegistriesV1_21{
    @Override public class_1299<?> entityType(String id){
        return class_7923.field_41177.method_63535(id(id));
    }
    @Override public String soundId(class_3414 sound){
        return sound==null ? "" : sound.comp_3319().toString();
    }
    @Override public class_3414 soundOrCreate(String id){
        class_2960 key = id(id);
        class_3414 sound = class_7923.field_41172.method_63535(key);
        return sound!=null ? sound : class_3414.method_47908(key);
    }
}
