package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
final class FabricNbtV26 implements NbtAccess{
    static final FabricNbtV26 INSTANCE = new FabricNbtV26();
    private FabricNbtV26(){}
    private static HolderLookup.Provider registries(){
        MinecraftServer server = FabricBackendV26.instance.server;
        if(server==null)throw new IllegalStateException("Server not started");
        return server.registryAccess();
    }
    private static RegistryOps<Tag> ops(){
        return RegistryOps.create(NbtOps.INSTANCE, registries());
    }
    @Override public byte[] parse(String snbt){
        try{
            return toBytes(TagParser.parseCompoundFully(snbt));
        }catch(CommandSyntaxException ex){
            throw new IllegalArgumentException("Invalid SNBT: "+snbt, ex);
        }
    }
    static byte[] toBytes(CompoundTag tag){
        try{
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            NbtIo.write(tag, new DataOutputStream(out));
            return out.toByteArray();
        }catch(IOException ex){
            throw new IllegalStateException("Cannot serialize NBT", ex);
        }
    }
    static CompoundTag fromBytes(byte[] bytes){
        try{
            return NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes)), NbtAccounter.unlimitedHeap());
        }catch(IOException ex){
            throw new IllegalArgumentException("Invalid binary NBT", ex);
        }
    }
    static byte[] item(ItemStack stack){
        if(stack==null||stack.isEmpty())return toBytes(new CompoundTag());
        Tag encoded = ItemStack.CODEC.encodeStart(ops(), stack)
                .getOrThrow(msg -> new IllegalStateException("Cannot encode ItemStack: "+msg));
        return toBytes(encoded instanceof CompoundTag ? (CompoundTag)encoded : new CompoundTag());
    }
    static ItemStack item(ItemStack template, byte[] bytes){
        CompoundTag tag = fromBytes(bytes);
        if(tag.isEmpty())return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(ops(), tag)
                .getOrThrow(msg -> new IllegalArgumentException("Cannot decode ItemStack: "+msg));
    }
    static ItemStack withMaterial(ItemStack original, ItemStack target){
        CompoundTag tag = fromBytes(item(original));
        tag.putString("id", FabricMaterialsV26.name(target.getItem()));
        return item(original, toBytes(tag));
    }
    static boolean hiddenFlag(ItemStack stack, int mask){
        CompoundTag root = fromBytes(item(stack));
        CompoundTag components = root.getCompound("components").orElse(new CompoundTag());
        CompoundTag tooltipDisplay = components.getCompound("minecraft:tooltip_display").orElse(null);
        if(mask==32){
            if(tooltipDisplay!=null&&tooltipDisplay.getBooleanOr("hide_tooltip", false))return true;
            return components.contains("minecraft:hide_additional_tooltip");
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
        if(tooltipDisplay!=null){
            ListTag hidden = tooltipDisplay.getListOrEmpty("hidden_components");
            for(int i = 0; i<hidden.size(); i++){
                if(component.equals(hidden.getStringOr(i, "")))return true;
            }
        }
        CompoundTag compTag = components.getCompound(component).orElse(null);
        if(compTag!=null&&compTag.contains("show_in_tooltip")){
            return !compTag.getBooleanOr("show_in_tooltip", true);
        }
        return false;
    }
    static Integer customModelData(ItemStack stack){
        CompoundTag root = fromBytes(item(stack));
        CompoundTag components = root.getCompound("components").orElse(new CompoundTag());
        CompoundTag cmd = components.getCompound("minecraft:custom_model_data").orElse(null);
        if(cmd!=null){
            ListTag floats = cmd.getListOrEmpty("floats");
            if(!floats.isEmpty())return (int)floats.getFloatOr(0, 0f);
        }
        return null;
    }
    static ItemStack customModelData(ItemStack stack, Integer value){
        CompoundTag root = fromBytes(item(stack));
        CompoundTag components = root.getCompound("components").orElse(new CompoundTag());
        if(value==null){
            components.remove("minecraft:custom_model_data");
        }else{
            CompoundTag cmd = new CompoundTag();
            ListTag floats = new ListTag();
            floats.add(FloatTag.valueOf(value.floatValue()));
            cmd.put("floats", floats);
            components.put("minecraft:custom_model_data", cmd);
        }
        root.put("components", components);
        return item(stack, toBytes(root));
    }
    static ItemStack reachItem(ItemStack stack, TestItem fixture){
        CompoundTag root = fromBytes(item(stack));
        CompoundTag components = root.getCompound("components").orElse(new CompoundTag());
        ListTag modifiers = new ListTag();
        for(TestItem.AttributeModifier entry : fixture.attributeModifiers()){
            CompoundTag mod = new CompoundTag();
            mod.putString("type", "minecraft:block_interaction_range");
            mod.putString("id", entry.id);
            mod.putDouble("amount", entry.amount);
            mod.putString("operation", "add_value");
            mod.putString("slot", "mainhand");
            modifiers.add(mod);
        }
        components.put("minecraft:attribute_modifiers", modifiers);
        root.put("components", components);
        return item(stack, toBytes(root));
    }
    static byte[] block(ServerLevel level, long pos){
        net.minecraft.core.BlockPos point = new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        BlockEntity entity = level.getBlockEntity(point);
        if(entity==null)return toBytes(new CompoundTag());
        return toBytes(entity.saveWithFullMetadata(level.registryAccess()));
    }
    static void block(ServerLevel level, long pos, byte[] bytes){
        net.minecraft.core.BlockPos point = new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        BlockEntity entity = level.getBlockEntity(point);
        if(entity==null)return;
        CompoundTag tag = fromBytes(bytes);
        entity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        entity.setChanged();
    }
    static NbtCompound empty(){
        return NbtCompound.read(toBytes(new CompoundTag()));
    }
}
