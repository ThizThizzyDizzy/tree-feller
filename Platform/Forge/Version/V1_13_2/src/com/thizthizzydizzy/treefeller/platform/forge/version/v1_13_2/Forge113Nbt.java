package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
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
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
public final class Forge113Nbt implements NbtAccess{
    public static final Forge113Nbt INSTANCE = new Forge113Nbt();
    private Forge113Nbt(){}
    public boolean usesComponents(){return false;}
    public boolean supportsExtendedReach(){return false;}
    public String itemDataKey(){return "tag";}
    @Override public byte[] parse(String snbt){return toBytes(parseSnbt(snbt));}
    public NBTTagCompound parseSnbt(String snbt){
        try{return JsonToNBT.func_180713_a(snbt);}
        catch(CommandSyntaxException ex){throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);}
    }
    public static byte[] toBytes(NBTTagCompound tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            CompressedStreamTools.func_74800_a(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){throw new IllegalStateException("Cannot serialize NBT", ex);}
    }
    public NBTTagCompound fromBytes(byte[] bytes){
        try{return CompressedStreamTools.func_74794_a(new DataInputStream(new ByteArrayInputStream(bytes)));}
        catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT", ex);}
    }
    public byte[] writeItem(MinecraftServer server, ItemStack stack){
        if(stack==null||stack.func_190926_b())return toBytes(new NBTTagCompound());
        NBTTagCompound out = new NBTTagCompound();
        stack.func_77955_b(out);
        return toBytes(out);
    }
    public ItemStack readItem(MinecraftServer server, byte[] bytes){
        NBTTagCompound tag = fromBytes(bytes);
        if(tag.func_150296_c().isEmpty())return ItemStack.field_190927_a;
        return ItemStack.func_199557_a(tag);
    }
    public ItemStack withDisplay(MinecraftServer server, ItemStack stack, Screen.Entry entry){
        NBTTagCompound tag = stack.func_196082_o();
        NBTTagCompound display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new NBTTagCompound();
        display.func_74778_a("Name", ITextComponent.Serializer.func_150696_a(new TextComponentString(entry.title)));
        NBTTagList lore = new NBTTagList();
        for(String line : entry.lore)lore.add(new NBTTagString(line));
        display.func_74782_a("Lore", lore);
        tag.func_74782_a("display", display);
        if(entry.glint){
            NBTTagList ench = new NBTTagList();
            NBTTagCompound dummy = new NBTTagCompound();
            dummy.func_74778_a("id", "minecraft:unbreaking");
            dummy.func_74777_a("lvl", (short)1);
            ench.add(dummy);
            tag.func_74782_a("Enchantments", ench);
            tag.func_74768_a("HideFlags", tag.func_74762_e("HideFlags") | 1);
        }
        return stack;
    }
    public byte[] writeBlockEntity(WorldServer level, TileEntity entity){
        if(entity==null)return toBytes(new NBTTagCompound());
        NBTTagCompound out = new NBTTagCompound();
        entity.func_189515_b(out);
        return toBytes(out);
    }
    public void readBlockEntity(WorldServer level, IBlockState state, TileEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.func_145839_a(fromBytes(bytes));
        entity.func_70296_d();
    }
    private static String normalizeEnchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))return "unbreaking";
        if(id.equals("loot_bonus_blocks"))return "fortune";
        return id;
    }
    public int enchantmentLevel(MinecraftServer server, ItemStack stack, String name){
        NBTTagCompound tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("Enchantments", 9))return 0;
        String wanted = "minecraft:"+normalizeEnchantment(name);
        NBTTagList list = tag.func_150295_c("Enchantments", 10);
        for(int i = 0; i<list.size(); i++){
            NBTTagCompound e = list.func_150305_b(i);
            String id = Forge113Materials.name(e.func_74779_i("id"));
            if(id.equals(wanted))return e.func_74762_e("lvl");
        }
        return 0;
    }
    public ItemStack copyForDrops(MinecraftServer server, ItemStack stack, boolean fortune, boolean silkTouch){
        ItemStack copy = stack.func_77946_l();
        NBTTagCompound tag = copy.func_77978_p();
        if(tag!=null&&tag.func_150297_b("Enchantments", 9)){
            NBTTagList list = tag.func_150295_c("Enchantments", 10);
            NBTTagList filtered = new NBTTagList();
            for(int i = 0; i<list.size(); i++){
                NBTTagCompound e = list.func_150305_b(i);
                String id = Forge113Materials.name(e.func_74779_i("id"));
                if((!fortune && id.equals("minecraft:fortune")) || (!silkTouch && id.equals("minecraft:silk_touch")))continue;
                filtered.add(e.func_74737_b());
            }
            if(filtered.isEmpty())tag.func_82580_o("Enchantments");
            else tag.func_74782_a("Enchantments", filtered);
        }
        return copy;
    }
    public boolean isUnbreakable(MinecraftServer server, ItemStack stack){
        NBTTagCompound tag = stack.func_77978_p();
        return tag!=null && tag.func_74767_n("Unbreakable");
    }
    public String customName(MinecraftServer server, ItemStack stack){
        NBTTagCompound tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("display", 10))return null;
        NBTTagCompound display = tag.func_74775_l("display");
        if(!display.func_150297_b("Name", 8))return null;
        return parseText(display.func_74779_i("Name"));
    }
    public List<String> lore(MinecraftServer server, ItemStack stack){
        NBTTagCompound tag = stack.func_77978_p();
        if(tag==null||!tag.func_150297_b("display", 10))return Collections.emptyList();
        NBTTagCompound display = tag.func_74775_l("display");
        if(!display.func_150297_b("Lore", 9))return Collections.emptyList();
        NBTTagList list = display.func_150295_c("Lore", 8);
        List<String> out = new ArrayList<>();
        for(int i = 0; i<list.size(); i++)out.add(parseText(list.func_150307_f(i)));
        return out;
    }
    private String parseText(String raw){
        try{
            ITextComponent c = ITextComponent.Serializer.func_150699_a(raw);
            return c==null ? raw : c.getString();
        }catch(Exception ex){
            return raw;
        }
    }
    public boolean hiddenFlag(MinecraftServer server, ItemStack stack, int mask){
        NBTTagCompound tag = stack.func_77978_p();
        return tag!=null && (tag.func_74762_e("HideFlags") & mask)!=0;
    }
    public Integer customModelData(MinecraftServer server, ItemStack stack){return null;}
    public ItemStack setCustomModelData(MinecraftServer server, ItemStack stack, Integer value){return stack.func_77946_l();}
    public ItemStack equipTestItem(MinecraftServer server, TestItem fixture, ItemStack base){
        ItemStack stack = base.func_77946_l();
        NBTTagCompound tag = stack.func_196082_o();
        if(fixture.components.hasPath("custom_name")){
            NBTTagCompound display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new NBTTagCompound();
            display.func_74778_a("Name", ITextComponent.Serializer.func_150696_a(new TextComponentString(fixture.components.getString("custom_name"))));
            tag.func_74782_a("display", display);
        }
        if(fixture.components.hasPath("lore")){
            NBTTagCompound display = tag.func_150297_b("display", 10) ? tag.func_74775_l("display") : new NBTTagCompound();
            NBTTagList lore = new NBTTagList();
            for(String line : fixture.components.getStringList("lore"))lore.add(new NBTTagString(line));
            display.func_74782_a("Lore", lore);
            tag.func_74782_a("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.func_74757_a("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.func_196085_b(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            NBTTagList ench = new NBTTagList();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                NBTTagCompound entry = new NBTTagCompound();
                entry.func_74778_a("id", Forge113Materials.name(key));
                entry.func_74777_a("lvl", ((Number)value.unwrapped()).shortValue());
                ench.add(entry);
            });
            tag.func_74782_a("Enchantments", ench);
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
