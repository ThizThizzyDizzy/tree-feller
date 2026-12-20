package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.joml.Vector3f;
public class MojangWorldOpsV1_20_2 implements MojangWorldOps{
    @Override public int minHeight(ServerLevel level){return level.getMinBuildHeight();}
    @Override public int maxHeight(ServerLevel level){return level.getMaxBuildHeight();}
    @Override public String getBiome(ServerLevel level, BlockPos pos){
        return level.getBiome(pos).unwrapKey().map(k -> k.location().toString()).orElse("minecraft:plains");
    }
    @Override @SuppressWarnings("unchecked")
    public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Holder<Biome> holder = level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.tryParse(biomeId)));
        setBiomeHolder(level, x, y, z, holder);
    }
    @SuppressWarnings("unchecked")
    protected void setBiomeHolder(ServerLevel level, int x, int y, int z, Holder<Biome> holder){
        int[] quart = new int[]{x>>2, y>>2, z>>2};
        new BiomeManager((bx, by, bz) -> {
            quart[0] = bx;
            quart[1] = by;
            quart[2] = bz;
            return holder;
        }, BiomeManager.obfuscateSeed(level.getSeed())).getBiome(new BlockPos(x, y, z));
        int minQy = minHeight(level)>>2;
        int maxQy = (maxHeight(level)-1)>>2;
        quart[1] = Math.max(minQy, Math.min(maxQy, quart[1]));
        LevelChunk chunk = level.getChunk(quart[0]>>2, quart[2]>>2);
        int sectionIndex = level.getSectionIndex(quart[1]<<2);
        if(sectionIndex>=0 && sectionIndex<chunk.getSectionsCount()){
            LevelChunkSection section = chunk.getSection(sectionIndex);
            PalettedContainer<Holder<Biome>> container = (PalettedContainer<Holder<Biome>>)section.getBiomes();
            container.set(quart[0] & 3, quart[1] & 3, quart[2] & 3, holder);
            markChunkDirty(chunk);
        }
    }
    protected void markChunkDirty(LevelChunk chunk){chunk.setUnsaved(true);}
    @Override public ParticleOptions dustParticle(int r, int g, int b, float scale){
        return new DustParticleOptions(new Vector3f(r/255f, g/255f, b/255f), scale);
    }
    @Override @SuppressWarnings("unchecked")
    public ParticleOptions itemParticle(ParticleType<?> type, ItemStack stack){
        return new ItemParticleOption((ParticleType<ItemParticleOption>)type, stack);
    }
    @Override @SuppressWarnings("unchecked")
    public ParticleOptions blockParticle(ParticleType<?> type, BlockState state){
        return new BlockParticleOption((ParticleType<BlockParticleOption>)type, state);
    }
    @Override public void sendParticles(ServerLevel level, ParticleOptions effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        level.sendParticles(effect, x, y, z, count, dx, dy, dz, speed);
    }
    @Override public void playSound(ServerLevel level, double x, double y, double z, SoundEvent sound, float volume, float pitch){
        level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, volume, pitch);
    }
    @Override public void createExplosion(ServerLevel level, double x, double y, double z, float power, boolean fire){
        level.explode(null, x, y, z, power, fire, Level.ExplosionInteraction.TNT);
    }
    @Override public List<Entity> allEntities(ServerLevel level){
        List<Entity> out = new ArrayList<>();
        for(Entity e : level.getAllEntities())out.add(e);
        return out;
    }
    @Override public List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity be, ServerPlayer player, ItemStack tool){
        return Block.getDrops(state, level, pos, be, player, tool);
    }
    @Override public int getRandomTickSpeed(ServerLevel level){
        return level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, ServerLevel level, int value){
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(value, server);
    }
    @Override public boolean getMobSpawning(ServerLevel level){
        return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }
    @Override public void setMobSpawning(MinecraftServer server, ServerLevel level, boolean value){
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(value, server);
    }
    @Override public boolean getDaylightCycle(ServerLevel level){
        return level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerLevel level, boolean value){
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(value, server);
    }
    @Override public void clearWeather(ServerLevel level){
        level.setWeatherParameters(6000, 0, false, false);
    }
    @Override public void setTimeOfDay(ServerLevel level, long ticks){
        level.setDayTime(ticks);
    }
    @Override public long getTimeOfDay(ServerLevel level){
        return level.getDayTime();
    }
    @Override public void setBlockNoPhysics(ServerLevel level, BlockPos pos, BlockState state){
        if(state.getBlock() instanceof FallingBlock){
            BlockState placeholder = Blocks.STONE.defaultBlockState();
            level.setBlock(pos, placeholder, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            LevelChunk chunk = level.getChunk(pos.getX()>>4, pos.getZ()>>4);
            int idx = level.getSectionIndex(pos.getY());
            if(idx>=0 && idx<chunk.getSectionsCount()){
                chunk.getSection(idx).setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state);
                markChunkDirty(chunk);
                level.sendBlockUpdated(pos, placeholder, state, Block.UPDATE_CLIENTS);
                return;
            }
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
    @Override public boolean isClientSide(ServerLevel level){
        return level.isClientSide;
    }
}
