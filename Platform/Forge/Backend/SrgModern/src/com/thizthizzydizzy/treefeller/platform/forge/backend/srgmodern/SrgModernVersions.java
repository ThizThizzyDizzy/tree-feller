package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
public final class SrgModernVersions{
    private static String version = "1.20.2";
    public static SrgModernRegistries registries;
    public static SrgModernWorldOps world;
    public static SrgModernNbtOps nbt;
    public static SrgModernPlayerOps player;
    public static void init(String mcVersion){
        version = mcVersion;
        registries = load(SrgModernRegistries.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgmodernv1_17_1.SrgModernRegistriesV1_17_1")
                        .atVersion("1.18.2", "srgmodernv1_19.SrgModernRegistriesV1_19")
                        .atVersion("1.19.3", "srgmodern.SrgModernRegistriesV1_20_2")
                        .match(version));
        world = load(SrgModernWorldOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgmodernv1_17_1.SrgModernWorldOpsV1_17_1")
                        .atVersion("1.18", "srgmodernv1_18_2.SrgModernWorldOpsV1_18")
                        .atVersion("1.18.2", "srgmodernv1_18_2.SrgModernWorldOpsV1_18_2")
                        .atVersion("1.19", "srgmodernv1_19.SrgModernWorldOpsV1_19")
                        .atVersion("1.19.3", "srgmodern.SrgModernWorldOpsV1_20_2")
                        .match(version));
        nbt = load(SrgModernNbtOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgmodernv1_17_1.SrgModernNbtOpsV1_17_1")
                        .atVersion("1.18", "srgmodernv1_18_2.SrgModernNbtOpsV1_18_2")
                        .atVersion("1.19", "srgmodern.SrgModernNbtOpsV1_20_2")
                        .match(version));
        player = load(SrgModernPlayerOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgmodernv1_18_2.SrgModernPlayerOpsV1_18_2")
                        .atVersion("1.19", "srgmodernv1_19.SrgModernPlayerOpsV1_19_0")
                        .atVersion("1.19.1", "srgmodernv1_19.SrgModernPlayerOpsV1_19")
                        .atVersion("1.19.3", "srgmodernv1_19_3.SrgModernPlayerOpsV1_19_3")
                        .atVersion("1.19.4", "srgmodernv1_19_3.SrgModernPlayerOpsV1_19_4")
                        .atVersion("1.20.2", "srgmodern.SrgModernPlayerOpsV1_20_2")
                        .match(version));
    }
    public static boolean atLeast(String target){
        return VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion(target, true).match(version);
    }
    private static <T> T load(Class<T> type, String suffix){
        String className = "com.thizthizzydizzy.treefeller.platform.forge.backend."+suffix;
        try{
            return type.cast(Class.forName(className).getConstructor().newInstance());
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot load Forge SRG-Modern connector "+className+" for Minecraft "+version, ex);
        }
    }
    private SrgModernVersions(){}
}
