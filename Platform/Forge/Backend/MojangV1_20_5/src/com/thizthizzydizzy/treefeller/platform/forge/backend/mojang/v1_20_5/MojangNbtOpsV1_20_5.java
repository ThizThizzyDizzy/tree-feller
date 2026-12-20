package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_20_5;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangNbtOpsV1_20_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangVersions;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class MojangNbtOpsV1_20_5 extends MojangNbtOpsV1_20_2{
    @Override public boolean usesComponents(){return true;}
    @Override public boolean supportsExtendedReach(){return true;}
    @Override public String itemDataKey(){return "components";}
    protected CompoundTag getCompound(CompoundTag tag, String key){return tag.getCompound(key);}
    protected int getInt(CompoundTag tag, String key){return tag.getInt(key);}
    protected boolean getBoolean(CompoundTag tag, String key){return tag.getBoolean(key);}
    protected String getString(CompoundTag tag, String key){return tag.getString(key);}
    protected ListTag getList(CompoundTag tag, String key, int type){return tag.getList(key, type);}
    protected String getListString(ListTag list, int index){return list.getString(index);}
    protected float getListFloat(ListTag list, int index){return list.getFloat(index);}
    protected String elementAsString(Tag tag){return tag==null ? null : tag.getAsString();}
    protected Set<String> keys(CompoundTag tag){return tag.getAllKeys();}
    protected void removeKey(CompoundTag tag, String key){tag.remove(key);}
    protected RegistryOps<Tag> ops(MinecraftServer server){
        return RegistryOps.create(NbtOps.INSTANCE, server.registryAccess());
    }
    protected static String jsonText(String text){
        StringBuilder sb = new StringBuilder("{\"text\":\"");
        for(int i = 0; i<text.length(); i++){
            char c = text.charAt(i);
            if(c=='\\' || c=='"')sb.append('\\');
            sb.append(c);
        }
        return sb.append("\"}").toString();
    }
    @Override public byte[] writeItem(MinecraftServer server, ItemStack stack){
        if(stack==null || stack.isEmpty())return toBytes(new CompoundTag());
        Tag encoded = ItemStack.CODEC.encodeStart(ops(server), stack)
                .getOrThrow(msg -> new IllegalStateException("Cannot encode ItemStack: "+msg));
        return toBytes(encoded instanceof CompoundTag ? (CompoundTag)encoded : new CompoundTag());
    }
    @Override public ItemStack readItem(MinecraftServer server, byte[] bytes){
        CompoundTag tag = fromBytes(bytes);
        if(tag.isEmpty())return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(ops(server), tag)
                .getOrThrow(msg -> new IllegalArgumentException("Cannot decode ItemStack: "+msg));
    }
    @Override public ItemStack withDisplay(MinecraftServer server, ItemStack stack, Screen.Entry entry){
        CompoundTag root = fromBytes(writeItem(server, stack));
        CompoundTag comps = getCompound(root, "components");
        if(MojangVersions.flatItemModifiers)comps.putString("minecraft:custom_name", entry.title);
        else comps.putString("minecraft:custom_name", jsonText(entry.title));
        if(!entry.lore.isEmpty()){
            ListTag list = new ListTag();
            for(String line : entry.lore){
                list.add(StringTag.valueOf(MojangVersions.flatItemModifiers ? line : jsonText(line)));
            }
            comps.put("minecraft:lore", list);
        }
        if(entry.glint)comps.putBoolean("minecraft:enchantment_glint_override", true);
        root.put("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public byte[] writeBlockEntity(ServerLevel level, BlockEntity entity){
        if(entity==null)return toBytes(new CompoundTag());
        return toBytes(entity.saveWithFullMetadata(level.registryAccess()));
    }
    @Override public void readBlockEntity(ServerLevel level, BlockState state, BlockEntity entity, byte[] bytes){
        if(entity==null)return;
        entity.loadWithComponents(fromBytes(bytes), level.registryAccess());
        entity.setChanged();
    }
    @Override public int enchantmentLevel(MinecraftServer server, ItemStack stack, String name){
        String target = normalizeEnchantment(name);
        CompoundTag comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        CompoundTag ench = getCompound(comps, "minecraft:enchantments");
        CompoundTag levels = ench.contains("levels") ? getCompound(ench, "levels") : ench;
        for(String key : keys(levels)){
            if(key.replace("minecraft:", "").equals(target))return getInt(levels, key);
        }
        return 0;
    }
    @Override public ItemStack copyForDrops(MinecraftServer server, ItemStack stack, boolean fortune, boolean silkTouch){
        CompoundTag root = fromBytes(writeItem(server, stack));
        if(root.isEmpty())return ItemStack.EMPTY;
        CompoundTag comps = getCompound(root, "components");
        if(!comps.contains("minecraft:enchantments"))return stack.copy();
        CompoundTag ench = getCompound(comps, "minecraft:enchantments");
        CompoundTag levels = ench.contains("levels") ? getCompound(ench, "levels") : ench;
        if(!fortune){removeKey(levels, "minecraft:fortune");removeKey(levels, "fortune");}
        if(!silkTouch){removeKey(levels, "minecraft:silk_touch");removeKey(levels, "silk_touch");}
        if(ench.contains("levels"))ench.put("levels", levels);
        comps.put("minecraft:enchantments", ench);
        root.put("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public boolean isUnbreakable(MinecraftServer server, ItemStack stack){
        return getCompound(fromBytes(writeItem(server, stack)), "components").contains("minecraft:unbreakable");
    }
    @Override public String customName(MinecraftServer server, ItemStack stack){
        CompoundTag comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.contains("minecraft:custom_name"))return null;
        return parseComponentText(comps.get("minecraft:custom_name"));
    }
    @Override public List<String> lore(MinecraftServer server, ItemStack stack){
        List<String> lines = new ArrayList<>();
        CompoundTag comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.contains("minecraft:lore"))return lines;
        Tag raw = comps.get("minecraft:lore");
        if(raw instanceof ListTag){
            ListTag list = (ListTag)raw;
            for(int i = 0; i<list.size(); i++)lines.add(parseComponentText(list.get(i)));
        }
        return lines;
    }
    private String parseComponentText(Tag tag){
        if(tag instanceof StringTag){
            String s = elementAsString(tag);
            if(s==null)return null;
            if(s.startsWith("{"))return parseJsonText(s);
            if(s.length()>=2 && s.startsWith("\"") && s.endsWith("\""))return unescapeJson(s.substring(1, s.length()-1));
            return s;
        }
        if(tag instanceof CompoundTag){
            CompoundTag obj = (CompoundTag)tag;
            StringBuilder sb = new StringBuilder();
            if(obj.contains("text"))sb.append(getString(obj, "text"));
            if(obj.contains("extra") && obj.get("extra") instanceof ListTag){
                ListTag extra = (ListTag)obj.get("extra");
                for(int i = 0; i<extra.size(); i++)sb.append(parseComponentText(extra.get(i)));
            }
            return sb.toString();
        }
        return elementAsString(tag);
    }
    private static String unescapeJson(String raw){
        StringBuilder sb = new StringBuilder(raw.length());
        for(int i = 0; i<raw.length(); i++){
            char c = raw.charAt(i);
            if(c=='\\' && i+1<raw.length())sb.append(raw.charAt(++i));
            else sb.append(c);
        }
        return sb.toString();
    }
    private static String parseJsonText(String raw){
        int idx = raw.indexOf("\"text\":\"");
        if(idx<0)return raw;
        StringBuilder sb = new StringBuilder();
        for(int i = idx+8; i<raw.length(); i++){
            char c = raw.charAt(i);
            if(c=='\\' && i+1<raw.length()){sb.append(raw.charAt(++i));}
            else if(c=='"')break;
            else sb.append(c);
        }
        return sb.toString();
    }
    @Override public boolean hiddenFlag(MinecraftServer server, ItemStack stack, int mask){
        CompoundTag comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(mask==32){
            if(comps.contains("minecraft:hide_additional_tooltip"))return true;
            CompoundTag td = getCompound(comps, "minecraft:tooltip_display");
            return getBoolean(td, "hide_tooltip");
        }
        String component;
        switch(mask){
            case 1:component = "minecraft:enchantments";break;
            case 2:component = "minecraft:attribute_modifiers";break;
            case 4:component = "minecraft:unbreakable";break;
            case 8:component = "minecraft:can_break";break;
            case 16:component = "minecraft:can_place_on";break;
            case 64:component = "minecraft:dyed_color";break;
            default:throw new IllegalArgumentException("Unknown hide flag: "+mask);
        }
        if(comps.contains("minecraft:tooltip_display")){
            CompoundTag td = getCompound(comps, "minecraft:tooltip_display");
            ListTag hidden = getList(td, "hidden_components", 8);
            for(int i = 0; i<hidden.size(); i++){
                if(component.equals(getListString(hidden, i)))return true;
            }
        }
        if(comps.contains(component)){
            CompoundTag comp = getCompound(comps, component);
            if(comp.contains("show_in_tooltip"))return !getBoolean(comp, "show_in_tooltip");
        }
        return false;
    }
    @Override public Integer customModelData(MinecraftServer server, ItemStack stack){
        CompoundTag comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.contains("minecraft:custom_model_data"))return null;
        Tag val = comps.get("minecraft:custom_model_data");
        if(val instanceof CompoundTag){
            ListTag floats = getList((CompoundTag)val, "floats", 5);
            return floats.isEmpty() ? null : (int)getListFloat(floats, 0);
        }
        return getInt(comps, "minecraft:custom_model_data");
    }
    @Override public ItemStack setCustomModelData(MinecraftServer server, ItemStack stack, Integer value){
        CompoundTag root = fromBytes(writeItem(server, stack));
        CompoundTag comps = getCompound(root, "components");
        if(value==null){
            removeKey(comps, "minecraft:custom_model_data");
        }else if(MojangVersions.structuredModelData){
            CompoundTag cmd = new CompoundTag();
            ListTag floats = new ListTag();
            floats.add(FloatTag.valueOf(value.floatValue()));
            cmd.put("floats", floats);
            comps.put("minecraft:custom_model_data", cmd);
        }else{
            comps.putInt("minecraft:custom_model_data", value);
        }
        root.put("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public ItemStack equipTestItem(MinecraftServer server, TestItem fixture, ItemStack base){
        CompoundTag root = fromBytes(writeItem(server, base));
        CompoundTag comps = getCompound(root, "components");
        if(fixture.components.hasPath("attribute_modifiers")){
            ListTag modifiers = new ListTag();
            for(TestItem.AttributeModifier entry : fixture.attributeModifiers()){
                CompoundTag mod = new CompoundTag();
                mod.putString("type", MojangVersions.simpleAttributeIds ? "minecraft:block_interaction_range" : "minecraft:player.block_interaction_range");
                mod.putDouble("amount", entry.amount);
                mod.putString("operation", "add_value");
                mod.putString("slot", "mainhand");
                if(MojangVersions.identifiedAttributes){
                    mod.putString("id", entry.id);
                }else{
                    UUID uuid = UUID.nameUUIDFromBytes(entry.id.getBytes(StandardCharsets.UTF_8));
                    mod.putIntArray("uuid", new int[]{(int)(uuid.getMostSignificantBits()>>32), (int)uuid.getMostSignificantBits(), (int)(uuid.getLeastSignificantBits()>>32), (int)uuid.getLeastSignificantBits()});
                    mod.putString("name", entry.id);
                }
                modifiers.add(mod);
            }
            if(MojangVersions.flatItemModifiers){
                comps.put("minecraft:attribute_modifiers", modifiers);
            }else{
                CompoundTag wrap = new CompoundTag();
                wrap.put("modifiers", modifiers);
                comps.put("minecraft:attribute_modifiers", wrap);
            }
        }
        if(fixture.components.hasPath("custom_name")){
            String text = fixture.components.getString("custom_name");
            if(MojangVersions.flatItemModifiers)comps.putString("minecraft:custom_name", text);
            else comps.putString("minecraft:custom_name", jsonText(text));
        }
        if(fixture.components.hasPath("lore")){
            ListTag list = new ListTag();
            for(String line : fixture.components.getStringList("lore")){
                list.add(StringTag.valueOf(MojangVersions.flatItemModifiers ? line : jsonText(line)));
            }
            comps.put("minecraft:lore", list);
        }
        if(fixture.components.hasPath("unbreakable"))comps.put("minecraft:unbreakable", new CompoundTag());
        if(fixture.components.hasPath("damage"))comps.putInt("minecraft:damage", fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            CompoundTag levels = new CompoundTag();
            fixture.components.getConfig("enchantments").root().forEach((key, value) ->
                    levels.putInt(MojangMaterials.name(key), ((Number)value.unwrapped()).intValue()));
            if(MojangVersions.flatItemModifiers){
                comps.put("minecraft:enchantments", levels);
            }else{
                CompoundTag ench = new CompoundTag();
                ench.put("levels", levels);
                comps.put("minecraft:enchantments", ench);
            }
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            if(MojangVersions.flatItemModifiers){
                CompoundTag td = getCompound(comps, "minecraft:tooltip_display");
                ListTag hidden = new ListTag();
                for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                    hidden.add(StringTag.valueOf(comp));
                }
                td.put("hidden_components", hidden);
                comps.put("minecraft:tooltip_display", td);
            }else{
                for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                    CompoundTag target = getCompound(comps, comp);
                    target.putBoolean("show_in_tooltip", false);
                    comps.put(comp, target);
                }
            }
        }
        root.put("components", comps);
        byte[] bytes = toBytes(root);
        if(fixture.components.hasPath("can_break")){
            bytes = fixture.canBreak(this, bytes, true, MojangVersions.flatItemModifiers);
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(bytes);
            NbtCompound data = NbtCompound.read(parse(fixture.customData));
            NbtCompound wrapped = NbtCompound.read(toBytes(new CompoundTag())).withChild("minecraft:custom_data", data);
            bytes = serialized.withChild("components", serialized.child("components").merge(wrapped)).bytes();
        }
        return readItem(server, bytes);
    }
}
