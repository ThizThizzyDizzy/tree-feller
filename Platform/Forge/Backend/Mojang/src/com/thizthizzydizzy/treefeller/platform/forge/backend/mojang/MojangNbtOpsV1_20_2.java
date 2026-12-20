package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class MojangNbtOpsV1_20_2 implements MojangNbtOps{
    @Override public boolean usesComponents(){return false;}
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public String itemDataKey(){return "tag";}
    @Override public byte[] parse(String snbt){return toBytes(parseSnbt(snbt));}
    @Override public CompoundTag parseSnbt(String snbt){
        try{return TagParser.parseTag(snbt);}
        catch(CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);}
    }
    public static byte[] toBytes(CompoundTag tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.write(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){throw new IllegalStateException("Cannot serialize NBT", ex);}
    }
    @Override public CompoundTag fromBytes(byte[] bytes){
        try{return NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes)), NbtAccounter.unlimitedHeap());}
        catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT", ex);}
    }
    @Override public byte[] writeItem(MinecraftServer server, ItemStack stack){
        if(stack==null||stack.isEmpty())return toBytes(new CompoundTag());
        CompoundTag out = new CompoundTag();
        stack.save(out);
        return toBytes(out);
    }
    @Override public ItemStack readItem(MinecraftServer server, byte[] bytes){
        CompoundTag tag = fromBytes(bytes);
        if(tag.isEmpty())return ItemStack.EMPTY;
        return ItemStack.of(tag);
    }
    @Override public ItemStack withDisplay(MinecraftServer server, ItemStack stack, Screen.Entry entry){
        CompoundTag tag = stack.getOrCreateTag();
        CompoundTag display = tag.contains("display", 10) ? tag.getCompound("display") : new CompoundTag();
        display.putString("Name", Component.Serializer.toJson(Component.literal(entry.title)));
        ListTag lore = new ListTag();
        for(String line : entry.lore)lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(line))));
        display.put("Lore", lore);
        tag.put("display", display);
        if(entry.glint){
            ListTag ench = new ListTag();
            CompoundTag dummy = new CompoundTag();
            dummy.putString("id", "minecraft:unbreaking");
            dummy.putShort("lvl", (short)1);
            ench.add(dummy);
            tag.put("Enchantments", ench);
            tag.putInt("HideFlags", tag.getInt("HideFlags") | 1);
        }
        return stack;
    }
    @Override public byte[] writeBlockEntity(ServerLevel level, BlockEntity entity){
        return entity==null ? toBytes(new CompoundTag()) : toBytes(entity.saveWithFullMetadata());
    }
    @Override public void readBlockEntity(ServerLevel level, BlockState state, BlockEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.load(fromBytes(bytes));
        entity.setChanged();
    }
    protected static String normalizeEnchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))return "unbreaking";
        if(id.equals("loot_bonus_blocks"))return "fortune";
        return id;
    }
    @Override public int enchantmentLevel(MinecraftServer server, ItemStack stack, String name){
        CompoundTag tag = stack.getTag();
        if(tag==null||!tag.contains("Enchantments", 9))return 0;
        String wanted = "minecraft:"+normalizeEnchantment(name);
        ListTag list = tag.getList("Enchantments", 10);
        for(int i = 0; i<list.size(); i++){
            CompoundTag e = list.getCompound(i);
            String id = MojangMaterials.name(e.getString("id"));
            if(id.equals(wanted))return e.getInt("lvl");
        }
        return 0;
    }
    @Override public ItemStack copyForDrops(MinecraftServer server, ItemStack stack, boolean fortune, boolean silkTouch){
        ItemStack copy = stack.copy();
        CompoundTag tag = copy.getTag();
        if(tag!=null&&tag.contains("Enchantments", 9)){
            ListTag list = tag.getList("Enchantments", 10);
            ListTag filtered = new ListTag();
            for(int i = 0; i<list.size(); i++){
                CompoundTag e = list.getCompound(i);
                String id = MojangMaterials.name(e.getString("id"));
                if((!fortune && id.equals("minecraft:fortune")) || (!silkTouch && id.equals("minecraft:silk_touch")))continue;
                filtered.add(e.copy());
            }
            if(filtered.isEmpty())tag.remove("Enchantments");
            else tag.put("Enchantments", filtered);
        }
        return copy;
    }
    @Override public boolean isUnbreakable(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.getTag();
        return tag!=null && tag.getBoolean("Unbreakable");
    }
    @Override public String customName(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.getTag();
        if(tag==null||!tag.contains("display", 10))return null;
        CompoundTag display = tag.getCompound("display");
        if(!display.contains("Name", 8))return null;
        return parseText(display.getString("Name"));
    }
    @Override public List<String> lore(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.getTag();
        if(tag==null||!tag.contains("display", 10))return Collections.emptyList();
        CompoundTag display = tag.getCompound("display");
        if(!display.contains("Lore", 9))return Collections.emptyList();
        ListTag list = display.getList("Lore", 8);
        List<String> out = new ArrayList<>();
        for(int i = 0; i<list.size(); i++)out.add(parseText(list.getString(i)));
        return out;
    }
    protected String parseText(String raw){
        try{
            Component c = Component.Serializer.fromJson(raw);
            return c==null ? raw : c.getString();
        }catch(Exception ex){
            return raw;
        }
    }
    @Override public boolean hiddenFlag(MinecraftServer server, ItemStack stack, int mask){
        CompoundTag tag = stack.getTag();
        return tag!=null && (tag.getInt("HideFlags") & mask)!=0;
    }
    @Override public Integer customModelData(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.getTag();
        return tag!=null && tag.contains("CustomModelData", 99) ? tag.getInt("CustomModelData") : null;
    }
    @Override public ItemStack setCustomModelData(MinecraftServer server, ItemStack stack, Integer value){
        ItemStack copy = stack.copy();
        if(value==null){
            CompoundTag tag = copy.getTag();
            if(tag!=null)tag.remove("CustomModelData");
        }else{
            copy.getOrCreateTag().putInt("CustomModelData", value);
        }
        return copy;
    }
    @Override public ItemStack equipTestItem(MinecraftServer server, TestItem fixture, ItemStack base){
        ItemStack stack = base.copy();
        CompoundTag tag = stack.getOrCreateTag();
        if(fixture.components.hasPath("custom_name")){
            CompoundTag display = tag.contains("display", 10) ? tag.getCompound("display") : new CompoundTag();
            display.putString("Name", Component.Serializer.toJson(Component.literal(fixture.components.getString("custom_name"))));
            tag.put("display", display);
        }
        if(fixture.components.hasPath("lore")){
            CompoundTag display = tag.contains("display", 10) ? tag.getCompound("display") : new CompoundTag();
            ListTag lore = new ListTag();
            for(String line : fixture.components.getStringList("lore")){
                lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(line))));
            }
            display.put("Lore", lore);
            tag.put("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.putBoolean("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.setDamageValue(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            ListTag ench = new ListTag();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                CompoundTag entry = new CompoundTag();
                entry.putString("id", MojangMaterials.name(key));
                entry.putShort("lvl", ((Number)value.unwrapped()).shortValue());
                ench.add(entry);
            });
            tag.put("Enchantments", ench);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.getInt("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
                else throw new IllegalArgumentException("Unknown fixture tooltip component: "+comp);
            }
            tag.putInt("HideFlags", flags);
        }
        if(fixture.components.hasPath("can_break")){
            stack = readItem(server, fixture.canBreak(this, writeItem(server, stack), false, false));
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(writeItem(server, stack));
            NbtCompound data = NbtCompound.read(parse(fixture.customData));
            stack = readItem(server, serialized.withChild("tag", serialized.child("tag").merge(data)).bytes());
        }
        return stack;
    }
}
