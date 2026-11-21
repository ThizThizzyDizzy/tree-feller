package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.platform.utility.version.VersionMatcher;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.api.registry.RegistryType;
import org.spongepowered.api.registry.RegistryRoots;
import org.spongepowered.api.world.biome.Biome;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.registry.RegistryTypes;
import org.spongepowered.api.world.gamerule.GameRule;
final class SpongeVersions{
    static final RegistryType<Biome> BIOME=RegistryType.of(RegistryRoots.MINECRAFT,ResourceKey.minecraft("worldgen/biome"));
    static final boolean structuredModelData=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21.4",true).match(Sponge.platform().minecraftVersion().name());
    static final boolean identifiedAttributes=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21",true).match(Sponge.platform().minecraftVersion().name());
    static final boolean simpleAttributeIds=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21.2",true).match(Sponge.platform().minecraftVersion().name());
    static final boolean flatItemModifiers=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21.5",true).match(Sponge.platform().minecraftVersion().name());
    static final boolean varintParticles=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.19",true).match(Sponge.platform().minecraftVersion().name());
    static final boolean components=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.20.5",true).match(Sponge.platform().minecraftVersion().name());
    static final SpongeTime time=time();
    private static SpongeTime time(){
        boolean clocks=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("26.1",true).match(Sponge.platform().minecraftVersion().name());
        if(!clocks)return new SpongeTimeV8();
        try{return (SpongeTime)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v26.SpongeTimeV26").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge world clock connector",ex);}
    }
    static final SpongeHeights heights=heights();
    private static SpongeHeights heights(){
        String implementation=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("").atVersion("1.17","v9.SpongeHeightsV9").atVersion("1.21.2","v17.SpongeHeightsV17").match(Sponge.platform().minecraftVersion().name());
        if(implementation.isEmpty())return new SpongeHeights(){public int min(org.spongepowered.api.world.server.ServerWorld world){return 0;}public int max(org.spongepowered.api.world.server.ServerWorld world){return 256;}};
        try{return (SpongeHeights)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version."+implementation).getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge height connector",ex);}
    }
    static final SpongeInventoryAccess inventory=inventory();
    static final SpongeLoot loot=loot();
    static final SpongeExplosion explosions=explosions();
    private static SpongeExplosion explosions(){
        String implementation=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("").atVersion("1.21.2","v13.SpongeExplosionV13").atVersion("1.21.3","v17.SpongeExplosionV17").match(Sponge.platform().minecraftVersion().name());
        if(implementation.isEmpty())return new SpongeExplosionV8();
        try{return (SpongeExplosion)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version."+implementation).getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge explosion connector",ex);}
    }

    static final SpongeBiomes biomes=biomes();
    private static SpongeBiomes biomes(){
        String implementation=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending("").atVersion("1.18","v9.SpongeBiomesV9").atVersion("1.18.2","v9.SpongeBiomesHolderV9").atVersion("1.19.3","v17.SpongeBiomesV17").match(Sponge.platform().minecraftVersion().name());
        if(implementation.isEmpty())return new SpongeBiomesV8();
        try{return (SpongeBiomes)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version."+implementation).getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge biome connector",ex);}
    }

    private static SpongeLoot loot(){
        boolean modern=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("26.1",true).match(Sponge.platform().minecraftVersion().name());
        if(!modern)return new SpongeNativeDrops();
        try{return (SpongeLoot)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v26.SpongeLootV26").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Minecraft 26 Sponge loot connector",ex);}
    }
    static SpongePacketConnector packets(){
        boolean modern=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.19.3",true).match(Sponge.platform().minecraftVersion().name());
        if(!modern)return new SpongePacketConnectorV8();
        try{return (SpongePacketConnector)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v17.SpongePacketConnectorV17").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load modern Sponge packet connector",ex);}
    }
    private static SpongeInventoryAccess inventory(){
        // Early API 12 releases for 1.21 predate the ItemStackLike inventory signatures.
        boolean stackLike;
        try{Class.forName("org.spongepowered.api.item.inventory.ItemStackLike",false,TreeFellerSponge.class.getClassLoader());stackLike=true;}
        catch(ClassNotFoundException ex){stackLike=false;}
        if(!stackLike)return new SpongeInventoryAccessV8();
        try{return (SpongeInventoryAccess)Class.forName("com.thizthizzydizzy.treefeller.platform.sponge.version.v12.SpongeInventoryAccessV12").getConstructor().newInstance();}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot load Sponge API 12 inventory connector",ex);}
    }
    private static final boolean RENAMED_RULES=VersionMatcher.by(VersionMatcher.VersionType.MINECRAFT).ascending(false).atVersion("1.21.11",true).match(Sponge.platform().minecraftVersion().name());
    static GameRule<Integer> randomTickRule(){
        ResourceKey key=RENAMED_RULES?ResourceKey.minecraft("random_tick_speed"):ResourceKey.sponge("random_tick_speed");
        return (GameRule<Integer>)(GameRule<?>)RegistryTypes.GAME_RULE.get().value(key);
    }
    static GameRule<Boolean> gameRule(boolean spawning){
        ResourceKey key=RENAMED_RULES?ResourceKey.minecraft(spawning?"spawn_mobs":"advance_time"):ResourceKey.sponge(spawning?"do_mob_spawning":"do_daylight_cycle");
        return (GameRule<Boolean>)(GameRule<?>)RegistryTypes.GAME_RULE.get().value(key);
    }
    private SpongeVersions(){}
}
