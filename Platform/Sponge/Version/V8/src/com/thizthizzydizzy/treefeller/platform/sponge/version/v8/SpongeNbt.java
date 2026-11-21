package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import net.minecraft.world.level.Level;
import org.spongepowered.api.world.BlockChangeFlags;
import org.spongepowered.api.block.entity.BlockEntity;
import org.spongepowered.api.block.BlockSnapshot;
import java.util.Optional;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.data.persistence.DataFormat;
import org.spongepowered.api.data.persistence.StringDataFormat;
import org.spongepowered.api.world.server.ServerLocation;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.nbt.NbtAccess;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.spongepowered.api.block.entity.BlockEntityArchetype;
import org.spongepowered.api.data.persistence.DataContainer;
import org.spongepowered.api.data.persistence.DataFormats;
import org.spongepowered.api.data.persistence.DataQuery;
import org.spongepowered.api.data.persistence.DataView;
import org.spongepowered.api.item.inventory.ItemStack;
/** Native serialization through Sponge's versioned data format and archetype APIs. */
final class SpongeNbt implements NbtAccess{
    static final SpongeNbt INSTANCE=new SpongeNbt();
    private static DataQuery key(String value){return DataQuery.of(value);}
    @Override public byte[] parse(String snbt){try{DataFormat format=DataFormats.registry().findValue(ResourceKey.sponge("snbt")).orElse(null);return format instanceof StringDataFormat?bytes(((StringDataFormat)format).read(snbt)):SpongeNativeSnbt.parse(snbt);}catch(IOException ex){throw new IllegalArgumentException("Invalid SNBT",ex);}}
    static byte[] bytes(DataView value){try{ByteArrayOutputStream output=new ByteArrayOutputStream();DataFormats.NBT.get().writeTo(output,value);return output.toByteArray();}catch(IOException ex){throw new IllegalStateException("Cannot serialize Sponge NBT",ex);}}
    static DataContainer data(byte[] value){try{return DataFormats.NBT.get().readFrom(new ByteArrayInputStream(value));}catch(IOException ex){throw new IllegalArgumentException("Invalid binary NBT",ex);}}
    static String itemDataKey(){return SpongeVersions.components?"components":"tag";}
    static ItemStack withMaterial(ItemStack original,ItemStack target){
        DataContainer data=data(item(original));
        data.set(key("id"),SpongeMaterials.name(target.type()));
        return item(original,bytes(data));
    }
    static byte[] item(ItemStack item){
        DataContainer serialized=item.toContainer();
        int version=item.contentVersion();
        if(version>=4)return bytes(serialized.getView(key("Data")).get());
        if(version==3)return bytes(serialized);
        DataContainer nativeData=DataContainer.createNew().set(key("id"),SpongeMaterials.name(item.type())).set(key("Count"),(byte)item.quantity());
        serialized.getView(key("UnsafeData")).ifPresent(tag -> nativeData.set(key("tag"),tag));
        return bytes(nativeData);
    }
    static ItemStack item(ItemStack template,byte[] bytes){
        DataContainer nativeData=data(bytes),serialized=template.toContainer();
        int version=template.contentVersion();
        if(version>=4)serialized.set(key("Data"),nativeData);
        else if(version==3){serialized=nativeData;serialized.set(key("ContentVersion"),version);}
        else{
            serialized.set(key("UnsafeData"),nativeData.getView(key("tag")).orElse(DataContainer.createNew()));
            serialized.set(key("Count"),((Number)nativeData.get(key("Count")).orElse(template.quantity())).intValue());
            serialized.set(key("ItemType"),nativeData.getString(key("id")).get());
        }
        return ItemStack.builder().fromContainer(serialized).build();
    }
    static boolean hiddenFlag(ItemStack item,int mask){
        DataView tags=data(item(item)).getView(key(itemDataKey())).orElse(DataContainer.createNew());
        if(!SpongeVersions.components)return (tags.getInt(key("HideFlags")).orElse(0)&mask)!=0;
        // Before tooltip_display, Sponge exposes the visibility value for this key.
        if(mask==32)return item.get(Keys.HIDE_MISCELLANEOUS).map(value -> SpongeVersions.flatItemModifiers?value:!value).orElse(false);
        String component;
        switch(mask){
            case 1:component="minecraft:enchantments";break;
            case 2:component="minecraft:attribute_modifiers";break;
            case 4:component="minecraft:unbreakable";break;
            case 8:component="minecraft:can_break";break;
            case 16:component="minecraft:can_place_on";break;
            case 64:component="minecraft:dyed_color";break;
            default:throw new IllegalArgumentException("Unknown hide flag: "+mask);
        }
        if(tags.getView(key("minecraft:tooltip_display")).flatMap(v -> v.getStringList(key("hidden_components"))).orElse(Collections.emptyList()).contains(component))return true;
        return tags.getView(key(component)).flatMap(v -> v.getBoolean(key("show_in_tooltip"))).map(value -> !value).orElse(false);
    }
    static ItemStack reachItem(ItemStack item,TestItem fixture){
        DataContainer serialized=data(item(item));
        DataView components=serialized.getView(key("components")).orElse(DataContainer.createNew());
        List<DataContainer> modifiers=new ArrayList<>();
        for(TestItem.AttributeModifier entry:fixture.attributeModifiers()){
            DataContainer modifier=DataContainer.createNew().set(key("type"),SpongeVersions.simpleAttributeIds?"minecraft:block_interaction_range":"minecraft:player.block_interaction_range")
                    .set(key("amount"),entry.amount).set(key("operation"),"add_value").set(key("slot"),"mainhand");
            if(SpongeVersions.identifiedAttributes)modifier.set(key("id"),entry.id);
            else{
                UUID uuid=UUID.nameUUIDFromBytes(entry.id.getBytes(StandardCharsets.UTF_8));
                modifier.set(key("uuid"),new int[]{(int)(uuid.getMostSignificantBits()>>32),(int)uuid.getMostSignificantBits(),(int)(uuid.getLeastSignificantBits()>>32),(int)uuid.getLeastSignificantBits()}).set(key("name"),entry.id);
            }
            modifiers.add(modifier);
        }
        components.set(key("minecraft:attribute_modifiers"),SpongeVersions.flatItemModifiers?modifiers:DataContainer.createNew().set(key("modifiers"),modifiers));
        serialized.set(key("components"),components);
        return item(item,bytes(serialized));
    }
    static Integer customModelData(ItemStack item){
        DataView tags=data(item(item)).getView(key(itemDataKey())).orElse(DataContainer.createNew());
        if(!SpongeVersions.components)return tags.getInt(key("CustomModelData")).orElse(null);
        Object value=tags.get(key("minecraft:custom_model_data")).orElse(null);
        if(value instanceof Number)return ((Number)value).intValue();
        return tags.getView(key("minecraft:custom_model_data")).flatMap(v -> v.getFloatList(key("floats"))).filter(values -> !values.isEmpty()).map(values -> values.get(0).intValue()).orElse(null);
    }
    static ItemStack customModelData(ItemStack item,Integer value){
        DataContainer serialized=data(item(item));
        DataView tags=serialized.getView(key(itemDataKey())).orElse(DataContainer.createNew());
        String name=SpongeVersions.components?"minecraft:custom_model_data":"CustomModelData";
        if(value==null)tags.remove(key(name));
        else if(SpongeVersions.structuredModelData)tags.set(key(name),DataContainer.createNew().set(key("floats"),Collections.singletonList(value.floatValue())));
        else tags.set(key(name),value);
        serialized.set(key(itemDataKey()),tags);
        return item(item,bytes(serialized));
    }
    static void restore(ServerLocation location,BlockSnapshot snapshot){
        if(snapshot.toContainer().contains(key("UnsafeData")))snapshot.restore(true,BlockChangeFlags.NONE.withNotifyClients(true));
        else location.setBlock(snapshot.state(),BlockChangeFlags.NONE.withNotifyClients(true));
    }
    private static Optional<BlockEntity> blockEntity(SpongeWorldConnector world,long pos){
        net.minecraft.core.BlockPos point=new net.minecraft.core.BlockPos(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));
        // Sponge hides the broken entity in its transaction view while Core reads the restored block.
        return Optional.ofNullable((BlockEntity)((Level)world.world).getChunkAt(point).getBlockEntities().get(point));
    }
    static byte[] block(SpongeWorldConnector world,long pos){
        return bytes(blockEntity(world,pos).map(entity -> entity.createArchetype().blockEntityData()).orElse(DataContainer.createNew()));
    }
    static void block(SpongeWorldConnector world,long pos,byte[] data){
        if(!blockEntity(world,pos).isPresent())return;
        ServerLocation location=world.world.location(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));
        BlockEntityArchetype.builder().from(location).blockEntityData(data(data)).build().apply(location);
    }
}
