package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.platform.fabric.core.TreeFellerFabric;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
public final class IntermediaryVersions{
    private static final String VERSION = TreeFellerFabric.minecraftVersion();
    public static final boolean structuredModelData = atLeast("1.21.4");
    public static final boolean identifiedAttributes = atLeast("1.21");
    public static final boolean simpleAttributeIds = atLeast("1.21.2");
    public static final boolean flatItemModifiers = atLeast("1.21.5");
    public static final boolean components = atLeast("1.20.5");
    public static final IntermediaryHooks hooks = load(IntermediaryHooks.class,
            VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("v1_14.IntermediaryHooksV1_14")
                    .atVersion("1.16.5", "v1_16.IntermediaryHooksV1_16")
                    .atVersion("1.17", "v1_14.IntermediaryHooksV1_14")
                    .atVersion("1.17.1", "v1_16.IntermediaryHooksV1_16")
                    .atVersion("1.19", "v1_19.IntermediaryHooksV1_19")
                    .atVersion("1.19.1", "v1_19.IntermediaryHooksV1_19_1")
                    .atVersion("1.19.3", "v1_19_3.IntermediaryHooksV1_19_3")
                    .match(VERSION));
    public static final IntermediaryRegistries registries = load(IntermediaryRegistries.class,
            VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("v1_14.IntermediaryRegistriesV1_14")
                    .atVersion("1.16", "v1_16.IntermediaryRegistriesV1_16")
                    .atVersion("1.16.2", "v1_16.IntermediaryRegistriesV1_16_2")
                    .atVersion("1.17", "v1_17.IntermediaryRegistriesV1_17")
                    .atVersion("1.18.2", "v1_18_2.IntermediaryRegistriesV1_18_2")
                    .atVersion("1.19.3", "v1_19_3.IntermediaryRegistriesV1_19_3")
                    .atVersion("1.21", "v1_21.IntermediaryRegistriesV1_21")
                    .atVersion("1.21.2", "v1_21_2.IntermediaryRegistriesV1_21_2")
                    .match(VERSION));
    public static final IntermediaryWorldOps world = load(IntermediaryWorldOps.class,
            VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("v1_14.IntermediaryWorldOpsV1_14")
                    .atVersion("1.15", "v1_16.IntermediaryWorldOpsV1_15")
                    .atVersion("1.16", "v1_16.IntermediaryWorldOpsV1_16")
                    .atVersion("1.16.2", "v1_16.IntermediaryWorldOpsV1_16_2")
                    .atVersion("1.17", "v1_17.IntermediaryWorldOpsV1_17")
                    .atVersion("1.18", "v1_18_2.IntermediaryWorldOpsV1_18")
                    .atVersion("1.18.2", "v1_18_2.IntermediaryWorldOpsV1_18_2")
                    .atVersion("1.19", "v1_19.IntermediaryWorldOpsV1_19")
                    .atVersion("1.19.3", "v1_19_3.IntermediaryWorldOpsV1_19_3")
                    .atVersion("1.21.2", "v1_21_2.IntermediaryWorldOpsV1_21_2")
                    .atVersion("1.21.5", "v1_21_2.IntermediaryWorldOpsV1_21_5")
                    .atVersion("1.21.11", "v1_21_11.IntermediaryWorldOpsV1_21_11")
                    .match(VERSION));
    public static final IntermediaryNbtOps nbt = load(IntermediaryNbtOps.class,
            VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("v1_14.IntermediaryNbtOpsV1_14")
                    .atVersion("1.15", "v1_16.IntermediaryNbtOpsV1_15")
                    .atVersion("1.16", "v1_16.IntermediaryNbtOpsV1_16")
                    .atVersion("1.16.2", "v1_16.IntermediaryNbtOpsV1_16_2")
                    .atVersion("1.17", "v1_17.IntermediaryNbtOpsV1_17")
                    .atVersion("1.18", "v1_18_2.IntermediaryNbtOpsV1_18_2")
                    .atVersion("1.20.5", "v1_20_5.IntermediaryNbtOpsV1_20_5")
                    .atVersion("1.21", "v1_21.IntermediaryNbtOpsV1_21")
                    .atVersion("1.21.2", "v1_21_2.IntermediaryNbtOpsV1_21_2")
                    .atVersion("1.21.5", "v1_21_2.IntermediaryNbtOpsV1_21_5")
                    .atVersion("1.21.6", "v1_21_6.IntermediaryNbtOpsV1_21_6")
                    .atVersion("1.21.11", "v1_21_11.IntermediaryNbtOpsV1_21_11")
                    .match(VERSION));
    public static final IntermediaryPlayerOps player = load(IntermediaryPlayerOps.class,
            VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT)
                    .ascending("v1_14.IntermediaryPlayerOpsV1_14")
                    .atVersion("1.16", "v1_16.IntermediaryPlayerOpsV1_16_1")
                    .atVersion("1.16.2", "v1_16.IntermediaryPlayerOpsV1_16")
                    .atVersion("1.17", "v1_17.IntermediaryPlayerOpsV1_17")
                    .atVersion("1.19", "v1_19.IntermediaryPlayerOpsV1_19")
                    .atVersion("1.19.1", "v1_19.IntermediaryPlayerOpsV1_19_1")
                    .atVersion("1.19.3", "v1_19_3.IntermediaryPlayerOpsV1_19_3")
                    .atVersion("1.19.4", "v1_19_3.IntermediaryPlayerOpsV1_19_4")
                    .atVersion("1.20", "v1_20_2.IntermediaryPlayerOpsV1_20")
                    .atVersion("1.20.2", "v1_20_2.IntermediaryPlayerOpsV1_20_2")
                    .atVersion("1.20.5", "v1_20_5.IntermediaryPlayerOpsV1_20_5")
                    .atVersion("1.21.2", "v1_21_2.IntermediaryPlayerOpsV1_21_2")
                    .atVersion("1.21.5", "v1_21_2.IntermediaryPlayerOpsV1_21_5")
                    .atVersion("1.21.6", "v1_21_6.IntermediaryPlayerOpsV1_21_6")
                    .atVersion("1.21.9", "v1_21_11.IntermediaryPlayerOpsV1_21_11")
                    .match(VERSION));
    public static boolean atLeast(String target){
        return VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion(target, true).match(VERSION);
    }
    private static <T> T load(Class<T> type, String suffix){
        String className = "com.thizthizzydizzy.treefeller.platform.fabric.version."+suffix;
        try{
            return type.cast(Class.forName(className).getConstructor().newInstance());
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot load Fabric connector "+className+" for Minecraft "+VERSION, ex);
        }
    }
    private IntermediaryVersions(){}
}
