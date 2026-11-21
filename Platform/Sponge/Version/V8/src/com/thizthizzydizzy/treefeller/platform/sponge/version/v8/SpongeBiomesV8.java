package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.world.server.ServerWorld;
public final class SpongeBiomesV8 implements SpongeBiomes{
    private static final Field BIOMES;
    static{try{BIOMES=ChunkBiomeContainer.class.getDeclaredField("biomes");BIOMES.setAccessible(true);}catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}}
    private final Map<Registry<net.minecraft.world.level.biome.Biome>,Map<Biome,ResourceLocation>> aliases=new WeakHashMap<>();
    private Tag data(net.minecraft.world.level.biome.Biome biome){return net.minecraft.world.level.biome.Biome.DIRECT_CODEC.encodeStart(NbtOps.INSTANCE,biome).result().orElseThrow(() -> new IllegalStateException("Cannot encode native biome"));}
    private ResourceLocation canonical(ServerWorld world,Biome biome){
        Registry<net.minecraft.world.level.biome.Biome> registry=registry(world);
        Map<Biome,ResourceLocation> known=aliases.computeIfAbsent(registry,key -> new IdentityHashMap<>());
        ResourceLocation cached=known.get(biome);if(cached!=null)return cached;
        // Generated API 8 biomes can be unregistered copies. Match the complete definition,
        // and refuse ambiguous matches rather than selecting a similar climate.
        Tag value=data((net.minecraft.world.level.biome.Biome)(Object)biome);ResourceLocation matched=null;
        for(net.minecraft.world.level.biome.Biome candidate:registry)if(value.equals(data(candidate))){
            ResourceLocation key=registry.getKey(candidate);
            if(matched!=null&&!matched.equals(key))throw new IllegalStateException("Unnamed biome matches multiple registered biomes: "+matched+", "+key);
            matched=key;
        }
        if(matched!=null)known.put(biome,matched);
        return matched;
    }
    private Registry<net.minecraft.world.level.biome.Biome> registry(ServerWorld world){return (Registry<net.minecraft.world.level.biome.Biome>)((ServerLevel)world).registryAccess().registry(Registry.BIOME_REGISTRY).get();}
    @Override public Biome biome(ServerWorld world,int x,int y,int z){return (Biome)(Object)((ServerLevel)world).getNoiseBiome(x>>2,y>>2,z>>2);}
    @Override public String name(ServerWorld world,int x,int y,int z){
        ResourceLocation key=registry(world).getKey((net.minecraft.world.level.biome.Biome)(Object)biome(world,x,y,z));
        if(key==null)key=BuiltinRegistries.BIOME.getKey((net.minecraft.world.level.biome.Biome)(Object)biome(world,x,y,z));
        if(key==null)key=canonical(world,biome(world,x,y,z));
        if(key==null)throw new IllegalStateException("Biome is absent from the world's native registry at "+x+","+y+","+z);
        return key.toString();
    }
    @Override public void setBiome(ServerWorld world,int x,int y,int z,Biome biome){
        // API 8's global biome registry can contain different instances from the level registry.
        String key=world.registry(TYPE).valueKey(biome).formatted();
        LevelChunk chunk=((ServerLevel)world).getChunk(x>>4,z>>4);
        try{
            net.minecraft.world.level.biome.Biome[] values=(net.minecraft.world.level.biome.Biome[])BIOMES.get(chunk.getBiomes());
            int quartY=Math.max(0,Math.min(values.length/16-1,y>>2));
            net.minecraft.world.level.biome.Biome target=registry(world).get(new ResourceLocation(key));
            if(target==null)throw new IllegalArgumentException("Unknown native biome: "+key);
            values[(quartY<<4)|(((z>>2)&3)<<2)|((x>>2)&3)]=target;
            chunk.setUnsaved(true);
        }catch(IllegalAccessException ex){throw new IllegalStateException("Cannot update native biome container",ex);}
    }
}
