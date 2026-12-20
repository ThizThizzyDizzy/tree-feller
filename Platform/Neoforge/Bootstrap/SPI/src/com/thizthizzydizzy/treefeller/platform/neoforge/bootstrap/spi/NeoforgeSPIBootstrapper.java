package com.thizthizzydizzy.treefeller.platform.neoforge.bootstrap.spi;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.moddiscovery.AbstractJarFileModLocator;
public class NeoforgeSPIBootstrapper extends AbstractJarFileModLocator{
    @Override
    public Stream<Path> scanCandidates(){
        try{
            String version = fetchMCVersion();
            String platformName = selectPlatform(version);
            if(platformName==null){
                return Stream.empty();
            }
            InputStream is = getClass().getResourceAsStream("/META-INF/jars/"+platformName);
            if(is==null){
                return Stream.empty();
            }
            Path tempDir = Files.createDirectories(FMLPaths.GAMEDIR.get().resolve("mods/treefeller"));
            Path extractedJar = tempDir.resolve("TreeFellerPlatformNeoforge.jar");
            Files.copy(is, extractedJar, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[treefeller] Extracted NeoForge legacy platform "+platformName+" for Minecraft "+version);
            return Collections.singletonList(extractedJar.toAbsolutePath()).stream();
        }catch(IOException e){
            throw new RuntimeException("Failed to initialize NeoForge bootstrapper", e);
        }
    }
    private static String selectPlatform(String version){
        String[] parts = version.split("\\.");
        try{
            if(parts.length>2 && parts[0].equals("1") && parts[1].equals("20")){
                int patch = Integer.parseInt(parts[2]);
                // 1.20.5 still uses IModLocator, but already has the new tick events.
                if(patch==5)return "TreeFellerPlatformNeoforgeVersionV1_20_6.jar";
                if(patch>=2 && patch<=4)return "TreeFellerPlatformNeoforgeVersionV1_20_2.jar";
            }
        }catch(NumberFormatException ignored){}
        return null;
    }
    private static String fetchMCVersion(){
        try{
            return FMLLoader.versionInfo().mcVersion();
        }catch(Throwable t){
            throw new RuntimeException("Could not fetch Minecraft version from NeoForge FMLLoader", t);
        }
    }
    @Override
    public String name(){
        return "treefeller-bootstrap";
    }
    @Override
    public void initArguments(Map<String, ?> map){
    }
}
