package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.concurrent.TickQueue;
import org.spongepowered.api.util.Ticks;
import com.thizthizzydizzy.treefeller.core.config.DefaultConfigBuilder;
import com.thizthizzydizzy.treefeller.core.config.ISpecialConfigObject;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.TreeFellerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.scheduler.Task;
public class SpongeConnector implements TreeFellerConnector{
    final TreeFellerSponge plugin;
    final TickQueue tasks=new TickQueue(Throwable::printStackTrace);
    public SpongeConnector(TreeFellerSponge plugin){this.plugin=plugin;Sponge.server().scheduler().submit(Task.builder().interval(Ticks.single()).execute(tasks::tick).plugin(plugin.container).build());}
    @Override public void registerIdentifiers(){
        SpongeMaterials.blocks.forEach((name,state) -> Identifiers.register(IdentifierType.BLOCK,name,state));
        SpongeMaterials.items.forEach((name,item) -> Identifiers.register(IdentifierType.ITEM,name,item));
        org.spongepowered.api.registry.RegistryTypes.ENCHANTMENT_TYPE.get().streamEntries().forEach(entry -> Identifiers.register(IdentifierType.ENCHANTMENT,entry.key().formatted(),entry.value()));
        org.spongepowered.api.registry.RegistryTypes.PARTICLE_TYPE.get().streamEntries().forEach(entry -> Identifiers.register(IdentifierType.PARTICLE,entry.key().formatted(),entry.value()));
        org.spongepowered.api.registry.RegistryTypes.SOUND_TYPE.get().streamEntries().forEach(entry -> Identifiers.register(IdentifierType.SOUND,entry.key().formatted(),entry.value()));
        for(org.spongepowered.api.world.server.ServerWorld world:Sponge.server().worldManager().worlds()){
            String key=world.key().formatted();
            Identifiers.register(IdentifierType.DIMENSION,key,key);
            world.registry(SpongeVersions.BIOME).streamEntries().forEach(entry -> Identifiers.register(IdentifierType.BIOME,entry.key().formatted(),entry.value()));
        }
    }
    @Override public Path configurationPath(){return plugin.configPath;}
    @Override public void log(String text){System.out.println("[treefeller] "+text);}
    @Override public void schedule(int delayTicks,Runnable action){tasks.schedule(delayTicks,action);}
    @Override public TreeFellerConfiguration loadConfig(Function<Path,TreeFellerConfiguration> loader){return loader.apply(configurationPath());}
    @Override public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config config,String key,ConfigValue value){return SpongeBlockDefinition.class;}
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config config,String key,ConfigValue value){return SpongeItemDefinition.class;}
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String,IBlockDefinition> blocks=new LinkedHashMap<>();
        Map<String,IItemDefinition> items=new LinkedHashMap<>();
        SpongeMaterials.blocks.forEach((name,state) -> blocks.put(name.replace("minecraft:",""),new SpongeBlockDefinition(name)));
        SpongeMaterials.items.forEach((name,stack) -> items.put(name.replace("minecraft:",""),new SpongeItemDefinition(name)));
        DefaultConfigBuilder.build(config,blocks,items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result=new ArrayList<>();
        Sponge.server().onlinePlayers().stream().filter(p -> p.hasPermission("treefeller.debug")).forEach(p -> result.add(plugin.player(p)));
        return result;
    }
}
