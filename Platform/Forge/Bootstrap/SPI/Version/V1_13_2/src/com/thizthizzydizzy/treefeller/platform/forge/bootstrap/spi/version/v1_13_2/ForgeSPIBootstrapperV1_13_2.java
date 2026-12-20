package com.thizthizzydizzy.treefeller.platform.forge.bootstrap.spi.version.v1_13_2;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileLocator;
import net.minecraftforge.fml.loading.moddiscovery.IModLocator;
import net.minecraftforge.fml.loading.moddiscovery.ModFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
public class ForgeSPIBootstrapperV1_13_2 extends AbstractJarFileLocator implements IModLocator{
    private boolean flattened;
    @Override
    public List<ModFile> scanMods(){
        Path treeFellerPath;
        try{
            String platform = flattened ? "TreeFellerPlatformForgeVersionV1_14_4.jar" : "TreeFellerPlatformForgeVersionV1_13_2.jar";
            InputStream is = getClass().getResourceAsStream("/META-INF/jars/"+platform);
            if(is==null)
                throw new RuntimeException("Could not find platform jarfile in /META-INF/jars!");

            Path modsDir = FMLPaths.GAMEDIR.get().resolve("mods");
            Path tempDir = Files.createDirectories(modsDir.resolve("treefeller"));
            Path extractedJar = tempDir.resolve("TreeFellerPlatformForge.jar");

            Files.copy(is, extractedJar, StandardCopyOption.REPLACE_EXISTING);

            Path sourceJar;
            System.out.println("Finding TreeFeller core...");
            try(Stream<Path> s = Files.walk(modsDir, 1)){
                sourceJar = s.filter(p -> p.toString().endsWith(".jar"))
                    .filter(p -> {
                        try(ZipFile zipFile = new ZipFile(p.toFile())){
                            return zipFile.stream().anyMatch(entry -> entry.getName().startsWith("com/thizthizzydizzy/treefeller/core"));
                        }catch(IOException e){
                            return false;
                        }
                    })
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Could not find main TreeFeller jar file!"));
            }

            System.out.println("Copying TreeFeller core files from "+sourceJar.getFileName());
            try(FileSystem srcFs = FileSystems.newFileSystem(sourceJar, (ClassLoader)null); FileSystem destFs = FileSystems.newFileSystem(extractedJar, (ClassLoader)null)){
                String[] dirs = {
                    "/com/thizthizzydizzy/treefeller/core",
                    "/com/thizthizzydizzy/treefeller/lib",
                    "/com/thizthizzydizzy/treefeller/platform/utility",
                    "/com/thizthizzydizzy/treefeller/platform/forge/core",
                    "/META-INF/jars"
                };
                for(String dir : dirs){
                    if(dir.equals("/META-INF/jars") && !flattened)continue;
                    Path root = srcFs.getPath(dir);
                    if(!Files.exists(root))continue;
                    Files.walk(root).forEach(sourcePath -> {
                        try{
                            if(dir.equals("/META-INF/jars") && !Files.isDirectory(sourcePath) && !sourcePath.getFileName().toString().startsWith("TreeFellerPlatformForgeBackendSrgFlattened"))return;
                            Path relativePath = srcFs.getPath("/").relativize(sourcePath);
                            Path destPath = destFs.getPath(relativePath.toString());

                            if(Files.isDirectory(sourcePath)){
                                Files.createDirectories(destPath);
                            }else if(dir.equals("/META-INF/jars")){
                                copyEarlyBackend(sourcePath, destPath);
                            }else{
                                Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
                            }
                        }catch(IOException e){
                            throw new RuntimeException("Failed to copy class: "+sourcePath, e);
                        }
                    });
                }
            }

            treeFellerPath = extractedJar.toAbsolutePath();
            System.out.println("Extracted Forge Platform");
        }catch(IOException e){
            throw new RuntimeException("Failed to initialize bootstrapper", e);
        }
        ModFile modFile = new ModFile(treeFellerPath, this);
        modJars.put(modFile, createFileSystem(modFile));
        return Arrays.asList(modFile);
    }
    // ServerWorld moved packages in 1.14.4. Adapt the shared backend descriptors
    // while extracting the nested jars for the 1.14.2 and 1.14.3 loader.
    private static void copyEarlyBackend(Path source, Path destination) throws IOException{
        SimpleRemapper names = new SimpleRemapper("net/minecraft/world/server/ServerWorld", "net/minecraft/world/ServerWorld");
        try(ZipInputStream in = new ZipInputStream(Files.newInputStream(source));
                ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(destination))){
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while((entry = in.getNextEntry())!=null){
                out.putNextEntry(new ZipEntry(entry.getName()));
                if(entry.getName().endsWith(".class")){
                    ClassWriter writer = new ClassWriter(0);
                    new ClassReader(in).accept(new ClassRemapper(writer, names), 0);
                    out.write(writer.toByteArray());
                }else{
                    int count;
                    while((count = in.read(buffer))!=-1)out.write(buffer, 0, count);
                }
                out.closeEntry();
            }
        }
    }
    @Override
    public String name(){
        return "treefeller-bootstrap";
    }
    @Override
    public void initArguments(Map<String, ?> map){
        flattened = String.valueOf(map.get("mcVersion")).startsWith("1.14.");
    }
}
