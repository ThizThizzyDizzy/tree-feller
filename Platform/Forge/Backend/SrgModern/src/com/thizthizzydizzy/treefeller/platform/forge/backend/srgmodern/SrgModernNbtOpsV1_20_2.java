package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
public class SrgModernNbtOpsV1_20_2 implements SrgModernNbtOps{
    @Override public boolean usesComponents(){return false;}
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public String itemDataKey(){return "tag";}
    @Override public byte[] parse(String snbt){return toBytes(parseSnbt(snbt));}
    @Override public CompoundTag parseSnbt(String snbt){
        try{return TagParser.m_129359_(snbt);}
        catch(CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);}
    }
    public static byte[] toBytes(CompoundTag tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.m_128941_(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){throw new IllegalStateException("Cannot serialize NBT", ex);}
    }
    @Override public CompoundTag fromBytes(byte[] bytes){
        try{return NbtIo.m_128928_(new DataInputStream(new ByteArrayInputStream(bytes)));}
        catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT", ex);}
    }
    @Override public byte[] writeItem(MinecraftServer server, ItemStack stack){
        if(stack==null||stack.m_41619_())return toBytes(new CompoundTag());
        CompoundTag out = new CompoundTag();
        stack.m_41739_(out);
        return toBytes(out);
    }
    @Override public ItemStack readItem(MinecraftServer server, byte[] bytes){
        CompoundTag tag = fromBytes(bytes);
        if(tag.m_128456_())return ItemStack.f_41583_;
        return ItemStack.m_41712_(tag);
    }
    protected Component literal(String text){return Component.m_237113_(text);}
    @Override public ItemStack withDisplay(MinecraftServer server, ItemStack stack, Screen.Entry entry){
        CompoundTag tag = stack.m_41784_();
        CompoundTag display = tag.m_128425_("display", 10) ? tag.m_128469_("display") : new CompoundTag();
        display.m_128359_("Name", Component.Serializer.m_130703_(literal(entry.title)));
        ListTag lore = new ListTag();
        for(String line : entry.lore)lore.add(StringTag.m_129297_(Component.Serializer.m_130703_(literal(line))));
        display.m_128365_("Lore", lore);
        tag.m_128365_("display", display);
        if(entry.glint){
            ListTag ench = new ListTag();
            CompoundTag dummy = new CompoundTag();
            dummy.m_128359_("id", "minecraft:unbreaking");
            dummy.m_128376_("lvl", (short)1);
            ench.add(dummy);
            tag.m_128365_("Enchantments", ench);
            tag.m_128405_("HideFlags", tag.m_128451_("HideFlags") | 1);
        }
        return stack;
    }
    @Override public byte[] writeBlockEntity(ServerLevel level, BlockEntity entity){
        return entity==null ? toBytes(new CompoundTag()) : toBytes(entity.m_187480_());
    }
    @Override public void readBlockEntity(ServerLevel level, BlockState state, BlockEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.m_142466_(fromBytes(bytes));
        entity.m_6596_();
    }
    protected static String normalizeEnchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))return "unbreaking";
        if(id.equals("loot_bonus_blocks"))return "fortune";
        return id;
    }
    @Override public int enchantmentLevel(MinecraftServer server, ItemStack stack, String name){
        CompoundTag tag = stack.m_41783_();
        if(tag==null||!tag.m_128425_("Enchantments", 9))return 0;
        String wanted = "minecraft:"+normalizeEnchantment(name);
        ListTag list = tag.m_128437_("Enchantments", 10);
        for(int i = 0; i<list.size(); i++){
            CompoundTag e = list.m_128728_(i);
            String id = SrgModernMaterials.name(e.m_128461_("id"));
            if(id.equals(wanted))return e.m_128451_("lvl");
        }
        return 0;
    }
    @Override public ItemStack copyForDrops(MinecraftServer server, ItemStack stack, boolean fortune, boolean silkTouch){
        ItemStack copy = stack.m_41777_();
        CompoundTag tag = copy.m_41783_();
        if(tag!=null&&tag.m_128425_("Enchantments", 9)){
            ListTag list = tag.m_128437_("Enchantments", 10);
            ListTag filtered = new ListTag();
            for(int i = 0; i<list.size(); i++){
                CompoundTag e = list.m_128728_(i);
                String id = SrgModernMaterials.name(e.m_128461_("id"));
                if((!fortune && id.equals("minecraft:fortune")) || (!silkTouch && id.equals("minecraft:silk_touch")))continue;
                filtered.add(e.m_6426_());
            }
            if(filtered.isEmpty())tag.m_128473_("Enchantments");
            else tag.m_128365_("Enchantments", filtered);
        }
        return copy;
    }
    @Override public boolean isUnbreakable(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.m_41783_();
        return tag!=null && tag.m_128471_("Unbreakable");
    }
    @Override public String customName(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.m_41783_();
        if(tag==null||!tag.m_128425_("display", 10))return null;
        CompoundTag display = tag.m_128469_("display");
        if(!display.m_128425_("Name", 8))return null;
        return parseText(display.m_128461_("Name"));
    }
    @Override public List<String> lore(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.m_41783_();
        if(tag==null||!tag.m_128425_("display", 10))return Collections.emptyList();
        CompoundTag display = tag.m_128469_("display");
        if(!display.m_128425_("Lore", 9))return Collections.emptyList();
        ListTag list = display.m_128437_("Lore", 8);
        List<String> out = new ArrayList<>();
        for(int i = 0; i<list.size(); i++)out.add(parseText(list.m_128778_(i)));
        return out;
    }
    protected String parseText(String raw){
        try{
            Component c = Component.Serializer.m_130701_(raw);
            return c==null ? raw : c.getString();
        }catch(Exception ex){
            return raw;
        }
    }
    @Override public boolean hiddenFlag(MinecraftServer server, ItemStack stack, int mask){
        CompoundTag tag = stack.m_41783_();
        return tag!=null && (tag.m_128451_("HideFlags") & mask)!=0;
    }
    @Override public Integer customModelData(MinecraftServer server, ItemStack stack){
        CompoundTag tag = stack.m_41783_();
        return tag!=null && tag.m_128425_("CustomModelData", 99) ? tag.m_128451_("CustomModelData") : null;
    }
    @Override public ItemStack setCustomModelData(MinecraftServer server, ItemStack stack, Integer value){
        ItemStack copy = stack.m_41777_();
        if(value==null){
            CompoundTag tag = copy.m_41783_();
            if(tag!=null)tag.m_128473_("CustomModelData");
        }else{
            copy.m_41784_().m_128405_("CustomModelData", value);
        }
        return copy;
    }
    @Override public ItemStack equipTestItem(MinecraftServer server, TestItem fixture, ItemStack base){
        ItemStack stack = base.m_41777_();
        CompoundTag tag = stack.m_41784_();
        if(fixture.components.hasPath("custom_name")){
            CompoundTag display = tag.m_128425_("display", 10) ? tag.m_128469_("display") : new CompoundTag();
            display.m_128359_("Name", Component.Serializer.m_130703_(literal(fixture.components.getString("custom_name"))));
            tag.m_128365_("display", display);
        }
        if(fixture.components.hasPath("lore")){
            CompoundTag display = tag.m_128425_("display", 10) ? tag.m_128469_("display") : new CompoundTag();
            ListTag lore = new ListTag();
            for(String line : fixture.components.getStringList("lore")){
                lore.add(StringTag.m_129297_(Component.Serializer.m_130703_(literal(line))));
            }
            display.m_128365_("Lore", lore);
            tag.m_128365_("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.m_128379_("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.m_41721_(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            ListTag ench = new ListTag();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                CompoundTag entry = new CompoundTag();
                entry.m_128359_("id", SrgModernMaterials.name(key));
                entry.m_128376_("lvl", ((Number)value.unwrapped()).shortValue());
                ench.add(entry);
            });
            tag.m_128365_("Enchantments", ench);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.m_128451_("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
                else throw new IllegalArgumentException("Unknown fixture tooltip component: "+comp);
            }
            tag.m_128405_("HideFlags", flags);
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
