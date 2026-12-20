package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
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
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
public class Forge17Connector implements TreeFellerConnector{
    final Forge17Backend backend;
    final TickQueue tasks = new TickQueue(Throwable::printStackTrace);
    public Forge17Connector(Forge17Backend backend){this.backend = backend;}
    @Override public void registerIdentifiers(){
        Forge17Materials.blocks.forEach((name, entry) -> Identifiers.register(IdentifierType.BLOCK, name, entry));
        Forge17Materials.items.forEach((name, entry) -> Identifiers.register(IdentifierType.ITEM, name, entry));
        for(int id = 0; id<128; id++){
            String ench = LegacyIdentifiers.enchantment(id);
            if(ench!=null)Identifiers.register(IdentifierType.ENCHANTMENT, ench, id);
        }
        for(BiomeGenBase biome : BiomeGenBase.func_150565_n()){
            if(biome!=null && biome.field_76791_y!=null){
                Identifiers.register(IdentifierType.BIOME, Forge17Materials.biomeId(biome), biome);
            }
        }
        registerDimensions();
    }
    void registerDimensions(){
        if(backend.server==null || backend.server.field_71305_c==null)return;
        for(WorldServer world : backend.server.field_71305_c){
            if(world==null)continue;
            String key = backend.world(world).getDimension();
            Identifiers.register(IdentifierType.DIMENSION, key, key);
        }
    }
    @Override public Path configurationPath(){return TreeFellerForge.configPath;}
    @Override public void log(String text){System.out.println("["+"treefeller"+"] "+text);}
    @Override public void schedule(int delayTicks, Runnable action){tasks.schedule(delayTicks, action);}
    @Override public TreeFellerConfiguration loadConfig(Function<Path, TreeFellerConfiguration> defaultLoader){
        return defaultLoader.apply(configurationPath());
    }
    @Override public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return Forge17BlockDefinition.class;
    }
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return Forge17ItemDefinition.class;
    }
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        Forge17Materials.blocks.forEach((name, entry) -> blocks.put(name.replace("minecraft:", ""), new Forge17BlockDefinition(name)));
        Forge17Materials.items.forEach((name, entry) -> items.put(name.replace("minecraft:", ""), new Forge17ItemDefinition(name)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result = new ArrayList<>();
        if(backend.server==null)return result;
        for(Object obj : backend.server.func_71203_ab().field_72404_b){
            if(!(obj instanceof EntityPlayerMP))continue;
            EntityPlayerMP player = (EntityPlayerMP)obj;
            boolean op = backend.server.func_71203_ab().func_152596_g(player.func_146103_bH());
            if(ForgePermissions.hasPermission(player.func_110124_au(), op, "treefeller.debug")){
                result.add(backend.player(player));
            }
        }
        return result;
    }
}
