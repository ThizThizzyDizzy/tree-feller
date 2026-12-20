package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.StringNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedNbtOpsV1_16 implements SrgFlattenedNbtOps{
    @Override public boolean usesComponents(){return false;}
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public String itemDataKey(){return "tag";}
    @Override public byte[] parse(String snbt){return toBytes(parseSnbt(snbt));}
    @Override public CompoundNBT parseSnbt(String snbt){
        try{return JsonToNBT.func_180713_a(snbt);}
        catch(CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);}
    }
    public static byte[] toBytes(CompoundNBT tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            CompressedStreamTools.func_74800_a(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){throw new IllegalStateException("Cannot serialize NBT", ex);}
    }
    @Override public CompoundNBT fromBytes(byte[] bytes){
        try{return CompressedStreamTools.func_152456_a(new DataInputStream(new ByteArrayInputStream(bytes)), NBTSizeTracker.field_152451_a);}
        catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT", ex);}
    }
    protected INBT stringTag(String value){return StringNBT.func_229705_a_(value);}
    @Override public byte[] writeItem(MinecraftServer server, ItemStack stack){
        if(stack==null||stack.func_190926_b())return toBytes(new CompoundNBT());
        CompoundNBT out = new CompoundNBT();
        stack.func_77955_b(out);
        return toBytes(out);
    }
    @Override public ItemStack readItem(MinecraftServer server, byte[] bytes){
        CompoundNBT tag = fromBytes(bytes);
        if(tag.func_150296_c().isEmpty())return ItemStack.field_190927_a;
        return ItemStack.func_199557_a(tag);
    }
    @Override public ItemStack withDisplay(MinecraftServer server, ItemStack stack, Screen.Entry entry){
        CompoundNBT tag = stack.func_196082_o();
        CompoundNBT display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new CompoundNBT();
        display.func_74778_a("Name", ITextComponent.Serializer.func_150696_a(new StringTextComponent(entry.title)));
        ListNBT lore = new ListNBT();
        for(String line : entry.lore)lore.add(stringTag(ITextComponent.Serializer.func_150696_a(new StringTextComponent(line))));
        display.func_218657_a("Lore", lore);
        tag.func_218657_a("display", display);
        if(entry.glint){
            ListNBT ench = new ListNBT();
            CompoundNBT dummy = new CompoundNBT();
            dummy.func_74778_a("id", "minecraft:unbreaking");
            dummy.func_74777_a("lvl", (short)1);
            ench.add(dummy);
            tag.func_218657_a("Enchantments", ench);
            tag.func_74768_a("HideFlags", tag.func_74762_e("HideFlags") | 1);
        }
        return stack;
    }
    @Override public byte[] writeBlockEntity(ServerWorld level, TileEntity entity){
        if(entity==null)return toBytes(new CompoundNBT());
        CompoundNBT out = new CompoundNBT();
        entity.func_189515_b(out);
        return toBytes(out);
    }
    @Override public void readBlockEntity(ServerWorld level, BlockState state, TileEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.func_230337_a_(state, fromBytes(bytes));
        entity.func_70296_d();
    }
    protected static String normalizeEnchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))return "unbreaking";
        if(id.equals("loot_bonus_blocks"))return "fortune";
        return id;
    }
    @Override public int enchantmentLevel(MinecraftServer server, ItemStack stack, String name){
        CompoundNBT tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("Enchantments", 9))return 0;
        String wanted = "minecraft:"+normalizeEnchantment(name);
        ListNBT list = tag.func_150295_c("Enchantments", 10);
        for(int i = 0; i<list.size(); i++){
            CompoundNBT e = list.func_150305_b(i);
            String id = SrgFlattenedMaterials.name(e.func_74779_i("id"));
            if(id.equals(wanted))return e.func_74762_e("lvl");
        }
        return 0;
    }
    @Override public ItemStack copyForDrops(MinecraftServer server, ItemStack stack, boolean fortune, boolean silkTouch){
        ItemStack copy = stack.func_77946_l();
        CompoundNBT tag = copy.func_77978_p();
        if(tag!=null&&tag.func_150297_b("Enchantments", 9)){
            ListNBT list = tag.func_150295_c("Enchantments", 10);
            ListNBT filtered = new ListNBT();
            for(int i = 0; i<list.size(); i++){
                CompoundNBT e = list.func_150305_b(i);
                String id = SrgFlattenedMaterials.name(e.func_74779_i("id"));
                if((!fortune && id.equals("minecraft:fortune")) || (!silkTouch && id.equals("minecraft:silk_touch")))continue;
                filtered.add(e.func_74737_b());
            }
            if(filtered.isEmpty())tag.func_82580_o("Enchantments");
            else tag.func_218657_a("Enchantments", filtered);
        }
        return copy;
    }
    @Override public boolean isUnbreakable(MinecraftServer server, ItemStack stack){
        CompoundNBT tag = stack.func_77978_p();
        return tag!=null && tag.func_74767_n("Unbreakable");
    }
    @Override public String customName(MinecraftServer server, ItemStack stack){
        CompoundNBT tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("display", 10))return null;
        CompoundNBT display = tag.func_74775_l("display");
        if(!display.func_150297_b("Name", 8))return null;
        return parseText(display.func_74779_i("Name"));
    }
    @Override public List<String> lore(MinecraftServer server, ItemStack stack){
        CompoundNBT tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("display", 10))return Collections.emptyList();
        CompoundNBT display = tag.func_74775_l("display");
        if(!display.func_150297_b("Lore", 9))return Collections.emptyList();
        ListNBT list = display.func_150295_c("Lore", 8);
        List<String> out = new ArrayList<>();
        for(int i = 0; i<list.size(); i++)out.add(parseText(list.func_150307_f(i)));
        return out;
    }
    protected String parseText(String raw){
        try{
            ITextComponent c = ITextComponent.Serializer.func_240643_a_(raw);
            return c==null ? raw : c.getString();
        }catch(Exception ex){
            return raw;
        }
    }
    @Override public boolean hiddenFlag(MinecraftServer server, ItemStack stack, int mask){
        CompoundNBT tag = stack.func_77978_p();
        return tag!=null && (tag.func_74762_e("HideFlags") & mask)!=0;
    }
    @Override public Integer customModelData(MinecraftServer server, ItemStack stack){
        CompoundNBT tag = stack.func_77978_p();
        return tag!=null && tag.func_150297_b("CustomModelData", 99) ? tag.func_74762_e("CustomModelData") : null;
    }
    @Override public ItemStack setCustomModelData(MinecraftServer server, ItemStack stack, Integer value){
        ItemStack copy = stack.func_77946_l();
        if(value==null){
            CompoundNBT tag = copy.func_77978_p();
            if(tag!=null)tag.func_82580_o("CustomModelData");
        }else{
            copy.func_196082_o().func_74768_a("CustomModelData", value);
        }
        return copy;
    }
    @Override public ItemStack equipTestItem(MinecraftServer server, TestItem fixture, ItemStack base){
        ItemStack stack = base.func_77946_l();
        CompoundNBT tag = stack.func_196082_o();
        if(fixture.components.hasPath("custom_name")){
            CompoundNBT display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new CompoundNBT();
            display.func_74778_a("Name", ITextComponent.Serializer.func_150696_a(new StringTextComponent(fixture.components.getString("custom_name"))));
            tag.func_218657_a("display", display);
        }
        if(fixture.components.hasPath("lore")){
            CompoundNBT display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new CompoundNBT();
            ListNBT lore = new ListNBT();
            for(String line : fixture.components.getStringList("lore")){
                lore.add(stringTag(ITextComponent.Serializer.func_150696_a(new StringTextComponent(line))));
            }
            display.func_218657_a("Lore", lore);
            tag.func_218657_a("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.func_74757_a("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.func_196085_b(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            ListNBT ench = new ListNBT();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                CompoundNBT entry = new CompoundNBT();
                entry.func_74778_a("id", SrgFlattenedMaterials.name(key));
                entry.func_74777_a("lvl", ((Number)value.unwrapped()).shortValue());
                ench.add(entry);
            });
            tag.func_218657_a("Enchantments", ench);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.func_74762_e("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
                else throw new IllegalArgumentException("Unknown fixture tooltip component: "+comp);
            }
            tag.func_74768_a("HideFlags", flags);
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
