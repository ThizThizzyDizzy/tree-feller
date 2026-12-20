package com.thizthizzydizzy.treefeller.platform.neoforge.bootstrap.spi;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
public class NeoforgeCandidateLocator implements IModFileCandidateLocator{
    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline){
        try{
            Path modsDir = FMLPaths.MODSDIR.get();
            if(modsDir==null || !Files.isDirectory(modsDir))return;
            String mcVersion = detectMcVersion();
            String jarName = VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("TreeFellerPlatformNeoforgeVersionV1_20_6.jar")
                    .atVersion("26.2", "TreeFellerPlatformNeoforgeVersionV26.jar")
                    .match(mcVersion);
            InputStream is = getClass().getResourceAsStream("/META-INF/jars/"+jarName);
            if(is==null){
                System.out.println("[treefeller] Missing nested NeoForge platform jar: "+jarName);
                return;
            }
            Path tempDir = Files.createDirectories(modsDir.resolve("treefeller"));
            Path extractedJar = tempDir.resolve("TreeFellerPlatformNeoforge.jar").toAbsolutePath().normalize();
            try(InputStream in = is){
                Files.copy(in, extractedJar, StandardCopyOption.REPLACE_EXISTING);
            }
            pipeline.addPath(extractedJar, ModFileDiscoveryAttributes.DEFAULT, IncompatibleFileReporting.WARN_ALWAYS);
            System.out.println("[treefeller] Registered NeoForge platform jar via IModFileCandidateLocator ("+mcVersion+"): "+jarName);
        }catch(Throwable t){
            System.out.println("[treefeller] Failed in NeoforgeCandidateLocator: "+t);
            t.printStackTrace();
        }
    }
    private static String detectMcVersion(){
        try{
            return FMLLoader.versionInfo().mcVersion();
        }catch(Throwable ignored){}
        try{
            Object loader = FMLLoader.class.getMethod("getCurrent").invoke(null);
            Object info = loader.getClass().getMethod("getVersionInfo").invoke(loader);
            Method mcVersion = info.getClass().getMethod("mcVersion");
            return (String)mcVersion.invoke(info);
        }catch(Throwable ignored){
            return "1.20.6";
        }
    }
}
