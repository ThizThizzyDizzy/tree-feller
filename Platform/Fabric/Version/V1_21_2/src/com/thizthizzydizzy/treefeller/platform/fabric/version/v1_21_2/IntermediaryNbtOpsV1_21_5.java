package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_21_2;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
public class IntermediaryNbtOpsV1_21_5 extends IntermediaryNbtOpsV1_21_2{
    @Override protected class_2487 getCompound(class_2487 tag, String key){return tag.method_68568(key);}
    @Override protected int getInt(class_2487 tag, String key){return tag.method_10550(key).orElse(0);}
    @Override protected boolean getBoolean(class_2487 tag, String key){return tag.method_10577(key).orElse(false);}
    @Override protected String getString(class_2487 tag, String key){return tag.method_10558(key).orElse("");}
    @Override protected class_2499 getList(class_2487 tag, String key, int type){return tag.method_10554(key).orElseGet(class_2499::new);}
    @Override protected String getListString(class_2499 list, int index){return list.method_10608(index).orElse("");}
    @Override protected float getListFloat(class_2499 list, int index){return list.method_10604(index).orElse(0f);}
    @Override protected String elementAsString(class_2520 tag){return tag==null ? null : tag.method_68658().orElse(tag.toString());}
}
