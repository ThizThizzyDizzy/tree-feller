package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
public class MojangNbtOpsV1_21_5 extends MojangNbtOpsV1_21_2{
    @Override public CompoundTag parseSnbt(String snbt){
        try{return TagParser.parseCompoundFully(snbt);}
        catch(CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);}
    }
    @Override protected CompoundTag getCompound(CompoundTag tag, String key){return tag.getCompoundOrEmpty(key);}
    @Override protected int getInt(CompoundTag tag, String key){return tag.getIntOr(key, 0);}
    @Override protected boolean getBoolean(CompoundTag tag, String key){return tag.getBooleanOr(key, false);}
    @Override protected String getString(CompoundTag tag, String key){return tag.getStringOr(key, "");}
    @Override protected ListTag getList(CompoundTag tag, String key, int type){return tag.getListOrEmpty(key);}
    @Override protected String getListString(ListTag list, int index){return list.getStringOr(index, "");}
    @Override protected float getListFloat(ListTag list, int index){return list.getFloatOr(index, 0f);}
    @Override protected String elementAsString(Tag tag){
        if(tag instanceof StringTag)return ((StringTag)tag).value();
        return tag==null ? null : tag.toString();
    }
    @Override protected Set<String> keys(CompoundTag tag){return tag.keySet();}
}
