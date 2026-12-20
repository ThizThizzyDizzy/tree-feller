package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
public final class SrgFlattenedVersions{
    private static String version = "1.16.5";
    public static SrgFlattenedRegistries registries;
    public static SrgFlattenedWorldOps world;
    public static SrgFlattenedNbtOps nbt;
    public static SrgFlattenedPlayerOps player;
    public static void init(String mcVersion){
        version = mcVersion;
        registries = load(SrgFlattenedRegistries.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgflattenedv1_15.SrgFlattenedRegistriesV1_15")
                        .atVersion("1.16", "srgflattenedv1_15.SrgFlattenedRegistriesV1_16_1")
                        .atVersion("1.16.2", "srgflattened.SrgFlattenedRegistriesV1_16")
                        .match(version));
        world = load(SrgFlattenedWorldOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgflattenedv1_14.SrgFlattenedWorldOpsV1_14_2")
                        .atVersion("1.14.3", "srgflattenedv1_14.SrgFlattenedWorldOpsV1_14")
                        .atVersion("1.15", "srgflattenedv1_15.SrgFlattenedWorldOpsV1_15")
                        .atVersion("1.16", "srgflattenedv1_15.SrgFlattenedWorldOpsV1_16_1")
                        .atVersion("1.16.2", "srgflattened.SrgFlattenedWorldOpsV1_16")
                        .match(version));
        nbt = load(SrgFlattenedNbtOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgflattenedv1_14.SrgFlattenedNbtOpsV1_14")
                        .atVersion("1.15", "srgflattenedv1_15.SrgFlattenedNbtOpsV1_15")
                        .atVersion("1.16", "srgflattened.SrgFlattenedNbtOpsV1_16")
                        .match(version));
        player = load(SrgFlattenedPlayerOps.class,
                VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                        .ascending("srgflattenedv1_14.SrgFlattenedPlayerOpsV1_14")
                        .atVersion("1.15", "srgflattenedv1_15.SrgFlattenedPlayerOpsV1_15")
                        .atVersion("1.16", "srgflattenedv1_15.SrgFlattenedPlayerOpsV1_16_1")
                        .atVersion("1.16.2", "srgflattened.SrgFlattenedPlayerOpsV1_16")
                        .match(version));
    }
    private static <T> T load(Class<T> type, String suffix){
        String className = "com.thizthizzydizzy.treefeller.platform.forge.backend."+suffix;
        try{
            return type.cast(Class.forName(className).getConstructor().newInstance());
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot load Forge SRG-Flattened connector "+className+" for Minecraft "+version, ex);
        }
    }
    private SrgFlattenedVersions(){}
}
