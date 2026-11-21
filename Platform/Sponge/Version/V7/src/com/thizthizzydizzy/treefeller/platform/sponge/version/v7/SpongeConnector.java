package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.concurrent.TickQueue;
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
import org.spongepowered.api.world.World;
import org.spongepowered.common.bridge.world.WorldServerBridge;
import org.spongepowered.api.block.BlockType;
import org.spongepowered.api.item.ItemType;
import org.spongepowered.api.scheduler.Task;
public class SpongeConnector implements TreeFellerConnector{
    final TreeFellerSponge plugin;
    final TickQueue tasks=new TickQueue(Throwable::printStackTrace);
    public SpongeConnector(TreeFellerSponge plugin){this.plugin=plugin;Task.builder().intervalTicks(1).execute(tasks::tick).submit(plugin);}
    @Override public void registerIdentifiers(){
        for(BlockType type:Sponge.getRegistry().getAllOf(BlockType.class))Identifiers.register(IdentifierType.BLOCK,type.getId(),type.getDefaultState());
        SpongeMaterials.blocks.forEach((name,state) -> Identifiers.register(IdentifierType.BLOCK,SpongeMaterials.identifier(state),state,name));
        for(ItemType type:Sponge.getRegistry().getAllOf(ItemType.class))Identifiers.register(IdentifierType.ITEM,type.getId(),org.spongepowered.api.item.inventory.ItemStack.of(type));
        SpongeMaterials.items.forEach((name,item) -> Identifiers.register(IdentifierType.ITEM,SpongeMaterials.identifier(item),item,name));
        for(org.spongepowered.api.world.biome.BiomeType type:Sponge.getRegistry().getAllOf(org.spongepowered.api.world.biome.BiomeType.class))Identifiers.register(IdentifierType.BIOME,type.getId(),type,type.getName());
        for(org.spongepowered.api.item.enchantment.EnchantmentType type:Sponge.getRegistry().getAllOf(org.spongepowered.api.item.enchantment.EnchantmentType.class))Identifiers.register(IdentifierType.ENCHANTMENT,type.getId(),type,type.getName());
        for(org.spongepowered.api.effect.sound.SoundType type:Sponge.getRegistry().getAllOf(org.spongepowered.api.effect.sound.SoundType.class))Identifiers.register(IdentifierType.SOUND,type.getId(),type,type.getName());
        for(org.spongepowered.api.effect.particle.ParticleType type:Sponge.getRegistry().getAllOf(org.spongepowered.api.effect.particle.ParticleType.class)){
            net.minecraft.util.EnumParticleTypes nativeType=((org.spongepowered.common.effect.particle.SpongeParticleType)type).getInternalType();
            if(nativeType!=null)Identifiers.register(IdentifierType.PARTICLE,type.getId(),nativeType,type.getName(),nativeType.name(),nativeType.func_179346_b());
        }
        for(World world:Sponge.getServer().getWorlds())registerDimension(world);
    }
    static String dimensionKey(World world){
        int dimension=((WorldServerBridge)world).bridge$getDimensionId();
        switch(dimension){
            case 0:return "minecraft:overworld";
            case -1:return "minecraft:the_nether";
            case 1:return "minecraft:the_end";
            default:return LegacyIdentifiers.customDimension(world.getName(),world.getUniqueId());
        }
    }
    static String registerDimension(World world){
        String key=dimensionKey(world);
        int dimension=((WorldServerBridge)world).bridge$getDimensionId();
        String nativeType=dimension>=-1&&dimension<=1?world.getDimension().getType().getId():null;
        Identifiers.register(IdentifierType.DIMENSION,key,key,world.getName(),nativeType);
        return key;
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
        SpongeMaterials.blocks.forEach((name,state) -> blocks.put(name,new SpongeBlockDefinition(SpongeMaterials.identifier(state))));
        SpongeMaterials.items.forEach((name,stack) -> items.put(name,new SpongeItemDefinition(SpongeMaterials.identifier(stack))));
        DefaultConfigBuilder.build(config,blocks,items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result=new ArrayList<>();
        Sponge.getServer().getOnlinePlayers().stream().filter(p -> p.hasPermission("treefeller.debug")).forEach(p -> result.add(plugin.player(p)));
        return result;
    }
}
