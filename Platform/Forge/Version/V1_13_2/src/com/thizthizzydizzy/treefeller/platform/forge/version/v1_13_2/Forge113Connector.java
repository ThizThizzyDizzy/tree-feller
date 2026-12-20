package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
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
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePlatform;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.particles.ParticleType;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.SoundEvent;
public class Forge113Connector implements TreeFellerConnector{
    final Forge113Backend backend;
    final TickQueue tasks = new TickQueue(Throwable::printStackTrace);
    public Forge113Connector(Forge113Backend backend){this.backend = backend;}
    @Override public void registerIdentifiers(){
        Forge113Materials.blocks.forEach((name, state) -> Identifiers.register(IdentifierType.BLOCK, name, state));
        Forge113Materials.items.forEach((name, item) -> Identifiers.register(IdentifierType.ITEM, name, item));
        Map<String, ParticleType<?>> particles = new LinkedHashMap<>();
        Forge113Ops.collectParticles(particles);
        particles.forEach((name, type) -> Identifiers.register(IdentifierType.PARTICLE, name, type));
        Map<String, SoundEvent> sounds = new LinkedHashMap<>();
        Forge113Ops.collectSounds(sounds);
        sounds.forEach((name, sound) -> Identifiers.register(IdentifierType.SOUND, name, sound));
        Map<String, Object> enchantments = new LinkedHashMap<>();
        Forge113Ops.collectEnchantments(backend.server, enchantments);
        enchantments.forEach((name, ench) -> Identifiers.register(IdentifierType.ENCHANTMENT, name, ench));
        Map<String, Object> biomes = new LinkedHashMap<>();
        Forge113Ops.collectBiomes(backend.server, biomes);
        biomes.forEach((name, biome) -> Identifiers.register(IdentifierType.BIOME, name, biome));
        registerDimensions();
    }
    void registerDimensions(){
        if(backend.server==null)return;
        for(WorldServer level : backend.server.func_212370_w()){
            String key = Forge113Ops.dimensionId(level);
            Identifiers.register(IdentifierType.DIMENSION, key, key);
        }
    }
    @Override public Path configurationPath(){return backend.platform.configPath();}
    @Override public void log(String text){System.out.println("["+ForgePlatform.MOD_ID+"] "+text);}
    @Override public void schedule(int delayTicks, Runnable action){tasks.schedule(delayTicks, action);}
    @Override public TreeFellerConfiguration loadConfig(Function<Path, TreeFellerConfiguration> defaultLoader){
        return defaultLoader.apply(configurationPath());
    }
    @Override public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return Forge113BlockDefinition.class;
    }
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return Forge113ItemDefinition.class;
    }
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        Forge113Materials.blocks.forEach((name, state) -> blocks.put(name.replace("minecraft:", ""), new Forge113BlockDefinition(name)));
        Forge113Materials.items.forEach((name, item) -> items.put(name.replace("minecraft:", ""), new Forge113ItemDefinition(name)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result = new ArrayList<>();
        if(backend.server==null)return result;
        for(EntityPlayerMP player : backend.server.func_184103_al().func_181057_v()){
            boolean op = Forge113Ops.isOperator(backend.server, player);
            if(ForgePermissions.hasPermission(Forge113Ops.entityUuid(player), op, "treefeller.debug")){
                result.add(backend.player(player));
            }
        }
        return result;
    }
}
