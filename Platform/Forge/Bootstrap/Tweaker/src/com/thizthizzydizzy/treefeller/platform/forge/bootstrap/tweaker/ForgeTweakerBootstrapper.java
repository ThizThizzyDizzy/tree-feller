package com.thizthizzydizzy.treefeller.platform.forge.bootstrap.tweaker;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import net.minecraft.launchwrapper.ITweaker;
import net.minecraft.launchwrapper.LaunchClassLoader;
public class ForgeTweakerBootstrapper implements ITweaker{
    private File modsDir;
    @Override
    public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile){
        modsDir = new File(gameDir, "mods");
    }
    @Override
    public void injectIntoClassLoader(LaunchClassLoader classLoader){
        try{
            String platformName;
            try {
                Class.forName("net.minecraftforge.fml.relauncher.IFMLLoadingPlugin", false, this.getClass().getClassLoader());
                String mcVersion = readStaticString("net.minecraftforge.common.ForgeVersion", "mcVersion");
                if(mcVersion==null){
                    mcVersion = readStaticString("net.minecraftforge.common.MinecraftForge", "MC_VERSION");
                }
                if(mcVersion!=null && (mcVersion.equals("1.8") || mcVersion.startsWith("1.8."))){
                    platformName = "TreeFellerPlatformForgeVersionV1_8_9.jar";
                }else if(mcVersion!=null && mcVersion.equals("1.9.4")){
                    platformName = "TreeFellerPlatformForgeVersionV1_9_4.jar";
                }else if(mcVersion!=null && (mcVersion.equals("1.9") || mcVersion.startsWith("1.9."))){
                    platformName = "TreeFellerPlatformForgeVersionV1_9.jar";
                }else if(mcVersion!=null && (mcVersion.equals("1.10") || mcVersion.startsWith("1.10."))){
                    platformName = "TreeFellerPlatformForgeVersionV1_10_2.jar";
                }else{
                    platformName = "TreeFellerPlatformForgeVersionV1_12_2.jar";
                }
            } catch (ClassNotFoundException e) {
                platformName = "TreeFellerPlatformForgeVersionV1_7_10.jar";
            }

            System.out.println("Selected Forge Platform: "+platformName);

            InputStream is = getClass().getResourceAsStream("/META-INF/jars/"+platformName);
            Path tempDir = Files.createDirectories(new File(modsDir, "treefeller").toPath());
            Path extractedJar = tempDir.resolve("TreeFellerPlatformForge.jar");
            Files.copy(is, extractedJar, StandardCopyOption.REPLACE_EXISTING);

            classLoader.addURL(extractedJar.toFile().toURI().toURL());

            System.out.println("Successfully injected Forge Platform.");
        }catch(IOException e){
            throw new RuntimeException("Failed to inject Forge Platform.");
        }
    }
    private String readStaticString(String className, String fieldName){
        try{
            Class<?> owner = Class.forName(className, false, this.getClass().getClassLoader());
            Object value = owner.getField(fieldName).get(null);
            return value instanceof String ? (String)value : null;
        }catch(Throwable ignored){
            return null;
        }
    }
    @Override
    public String getLaunchTarget(){
        return null;
    }
    @Override
    public String[] getLaunchArguments(){
        return new String[0];
    }
}
