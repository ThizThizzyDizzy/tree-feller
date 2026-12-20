package com.thizthizzydizzy.treefeller.platform.forge.core;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
public final class ForgeDispatcher{
    private ForgeDispatcher(){}
    public static void initialize(ForgePlatform platform){
        String version = platform.minecraftVersion();
        String backendClass;
        String[] jarNames;
        if(platform.isNeoForge() || VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.20.6", true).match(version)){
            backendClass = "com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangBackend";
            jarNames = new String[]{
                "TreeFellerPlatformForgeBackendMojang.jar",
                "TreeFellerPlatformForgeBackendMojangV1_20_5.jar",
                "TreeFellerPlatformForgeBackendMojangV1_21.jar",
                "TreeFellerPlatformForgeBackendMojangV1_21_2.jar",
                "TreeFellerPlatformForgeBackendMojangV1_21_6.jar",
                "TreeFellerPlatformForgeBackendMojangV1_21_11.jar",
                "TreeFellerPlatformForgeBackendMojangV26.jar"
            };
        }else if(VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.17", true).match(version)){
            backendClass = "com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernBackend";
            jarNames = new String[]{
                "TreeFellerPlatformForgeBackendSrgModern.jar",
                "TreeFellerPlatformForgeBackendSrgModernV1_17_1.jar",
                "TreeFellerPlatformForgeBackendSrgModernV1_18_2.jar",
                "TreeFellerPlatformForgeBackendSrgModernV1_19.jar",
                "TreeFellerPlatformForgeBackendSrgModernV1_19_3.jar"
            };
        }else if(VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.13", true).match(version)){
            backendClass = "com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened.SrgFlattenedBackend";
            jarNames = new String[]{
                "TreeFellerPlatformForgeBackendSrgFlattened.jar",
                "TreeFellerPlatformForgeBackendSrgFlattenedV1_15.jar",
                "TreeFellerPlatformForgeBackendSrgFlattenedV1_14.jar"
            };
        }else{
            throw new IllegalStateException("Unsupported Minecraft version for TreeFeller Forge/NeoForge: "+version);
        }
        try{
            ClassLoader loader = loadBackendJars(platform.getClass().getClassLoader(), jarNames);
            ForgeBackend backend = (ForgeBackend)Class.forName(backendClass, true, loader).getConstructor().newInstance();
            backend.initialize(platform);
        }catch(Exception ex){
            throw new IllegalStateException("Failed to initialize TreeFeller backend "+backendClass+" for Minecraft "+version, ex);
        }
    }
    private static ClassLoader loadBackendJars(ClassLoader parent, String[] jarNames) throws IOException{
        Path tempDir = Files.createTempDirectory("treefeller-backend-");
        tempDir.toFile().deleteOnExit();
        List<URL> urls = new ArrayList<>();
        for(String jarName : jarNames){
            try(InputStream in = ForgeDispatcher.class.getResourceAsStream("/META-INF/jars/"+jarName)){
                if(in==null)continue;
                Path extracted = tempDir.resolve(jarName);
                extracted.toFile().deleteOnExit();
                Files.copy(in, extracted, StandardCopyOption.REPLACE_EXISTING);
                urls.add(extracted.toUri().toURL());
            }
        }
        if(urls.isEmpty())return parent;
        return new URLClassLoader(urls.toArray(new URL[0]), parent);
    }
}
