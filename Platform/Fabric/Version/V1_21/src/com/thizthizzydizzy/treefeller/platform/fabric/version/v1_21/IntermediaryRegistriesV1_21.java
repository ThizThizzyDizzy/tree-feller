package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.FabricMaterialsV1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3.IntermediaryRegistriesV1_19_3;
import java.util.Map;
import net.minecraft.class_1887;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;
public class IntermediaryRegistriesV1_21 extends IntermediaryRegistriesV1_19_3{
    @Override public class_2960 id(String value){
        return class_2960.method_60654(FabricMaterialsV1_14.name(value));
    }
    @Override public void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        class_2378<class_1887> registry = server.method_30611().method_30530(class_7924.field_41265);
        for(class_1887 ench : registry){
            class_2960 key = registry.method_10221(ench);
            if(key!=null)out.put(key.toString(), ench);
        }
    }
}
