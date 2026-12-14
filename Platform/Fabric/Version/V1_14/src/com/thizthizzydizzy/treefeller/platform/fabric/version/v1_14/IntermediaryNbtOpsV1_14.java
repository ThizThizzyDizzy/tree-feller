package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2507;
import net.minecraft.class_2519;
import net.minecraft.class_2522;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.server.MinecraftServer;
public class IntermediaryNbtOpsV1_14 implements IntermediaryNbtOps{
    @Override public boolean usesComponents(){return false;}
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public String itemDataKey(){return "tag";}
    @Override public byte[] parse(String snbt){return toBytes(parseSnbt(snbt));}
    @Override public class_2487 parseSnbt(String snbt){
        try{
            return class_2522.method_10718(snbt);
        }catch(CommandSyntaxException ex){
            throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);
        }
    }
    public static byte[] toBytes(class_2487 tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            class_2507.method_10628(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){
            throw new IllegalStateException("Cannot serialize NBT", ex);
        }
    }
    @Override public class_2487 fromBytes(byte[] bytes){
        try{
            return class_2507.method_10627(new DataInputStream(new ByteArrayInputStream(bytes)));
        }catch(IOException ex){
            throw new IllegalArgumentException("Invalid binary NBT", ex);
        }
    }
    @Override public byte[] writeItem(MinecraftServer server, class_1799 stack){
        if(stack==null || stack.method_7960())return toBytes(new class_2487());
        return toBytes(stack.method_7953(new class_2487()));
    }
    @Override public class_1799 readItem(MinecraftServer server, byte[] bytes){
        class_2487 tag = fromBytes(bytes);
        if(tag.method_10546()==0)return class_1799.field_8037;
        return class_1799.method_7915(tag);
    }
    protected class_2519 stringTag(String value){return new class_2519(value);}
    @Override public class_1799 withDisplay(MinecraftServer server, class_1799 stack, Screen.Entry entry){
        class_2487 root = fromBytes(writeItem(server, stack));
        class_2487 tag = root.method_10545("tag") ? root.method_10562("tag") : new class_2487();
        class_2487 display = tag.method_10545("display") ? tag.method_10562("display") : new class_2487();
        display.method_10582("Name", jsonText(entry.title));
        if(!entry.lore.isEmpty()){
            class_2499 lore = new class_2499();
            for(String line : entry.lore)lore.add(stringTag(jsonText(line)));
            display.method_10566("Lore", lore);
        }
        tag.method_10566("display", display);
        if(entry.glint){
            class_2487 enchantment = new class_2487();
            enchantment.method_10582("id", "minecraft:unbreaking");
            enchantment.method_10575("lvl", (short)1);
            class_2499 enchantments = new class_2499();
            enchantments.add(enchantment);
            tag.method_10566("Enchantments", enchantments);
            tag.method_10569("HideFlags", 1);
        }
        root.method_10566("tag", tag);
        return readItem(server, toBytes(root));
    }
    @Override public byte[] writeBlockEntity(class_3218 world, class_2586 entity){
        if(entity==null)return toBytes(new class_2487());
        return toBytes(entity.method_11007(new class_2487()));
    }
    @Override public void readBlockEntity(class_3218 world, class_2680 state, class_2586 entity, byte[] bytes){
        if(entity==null)return;
        entity.method_11014(fromBytes(bytes));
        entity.method_5431();
    }
    @Override public int enchantmentLevel(MinecraftServer server, class_1799 stack, String name){
        String target = normalizeEnchantment(name);
        class_2487 root = fromBytes(writeItem(server, stack));
        class_2487 tag = root.method_10562("tag");
        class_2499 list = tag.method_10554("Enchantments", 10);
        for(int i = 0; i<list.size(); i++){
            class_2487 entry = list.method_10602(i);
            String id = entry.method_10558("id").toLowerCase(Locale.ROOT).replace("minecraft:", "");
            if(id.equals(target))return entry.method_10568("lvl");
        }
        return 0;
    }
    @Override public class_1799 copyForDrops(MinecraftServer server, class_1799 stack, boolean fortune, boolean silkTouch){
        class_2487 root = fromBytes(writeItem(server, stack));
        if(root.method_10546()==0)return class_1799.field_8037;
        class_2487 tag = root.method_10562("tag");
        if(tag.method_10546()==0)return stack.method_7972();
        class_2499 list = tag.method_10554("Enchantments", 10);
        class_2499 filtered = new class_2499();
        for(int i = 0; i<list.size(); i++){
            class_2487 entry = list.method_10602(i);
            String id = entry.method_10558("id").toLowerCase(Locale.ROOT).replace("minecraft:", "");
            if((!fortune && id.equals("fortune")) || (!silkTouch && id.equals("silk_touch")))continue;
            filtered.add(entry);
        }
        tag.method_10566("Enchantments", filtered);
        root.method_10566("tag", tag);
        return readItem(server, toBytes(root));
    }
    @Override public boolean isUnbreakable(MinecraftServer server, class_1799 stack){
        class_2487 root = fromBytes(writeItem(server, stack));
        return root.method_10562("tag").method_10577("Unbreakable");
    }
    @Override public String customName(MinecraftServer server, class_1799 stack){
        class_2487 display = fromBytes(writeItem(server, stack)).method_10562("tag").method_10562("display");
        if(!display.method_10545("Name"))return null;
        return parseJsonText(display.method_10558("Name"));
    }
    @Override public List<String> lore(MinecraftServer server, class_1799 stack){
        List<String> lines = new ArrayList<>();
        class_2487 display = fromBytes(writeItem(server, stack)).method_10562("tag").method_10562("display");
        class_2499 list = display.method_10554("Lore", 8);
        for(int i = 0; i<list.size(); i++){
            lines.add(parseJsonText(list.method_10608(i)));
        }
        return lines;
    }
    @Override public boolean hiddenFlag(MinecraftServer server, class_1799 stack, int mask){
        int flags = fromBytes(writeItem(server, stack)).method_10562("tag").method_10550("HideFlags");
        return (flags & mask)!=0;
    }
    @Override public Integer customModelData(MinecraftServer server, class_1799 stack){
        class_2487 tag = fromBytes(writeItem(server, stack)).method_10562("tag");
        return tag.method_10545("CustomModelData") ? tag.method_10550("CustomModelData") : null;
    }
    @Override public class_1799 setCustomModelData(MinecraftServer server, class_1799 stack, Integer value){
        class_2487 root = fromBytes(writeItem(server, stack));
        class_2487 tag = root.method_10562("tag");
        if(value==null)tag.method_10551("CustomModelData");
        else tag.method_10569("CustomModelData", value);
        root.method_10566("tag", tag);
        return readItem(server, toBytes(root));
    }
    @Override public class_1799 equipTestItem(MinecraftServer server, TestItem fixture, class_1799 base){
        class_2487 root = fromBytes(writeItem(server, base));
        class_2487 tag = root.method_10562("tag");
        if(fixture.components.hasPath("custom_name")){
            class_2487 display = tag.method_10562("display");
            display.method_10582("Name", jsonText(fixture.components.getString("custom_name")));
            tag.method_10566("display", display);
        }
        if(fixture.components.hasPath("lore")){
            class_2487 display = tag.method_10562("display");
            class_2499 loreList = new class_2499();
            for(String line : fixture.components.getStringList("lore")){
                loreList.add(stringTag(jsonText(line)));
            }
            display.method_10566("Lore", loreList);
            tag.method_10566("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.method_10556("Unbreakable", true);
        if(fixture.components.hasPath("damage"))tag.method_10569("Damage", fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            class_2499 list = new class_2499();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                class_2487 entry = new class_2487();
                entry.method_10582("id", FabricMaterialsV1_14.name(key));
                entry.method_10575("lvl", ((Number)value.unwrapped()).shortValue());
                list.add(entry);
            });
            tag.method_10566("Enchantments", list);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.method_10550("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
                else throw new IllegalArgumentException("Unknown fixture tooltip component: "+comp);
            }
            tag.method_10569("HideFlags", flags);
        }
        root.method_10566("tag", tag);
        byte[] bytes = toBytes(root);
        if(fixture.components.hasPath("can_break")){
            bytes = fixture.canBreak(this, bytes, false, false);
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(bytes);
            NbtCompound data = NbtCompound.read(parse(fixture.customData));
            bytes = serialized.withChild("tag", serialized.child("tag").merge(data)).bytes();
        }
        return readItem(server, bytes);
    }
    protected static String normalizeEnchantment(String name){
        String id = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(id.equals("durability"))return "unbreaking";
        if(id.equals("loot_bonus_blocks"))return "fortune";
        return id;
    }
    protected static String jsonText(String plain){
        JsonObject obj = new JsonObject();
        obj.addProperty("text", plain);
        return obj.toString();
    }
    protected static String parseJsonText(String raw){
        if(raw==null)return null;
        try{
            JsonElement element = new JsonParser().parse(raw);
            return extractJsonText(element);
        }catch(Exception ex){
            return raw;
        }
    }
    private static String extractJsonText(JsonElement el){
        if(el==null || el.isJsonNull())return "";
        if(el.isJsonPrimitive())return el.getAsString();
        if(el.isJsonArray()){
            StringBuilder sb = new StringBuilder();
            for(JsonElement child : el.getAsJsonArray())sb.append(extractJsonText(child));
            return sb.toString();
        }
        JsonObject obj = el.getAsJsonObject();
        StringBuilder sb = new StringBuilder();
        if(obj.has("text"))sb.append(obj.get("text").getAsString());
        if(obj.has("extra") && obj.get("extra").isJsonArray()){
            for(JsonElement child : obj.getAsJsonArray("extra"))sb.append(extractJsonText(child));
        }
        return sb.toString();
    }
}
