package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.config.DefaultConfigBuilder;
import com.thizthizzydizzy.treefeller.core.config.ISpecialConfigObject;
import com.thizthizzydizzy.treefeller.core.config.legacy.LegacyBukkitConfigImporter;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.TreeFellerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitApiConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitIdentifierConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitBlockDataConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitNbtConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.BukkitPacketConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.definition.BukkitBlockDefinition;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.definition.BukkitItemDefinition;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class BukkitConnector implements TreeFellerConnector{
    @Override
    public void schedule(int delayTicks, Runnable action){
        treefeller.scheduling.global(delayTicks,action);
    }

    private final TreeFellerBukkit treefeller;
    private static final String MINECRAFT_VERSION=Bukkit.getBukkitVersion().replaceFirst("^([0-9]+(?:\\.[0-9]+)*).*", "$1");
    public static BukkitBlockDataConnector blockData;
    public static BukkitApiConnector api;
    public static BukkitIdentifierConnector identifiers;
    public static BukkitPacketConnector packets;
    public static BukkitNbtConnector nbt;
    static{
        blockData = findConnector(BukkitBlockDataConnector.class, VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("1_8")
            .atVersion("1.13", "1_13")
            .match(MINECRAFT_VERSION));


    }
    private static <T> T findConnector(Class<T> clazz, String version){
        String packageName = clazz.getPackage().getName();
        String className = packageName+".version.v"+version.toLowerCase(Locale.ROOT)+"."+clazz.getSimpleName()+"V"+version;
        try{
            return (T)Class.forName(className).getConstructor().newInstance();
        }catch(Exception ex){
            throw new RuntimeException("Could not find bukkit connector version "+version+" of type "+clazz.getName(), ex);
        }
    }
    
    public BukkitConnector(TreeFellerBukkit treefeller){
        this.treefeller = treefeller;
        String nativeVersion=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("1_8")
                .atVersion("1.13","1_13").atVersion("1.13.1","1_13_2")
                .atVersion("1.16","1_16_1").atVersion("1.16.2","1_16_3").atVersion("1.16.4","1_16_5")
                .atVersion("1.17","1_17_1").atVersion("1.18","1_18_R1").atVersion("1.18.2","1_18_R2")
                .atVersion("1.19","1_19_R1").atVersion("1.19.1","1_19_R1_1").atVersion("1.19.3","1_19_R2").atVersion("1.19.4","1_19_R3")
                .atVersion("1.20","1_20_R1").atVersion("1.20.2","1_20_R2").atVersion("1.20.3","1_20_R3").atVersion("1.20.5","1_20_R4")
                .atVersion("1.21","1_21_R1").atVersion("1.21.2","1_21_R2").atVersion("1.21.4","1_21_R3")
                .atVersion("1.21.5","1_21_R4").atVersion("1.21.6","1_21_R5").atVersion("1.21.9","1_21_R6")
                .atVersion("1.21.11","1_21_R7").atVersion("26.1","26_R1").atVersion("26.3","26_R2")
                .match(MINECRAFT_VERSION);
        if(nativeVersion.equals("1_8")){
            String craftPackage = Bukkit.getServer().getClass().getPackage().getName();
            switch(craftPackage.substring(craftPackage.lastIndexOf('.')+1)){
                case "v1_7_R4": nativeVersion = "1_7_R4"; break;
                case "v1_8_R3": nativeVersion = "1_8_R3"; break;
                case "v1_9_R2": nativeVersion = "1_9_R2"; break;
                case "v1_10_R1": nativeVersion = "1_10_R1"; break;
                case "v1_12_R1": nativeVersion = "1_12_R1"; break;
                case "v1_11_R1": nativeVersion = "1_11_R1"; break;
            }
        }
        identifiers=findConnector(BukkitIdentifierConnector.class,VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("1_8")
            .atVersion("1.7.10","1_7_R4").atVersion("1.8","1_8")
            .atVersion("1.13","1_13").atVersion("1.16","1_16_1").atVersion("1.16.4","1_16_5").atVersion("1.17","1_17_1")
            .atVersion("1.19","1_19_R1").atVersion("1.20.2","1_20_R2").atVersion("1.21.2","1_21_R2").match(MINECRAFT_VERSION));
        nbt=treefeller.createNbtConnector(nativeVersion);
        packets=treefeller.createPacketConnector(nativeVersion);
        api=treefeller.createApiConnector(VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("1_8")
            .atVersion("1.7.10","1_7_R4").atVersion("1.8","1_8").atVersion("1.8.8","1_8_R3").atVersion("1.9","1_9_R2")
            .atVersion("1.13","1_13").atVersion("1.16","1_16_1").atVersion("1.20.5","1_20_R4")
            .atVersion("1.21.2","1_21_R2").atVersion("1.21.5","1_21_R4").atVersion("1.21.11","1_21_R7")
            .atVersion("26.1","26_R1").match(MINECRAFT_VERSION));
    }
    @Override public void registerIdentifiers(){identifiers.register();}
    @Override public boolean supportsBukkitConfiguration(){return true;}
    @Override
    public Path configurationPath(){return new File(treefeller.getDataFolder(), "config.conf").toPath();}
    @Override
    public void log(String text){
        treefeller.getLogger().info(text);
    }
    @Override
    public TreeFellerConfiguration loadConfig(Function<Path, TreeFellerConfiguration> defaultLoader){
        Path config = new File(treefeller.getDataFolder(), "config.conf").toPath();
        Path legacy = new File(treefeller.getDataFolder(), "config.yml").toPath();
        if(!Files.exists(config)&&Files.exists(legacy)){
            try{
                String yaml = new String(Files.readAllBytes(legacy), StandardCharsets.UTF_8);
                YamlConfiguration parsed = new YamlConfiguration();
                parsed.loadFromString(yaml);
                LegacyBukkitConfigImporter.Result importResult =
                        LegacyBukkitConfigImporter.importConfiguration(yamlValues(parsed), name -> {
                            Material material=Material.matchMaterial(name);
                            return material==null?null:material.name();
                        });
                for(String warning : importResult.warnings)
                    treefeller.getLogger().warning("Legacy Bukkit configuration import: "+warning);
                Path candidate = config.resolveSibling("config.imported.conf");
                Path report = config.resolveSibling("config.import-report.md");
                importResult.write(candidate, report);
                throw new IllegalStateException("Legacy Bukkit configuration imported to "+candidate+". Review "+report
                        +" for unmatched fields before placing the reviewed configuration at "+config);
            }catch(IOException|InvalidConfigurationException ex){
                throw new IllegalStateException("Could not import legacy Bukkit configuration; the original config.yml has been retained", ex);
            }
        }
        return defaultLoader.apply(config);
    }
    private static Map<String, Object> yamlValues(ConfigurationSection section){
        Map<String, Object> result = new LinkedHashMap<>();
        for(String key : section.getKeys(false))result.put(key, yamlValue(section.get(key)));
        return result;
    }
    private static Object yamlValue(Object value){
        if(value instanceof ConfigurationSection)
            return yamlValues((ConfigurationSection)value);
        if(value instanceof Map){
            Map<String, Object> result = new LinkedHashMap<>();
            for(Map.Entry<?, ?> entry : ((Map<?, ?>)value).entrySet())
                result.put(String.valueOf(entry.getKey()), yamlValue(entry.getValue()));
            return result;
        }
        if(value instanceof List){
            List<Object> result = new ArrayList<>();
            for(Object entry : (List<?>)value)result.add(yamlValue(entry));
            return result;
        }
        return value;
    }
    @Override
    public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return BukkitBlockDefinition.class;
    }
    @Override
    public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value){
        return BukkitItemDefinition.class;
    }
    @Override
    public void buildDefaultConfig(TreeFellerConfiguration config){
        Map<String, IBlockDefinition> blocks = new LinkedHashMap<>();
        Map<String, IItemDefinition> items = new LinkedHashMap<>();
        for(Material m : Material.values()){
            String blockKey=identifiers.materialKey(m,true);
            String itemKey=identifiers.materialKey(m,false);
            String name = blockKey==null?null:blockKey.replaceFirst("^minecraft:","");
            if(m.isBlock()&&blockKey!=null)blocks.put(name, new BukkitBlockDefinition(m));
            if(itemKey==null)continue;
            BukkitItemDefinition item = new BukkitItemDefinition();
            item.material = Identifiers.name(IdentifierType.ITEM,m);
            items.put(itemKey.replaceFirst("^minecraft:",""), item);
        }
        identifiers.materialVariants(IdentifierType.BLOCK).forEach((key,material) ->
                blocks.put(key.replaceFirst("^minecraft:",""),new BukkitBlockDefinition(key)));
        identifiers.materialVariants(IdentifierType.ITEM).forEach((key,material) ->
                items.put(key.replaceFirst("^minecraft:",""),new BukkitItemDefinition(key)));
        DefaultConfigBuilder.build(config, blocks, items);
    }
    @Override
    public Collection<IPlayerConnector> getAdminPlayers(){
        ArrayList<IPlayerConnector> admins = new ArrayList<>();
        for(World world : treefeller.getServer().getWorlds()){
            for(Player player : world.getPlayers()){
                if(player.isOp())admins.add(treefeller.getPlayerConnector(player));
            }
        }
        return admins;
    }
}
