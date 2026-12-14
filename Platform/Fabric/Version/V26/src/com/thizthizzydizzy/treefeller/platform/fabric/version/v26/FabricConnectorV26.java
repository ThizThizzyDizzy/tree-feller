package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.concurrent.TickQueue;
import com.thizthizzydizzy.treefeller.core.config.DefaultConfigBuilder;
import com.thizthizzydizzy.treefeller.core.config.ISpecialConfigObject;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.TreeFellerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import com.thizthizzydizzy.treefeller.platform.fabric.core.TreeFellerFabric;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.particles.ParticleType;
public class FabricConnectorV26 implements TreeFellerConnector{
    final FabricBackendV26 backend;
    final TickQueue tasks = new TickQueue(Throwable::printStackTrace);
    public FabricConnectorV26(FabricBackendV26 backend){this.backend = backend;}
    @Override public void registerIdentifiers(){
        FabricMaterialsV26.blocks.forEach((name, state) -> Identifiers.register(IdentifierType.BLOCK, name, state));
        FabricMaterialsV26.items.forEach((name, item) -> Identifiers.register(IdentifierType.ITEM, name, item));
        for(ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE){
            Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if(id!=null)Identifiers.register(IdentifierType.PARTICLE, id.toString(), type);
        }
        for(SoundEvent event : BuiltInRegistries.SOUND_EVENT){
            Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(event);
            if(id!=null)Identifiers.register(IdentifierType.SOUND, id.toString(), event);
        }
        backend.server.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(registry ->
                registry.listElements().forEach(holder -> Identifiers.register(IdentifierType.ENCHANTMENT, holder.key().identifier().toString(), holder.value())));
        backend.server.registryAccess().lookup(Registries.BIOME).ifPresent(registry ->
                registry.listElements().forEach(holder -> Identifiers.register(IdentifierType.BIOME, holder.key().identifier().toString(), holder.value())));
        registerDimensions();
    }
    void registerDimensions(){
        if(backend.server==null)return;
        for(ServerLevel level : backend.server.getAllLevels()){
            String key = level.dimension().identifier().toString();
            Identifiers.register(IdentifierType.DIMENSION, key, key);
        }
    }
    @Override public Path configurationPath(){return TreeFellerFabric.configPath();}
    @Override public void log(String text){System.out.println("["+TreeFellerFabric.MOD_ID+"] "+text);}
    @Override public void schedule(int delayTicks, Runnable action){tasks.schedule(delayTicks, action);}
    @Override public TreeFellerConfiguration loadConfig(Function<Path, TreeFellerConfiguration> defaultLoader){
        return defaultLoader.apply(configurationPath());
    }
    @Override public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return FabricBlockDefinitionV26.class;
    }
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return FabricItemDefinitionV26.class;
    }
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        FabricMaterialsV26.blocks.forEach((name, state) -> blocks.put(name.replace("minecraft:", ""), new FabricBlockDefinitionV26(name)));
        FabricMaterialsV26.items.forEach((name, item) -> items.put(name.replace("minecraft:", ""), new FabricItemDefinitionV26(name)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result = new ArrayList<>();
        if(backend.server==null)return result;
        for(ServerPlayer player : backend.server.getPlayerList().getPlayers()){
            boolean op = backend.server.getPlayerList().isOp(player.nameAndId());
            if(FabricPermissions.hasPermission(player.getUUID(), op, "treefeller.debug")){
                result.add(backend.player(player));
            }
        }
        return result;
    }
}
