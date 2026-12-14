package com.thizthizzydizzy.treefeller.platform.fabric.core;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
public class TreeFellerFabric implements ModInitializer{
    public static final String MOD_ID = "treefeller";
    private FabricBackend backend;
    @Override
    public void onInitialize(){
        String version = minecraftVersion();
        String implementation = VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                .ascending("com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10.FabricBackendV1_7_10")
                .atVersion("1.14", "com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.FabricBackendV1_14")
                .atVersion("26.1", "com.thizthizzydizzy.treefeller.platform.fabric.version.v26.FabricBackendV26")
                .match(version);
        try{
            backend = (FabricBackend)Class.forName(implementation).getConstructor().newInstance();
            backend.initialize();
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot load TreeFeller Fabric backend "+implementation+" for Minecraft "+version, ex);
        }
    }
    public static String minecraftVersion(){
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("1.21.11");
    }
    public static Path configPath(){
        return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID+".conf");
    }
    public static boolean isModLoaded(String id){
        return FabricLoader.getInstance().isModLoaded(id);
    }
}
