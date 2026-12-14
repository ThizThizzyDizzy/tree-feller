package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_5;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.FabricMaterialsV1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2.IntermediaryNbtOpsV1_18_2;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2494;
import net.minecraft.class_2499;
import net.minecraft.class_2509;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_6903;
import net.minecraft.server.MinecraftServer;
public class IntermediaryNbtOpsV1_20_5 extends IntermediaryNbtOpsV1_18_2{
    @Override public boolean usesComponents(){return true;}
    @Override public boolean supportsExtendedReach(){return true;}
    @Override public String itemDataKey(){return "components";}
    protected class_2487 getCompound(class_2487 tag, String key){return tag.method_10562(key);}
    protected int getInt(class_2487 tag, String key){return tag.method_10550(key);}
    protected boolean getBoolean(class_2487 tag, String key){return tag.method_10577(key);}
    protected String getString(class_2487 tag, String key){return tag.method_10558(key);}
    protected class_2499 getList(class_2487 tag, String key, int type){return tag.method_10554(key, type);}
    protected String getListString(class_2499 list, int index){return list.method_10608(index);}
    protected float getListFloat(class_2499 list, int index){return list.method_10604(index);}
    protected String elementAsString(class_2520 tag){return tag==null ? null : tag.method_10714();}
    protected void removeKey(class_2487 tag, String key){tag.method_10551(key);}
    protected class_6903<class_2520> ops(MinecraftServer server){
        return class_6903.method_46632(class_2509.field_11560, server.method_30611());
    }
    @Override public byte[] writeItem(MinecraftServer server, class_1799 stack){
        if(stack==null || stack.method_7960())return toBytes(new class_2487());
        class_2520 encoded = class_1799.field_24671.encodeStart(ops(server), stack)
                .getOrThrow(msg -> new IllegalStateException("Cannot encode ItemStack: "+msg));
        return toBytes(encoded instanceof class_2487 ? (class_2487)encoded : new class_2487());
    }
    @Override public class_1799 readItem(MinecraftServer server, byte[] bytes){
        class_2487 tag = fromBytes(bytes);
        if(tag.method_10546()==0)return class_1799.field_8037;
        return class_1799.field_24671.parse(ops(server), tag)
                .getOrThrow(msg -> new IllegalArgumentException("Cannot decode ItemStack: "+msg));
    }
    @Override public class_1799 withDisplay(MinecraftServer server, class_1799 stack, Screen.Entry entry){
        class_2487 root = fromBytes(writeItem(server, stack));
        class_2487 comps = getCompound(root, "components");
        if(IntermediaryVersions.flatItemModifiers)comps.method_10582("minecraft:custom_name", entry.title);
        else comps.method_10582("minecraft:custom_name", jsonText(entry.title));
        if(!entry.lore.isEmpty()){
            class_2499 list = new class_2499();
            for(String line : entry.lore){
                list.add(class_2519.method_23256(IntermediaryVersions.flatItemModifiers ? line : jsonText(line)));
            }
            comps.method_10566("minecraft:lore", list);
        }
        if(entry.glint)comps.method_10556("minecraft:enchantment_glint_override", true);
        root.method_10566("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public byte[] writeBlockEntity(class_3218 world, class_2586 entity){
        if(entity==null)return toBytes(new class_2487());
        return toBytes(entity.method_38242(world.method_30349()));
    }
    @Override public void readBlockEntity(class_3218 world, class_2680 state, class_2586 entity, byte[] bytes){
        if(entity==null)return;
        entity.method_58690(fromBytes(bytes), world.method_30349());
        entity.method_5431();
    }
    @Override public int enchantmentLevel(MinecraftServer server, class_1799 stack, String name){
        String target = normalizeEnchantment(name);
        class_2487 comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        class_2487 ench = getCompound(comps, "minecraft:enchantments");
        class_2487 levels = ench.method_10545("levels") ? getCompound(ench, "levels") : ench;
        for(String key : levels.method_10541()){
            if(key.replace("minecraft:", "").equals(target))return getInt(levels, key);
        }
        return 0;
    }
    @Override public class_1799 copyForDrops(MinecraftServer server, class_1799 stack, boolean fortune, boolean silkTouch){
        class_2487 root = fromBytes(writeItem(server, stack));
        if(root.method_10546()==0)return class_1799.field_8037;
        class_2487 comps = getCompound(root, "components");
        if(!comps.method_10545("minecraft:enchantments"))return stack.method_7972();
        class_2487 ench = getCompound(comps, "minecraft:enchantments");
        class_2487 levels = ench.method_10545("levels") ? getCompound(ench, "levels") : ench;
        if(!fortune){removeKey(levels, "minecraft:fortune");removeKey(levels, "fortune");}
        if(!silkTouch){removeKey(levels, "minecraft:silk_touch");removeKey(levels, "silk_touch");}
        if(ench.method_10545("levels"))ench.method_10566("levels", levels);
        comps.method_10566("minecraft:enchantments", ench);
        root.method_10566("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public boolean isUnbreakable(MinecraftServer server, class_1799 stack){
        return getCompound(fromBytes(writeItem(server, stack)), "components").method_10545("minecraft:unbreakable");
    }
    @Override public String customName(MinecraftServer server, class_1799 stack){
        class_2487 comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.method_10545("minecraft:custom_name"))return null;
        return parseComponentText(comps.method_10580("minecraft:custom_name"));
    }
    @Override public List<String> lore(MinecraftServer server, class_1799 stack){
        List<String> lines = new ArrayList<>();
        class_2487 comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.method_10545("minecraft:lore"))return lines;
        class_2520 raw = comps.method_10580("minecraft:lore");
        if(raw instanceof class_2499){
            class_2499 list = (class_2499)raw;
            for(int i = 0; i<list.size(); i++)lines.add(parseComponentText(list.get(i)));
        }
        return lines;
    }
    private String parseComponentText(class_2520 tag){
        if(tag instanceof class_2519)return parseJsonText(elementAsString(tag));
        if(tag instanceof class_2487){
            class_2487 obj = (class_2487)tag;
            StringBuilder sb = new StringBuilder();
            if(obj.method_10545("text"))sb.append(getString(obj, "text"));
            if(obj.method_10545("extra") && obj.method_10580("extra") instanceof class_2499){
                class_2499 extra = (class_2499)obj.method_10580("extra");
                for(int i = 0; i<extra.size(); i++)sb.append(parseComponentText(extra.get(i)));
            }
            return sb.toString();
        }
        return elementAsString(tag);
    }
    @Override public boolean hiddenFlag(MinecraftServer server, class_1799 stack, int mask){
        class_2487 comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(mask==32){
            if(comps.method_10545("minecraft:hide_additional_tooltip"))return true;
            class_2487 td = getCompound(comps, "minecraft:tooltip_display");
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
        if(comps.method_10545("minecraft:tooltip_display")){
            class_2487 td = getCompound(comps, "minecraft:tooltip_display");
            class_2499 hidden = getList(td, "hidden_components", 8);
            for(int i = 0; i<hidden.size(); i++){
                if(component.equals(getListString(hidden, i)))return true;
            }
        }
        if(comps.method_10545(component)){
            class_2487 comp = getCompound(comps, component);
            if(comp.method_10545("show_in_tooltip"))return !getBoolean(comp, "show_in_tooltip");
        }
        return false;
    }
    @Override public Integer customModelData(MinecraftServer server, class_1799 stack){
        class_2487 comps = getCompound(fromBytes(writeItem(server, stack)), "components");
        if(!comps.method_10545("minecraft:custom_model_data"))return null;
        class_2520 val = comps.method_10580("minecraft:custom_model_data");
        if(val instanceof class_2487){
            class_2499 floats = getList((class_2487)val, "floats", 5);
            return floats.isEmpty() ? null : (int)getListFloat(floats, 0);
        }
        return getInt(comps, "minecraft:custom_model_data");
    }
    @Override public class_1799 setCustomModelData(MinecraftServer server, class_1799 stack, Integer value){
        class_2487 root = fromBytes(writeItem(server, stack));
        class_2487 comps = getCompound(root, "components");
        if(value==null){
            removeKey(comps, "minecraft:custom_model_data");
        }else if(IntermediaryVersions.structuredModelData){
            class_2487 cmd = new class_2487();
            class_2499 floats = new class_2499();
            floats.add(class_2494.method_23244(value.floatValue()));
            cmd.method_10566("floats", floats);
            comps.method_10566("minecraft:custom_model_data", cmd);
        }else{
            comps.method_10569("minecraft:custom_model_data", value);
        }
        root.method_10566("components", comps);
        return readItem(server, toBytes(root));
    }
    @Override public class_1799 equipTestItem(MinecraftServer server, TestItem fixture, class_1799 base){
        class_2487 root = fromBytes(writeItem(server, base));
        class_2487 comps = getCompound(root, "components");
        if(fixture.components.hasPath("attribute_modifiers")){
            class_2499 modifiers = new class_2499();
            for(TestItem.AttributeModifier entry : fixture.attributeModifiers()){
                class_2487 mod = new class_2487();
                mod.method_10582("type", IntermediaryVersions.simpleAttributeIds ? "minecraft:block_interaction_range" : "minecraft:player.block_interaction_range");
                mod.method_10549("amount", entry.amount);
                mod.method_10582("operation", "add_value");
                mod.method_10582("slot", "mainhand");
                if(IntermediaryVersions.identifiedAttributes){
                    mod.method_10582("id", entry.id);
                }else{
                    UUID uuid = UUID.nameUUIDFromBytes(entry.id.getBytes(StandardCharsets.UTF_8));
                    mod.method_10539("uuid", new int[]{(int)(uuid.getMostSignificantBits()>>32), (int)uuid.getMostSignificantBits(), (int)(uuid.getLeastSignificantBits()>>32), (int)uuid.getLeastSignificantBits()});
                    mod.method_10582("name", entry.id);
                }
                modifiers.add(mod);
            }
            if(IntermediaryVersions.flatItemModifiers){
                comps.method_10566("minecraft:attribute_modifiers", modifiers);
            }else{
                class_2487 wrap = new class_2487();
                wrap.method_10566("modifiers", modifiers);
                comps.method_10566("minecraft:attribute_modifiers", wrap);
            }
        }
        if(fixture.components.hasPath("custom_name")){
            String text = fixture.components.getString("custom_name");
            if(IntermediaryVersions.flatItemModifiers)comps.method_10582("minecraft:custom_name", text);
            else comps.method_10582("minecraft:custom_name", jsonText(text));
        }
        if(fixture.components.hasPath("lore")){
            class_2499 list = new class_2499();
            for(String line : fixture.components.getStringList("lore")){
                list.add(class_2519.method_23256(IntermediaryVersions.flatItemModifiers ? line : jsonText(line)));
            }
            comps.method_10566("minecraft:lore", list);
        }
        if(fixture.components.hasPath("unbreakable"))comps.method_10566("minecraft:unbreakable", new class_2487());
        if(fixture.components.hasPath("damage"))comps.method_10569("minecraft:damage", fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            class_2487 levels = new class_2487();
            fixture.components.getConfig("enchantments").root().forEach((key, value) ->
                    levels.method_10569(FabricMaterialsV1_14.name(key), ((Number)value.unwrapped()).intValue()));
            if(IntermediaryVersions.flatItemModifiers){
                comps.method_10566("minecraft:enchantments", levels);
            }else{
                class_2487 ench = new class_2487();
                ench.method_10566("levels", levels);
                comps.method_10566("minecraft:enchantments", ench);
            }
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            if(IntermediaryVersions.flatItemModifiers){
                class_2487 td = getCompound(comps, "minecraft:tooltip_display");
                class_2499 hidden = new class_2499();
                for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                    hidden.add(class_2519.method_23256(comp));
                }
                td.method_10566("hidden_components", hidden);
                comps.method_10566("minecraft:tooltip_display", td);
            }else{
                for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                    class_2487 target = getCompound(comps, comp);
                    target.method_10556("show_in_tooltip", false);
                    comps.method_10566(comp, target);
                }
            }
        }
        root.method_10566("components", comps);
        byte[] bytes = toBytes(root);
        if(fixture.components.hasPath("can_break")){
            bytes = fixture.canBreak(this, bytes, true, IntermediaryVersions.flatItemModifiers);
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(bytes);
            NbtCompound data = NbtCompound.read(parse(fixture.customData));
            NbtCompound wrapped = NbtCompound.read(toBytes(new class_2487())).withChild("minecraft:custom_data", data);
            bytes = serialized.withChild("components", serialized.child("components").merge(wrapped)).bytes();
        }
        return readItem(server, bytes);
    }
}
