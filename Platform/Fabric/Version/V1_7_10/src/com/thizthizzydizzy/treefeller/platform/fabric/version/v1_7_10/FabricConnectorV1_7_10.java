package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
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
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import com.thizthizzydizzy.treefeller.platform.fabric.core.TreeFellerFabric;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.class_1170;
import net.minecraft.class_795;
import net.minecraft.class_798;
public class FabricConnectorV1_7_10 implements TreeFellerConnector{
    final FabricBackendV1_7_10 backend;
    final TickQueue tasks = new TickQueue(Throwable::printStackTrace);
    public FabricConnectorV1_7_10(FabricBackendV1_7_10 backend){this.backend = backend;}
    @Override public void registerIdentifiers(){
        FabricMaterialsV1_7_10.blocks.forEach((name, entry) -> Identifiers.register(IdentifierType.BLOCK, name, entry));
        FabricMaterialsV1_7_10.items.forEach((name, entry) -> Identifiers.register(IdentifierType.ITEM, name, entry));
        for(int id = 0; id<128; id++){
            String ench = LegacyIdentifiers.enchantment(id);
            if(ench!=null)Identifiers.register(IdentifierType.ENCHANTMENT, ench, id);
        }
        for(class_1170 biome : class_1170.method_6433()){
            if(biome!=null && biome.field_4660!=null){
                Identifiers.register(IdentifierType.BIOME, FabricMaterialsV1_7_10.biomeId(biome), biome);
            }
        }
        registerDimensions();
    }
    void registerDimensions(){
        if(backend.server==null || backend.server.field_3850==null)return;
        for(class_795 world : backend.server.field_3850){
            if(world==null)continue;
            String key = backend.world(world).getDimension();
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
        return FabricBlockDefinitionV1_7_10.class;
    }
    @Override public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return FabricItemDefinitionV1_7_10.class;
    }
    @Override public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        FabricMaterialsV1_7_10.blocks.forEach((name, entry) -> blocks.put(name.replace("minecraft:", ""), new FabricBlockDefinitionV1_7_10(name)));
        FabricMaterialsV1_7_10.items.forEach((name, entry) -> items.put(name.replace("minecraft:", ""), new FabricItemDefinitionV1_7_10(name)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override public Collection<IPlayerConnector> getAdminPlayers(){
        Collection<IPlayerConnector> result = new ArrayList<>();
        if(backend.server==null)return result;
        for(Object obj : backend.server.method_3004().field_2708){
            if(!(obj instanceof class_798))continue;
            class_798 player = (class_798)obj;
            boolean op = backend.server.method_3004().method_8229(player.method_8429());
            if(FabricPermissions.hasPermission(player.method_6099(), op, "treefeller.debug")){
                result.add(backend.player(player));
            }
        }
        return result;
    }
}
