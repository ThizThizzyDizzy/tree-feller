package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21.IntermediaryNbtOpsV1_21;
import net.minecraft.class_2487;
import net.minecraft.class_2522;
public class IntermediaryNbtOpsV1_21_2 extends IntermediaryNbtOpsV1_21{
    @Override public class_2487 parseSnbt(String snbt){
        if(!IntermediaryVersions.flatItemModifiers)return super.parseSnbt(snbt);
        try{
            return class_2522.method_67315(snbt);
        }catch(CommandSyntaxException ex){
            throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);
        }
    }
}
