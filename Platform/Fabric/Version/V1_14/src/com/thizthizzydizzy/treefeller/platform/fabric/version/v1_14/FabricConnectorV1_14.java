package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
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
import net.minecraft.class_2396;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
public class FabricConnectorV1_14 implements TreeFellerConnector{
    final FabricBackendV1_14 backend;
    final TickQueue tasks = new TickQueue(Throwable::printStackTrace);
    public FabricConnectorV1_14(FabricBackendV1_14 backend){this.backend = backend;}
    @Override public void registerIdentifiers(){
        FabricMaterialsV1_14.blocks.forEach((name, state) -> Identifiers.register(IdentifierType.BLOCK, name, state));
        FabricMaterialsV1_14.items.forEach((name, item) -> Identifiers.register(IdentifierType.ITEM, name, item));
        Map<String, class_2396<?>> particles = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectParticles(particles);
        particles.forEach((name, type) -> Identifiers.register(IdentifierType.PARTICLE, name, type));
        Map<String, class_3414> sounds = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectSounds(sounds);
        sounds.forEach((name, sound) -> Identifiers.register(IdentifierType.SOUND, name, sound));
        Map<String, Object> enchantments = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectEnchantments(backend.server, enchantments);
        enchantments.forEach((name, ench) -> Identifiers.register(IdentifierType.ENCHANTMENT, name, ench));
        Map<String, Object> biomes = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectBiomes(backend.server, biomes);
        biomes.forEach((name, biome) -> Identifiers.register(IdentifierType.BIOME, name, biome));
        registerDimensions();
    }
    void registerDimensions(){
        if(backend.server==null)return;
        for(class_3218 world : backend.server.method_3738()){
            String key = IntermediaryVersions.registries.dimensionId(world);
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
        return FabricBlockDefinitionV1_14.class;
    }
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return FabricItemDefinitionV1_14.class;
    }
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        FabricMaterialsV1_14.blocks.forEach((name, state) -> blocks.put(name.replace("minecraft:", ""), new FabricBlockDefinitionV1_14(name)));
        FabricMaterialsV1_14.items.forEach((name, item) -> items.put(name.replace("minecraft:", ""), new FabricItemDefinitionV1_14(name)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result = new ArrayList<>();
        if(backend.server==null)return result;
        for(class_3222 player : backend.server.method_3760().method_14571()){
            boolean op = IntermediaryVersions.player.isOperator(backend.server, player);
            if(FabricPermissions.hasPermission(player.method_5667(), op, "treefeller.debug")){
                result.add(backend.player(player));
            }
        }
        return result;
    }
}
