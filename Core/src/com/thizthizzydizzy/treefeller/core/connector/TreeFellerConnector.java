package com.thizthizzydizzy.treefeller.core.connector;
import com.thizthizzydizzy.treefeller.core.config.ISpecialConfigObject;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import java.nio.file.Path;
import java.util.Collection;
import java.util.function.Function;
public interface TreeFellerConnector{
    /** Supply native resource keys and platform aliases before configuration is parsed. */
    default void registerIdentifiers(){}
    default boolean supportsBukkitConfiguration(){return false;}
    /** Location of the active configuration; serialization belongs to Core. */
    public Path configurationPath();
    public void log(String text);
    /** Execute on the global server scheduler; use world/entity connectors for owned state. */
    public void schedule(int delayTicks, Runnable action);
    public TreeFellerConfiguration loadConfig(Function<Path, TreeFellerConfiguration> defaultLoader);
    public Class<? extends ISpecialConfigObject> mapBlockDefinitionClass(Config rawConfig, String key, ConfigValue value);
    public Class<? extends ISpecialConfigObject> mapItemDefinitionClass(Config rawConfig, String key, ConfigValue value);
    public void buildDefaultConfig(TreeFellerConfiguration config);
    public Collection<IPlayerConnector> getAdminPlayers();
}
