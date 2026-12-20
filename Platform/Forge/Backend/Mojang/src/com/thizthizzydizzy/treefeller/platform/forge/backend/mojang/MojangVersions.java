package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
public final class MojangVersions{
    private static String version = "1.20.2";
    public static boolean structuredModelData;
    public static boolean identifiedAttributes;
    public static boolean simpleAttributeIds;
    public static boolean flatItemModifiers;
    public static boolean components;
    public static MojangRegistries registries;
    public static MojangWorldOps world;
    public static MojangNbtOps nbt;
    public static MojangPlayerOps player;
    public static void init(String mcVersion){
        version = mcVersion;
        structuredModelData = atLeast("1.21.4");
        identifiedAttributes = atLeast("1.21");
        simpleAttributeIds = atLeast("1.21.2");
        flatItemModifiers = atLeast("1.21.5");
        components = atLeast("1.20.5");
        registries = load(MojangRegistries.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("mojang.MojangRegistriesV1_20_2")
                        .atVersion("1.21", "mojang.v1_21.MojangRegistriesV1_21")
                        .atVersion("1.21.2", "mojang.v1_21_2.MojangRegistriesV1_21_2")
                        .atVersion("1.21.11", "mojang.v1_21_11.MojangRegistriesV1_21_11")
                        .match(version));
        world = load(MojangWorldOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("mojang.MojangWorldOpsV1_20_2")
                        .atVersion("1.21.2", "mojang.v1_21_2.MojangWorldOpsV1_21_2")
                        .atVersion("1.21.5", "mojang.v1_21_2.MojangWorldOpsV1_21_5")
                        .atVersion("1.21.11", "mojang.v1_21_11.MojangWorldOpsV1_21_11")
                        .atVersion("26.1", "mojang.v26.MojangWorldOpsV26")
                        .match(version));
        nbt = load(MojangNbtOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("mojang.MojangNbtOpsV1_20_2")
                        .atVersion("1.20.5", "mojang.v1_20_5.MojangNbtOpsV1_20_5")
                        .atVersion("1.21", "mojang.v1_21.MojangNbtOpsV1_21")
                        .atVersion("1.21.2", "mojang.v1_21_2.MojangNbtOpsV1_21_2")
                        .atVersion("1.21.5", "mojang.v1_21_2.MojangNbtOpsV1_21_5")
                        .atVersion("1.21.6", "mojang.v1_21_6.MojangNbtOpsV1_21_6")
                        .atVersion("1.21.11", "mojang.v1_21_11.MojangNbtOpsV1_21_11")
                        .match(version));
        player = load(MojangPlayerOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("mojang.MojangPlayerOpsV1_20_2")
                        .atVersion("1.20.5", "mojang.v1_20_5.MojangPlayerOpsV1_20_5")
                        .atVersion("1.21.2", "mojang.v1_21_2.MojangPlayerOpsV1_21_2")
                        .atVersion("1.21.5", "mojang.v1_21_2.MojangPlayerOpsV1_21_5")
                        .atVersion("1.21.6", "mojang.v1_21_6.MojangPlayerOpsV1_21_6")
                        .atVersion("1.21.9", "mojang.v1_21_11.MojangPlayerOpsV1_21_9")
                        .atVersion("1.21.11", "mojang.v1_21_11.MojangPlayerOpsV1_21_11")
                        .atVersion("26.1", "mojang.v26.MojangPlayerOpsV26")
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
            throw new IllegalStateException("Cannot load Forge/NeoForge Mojang connector "+className+" for Minecraft "+version, ex);
        }
    }
    private MojangVersions(){}
}
