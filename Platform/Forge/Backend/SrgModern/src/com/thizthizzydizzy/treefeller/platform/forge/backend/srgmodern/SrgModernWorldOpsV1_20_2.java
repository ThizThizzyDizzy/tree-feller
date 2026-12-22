package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import java.util.ArrayList;
import java.util.Collections;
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
public class SrgModernWorldOpsV1_20_2 implements SrgModernWorldOps{
    @Override public int minHeight(ServerLevel level){return level.m_141937_();}
    @Override public int maxHeight(ServerLevel level){return level.m_151558_();}
    @Override public String getBiome(ServerLevel level, BlockPos pos){
        return level.m_204166_(pos).m_203543_().map(k -> k.m_135782_().toString()).orElse("minecraft:plains");
    }
    @Override @SuppressWarnings("unchecked")
    public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Holder<Biome> holder = level.m_7654_().m_206579_().m_175515_(Registries.f_256952_)
                .m_246971_(ResourceKey.m_135785_(Registries.f_256952_, new ResourceLocation(biomeId)));
        setBiomeHolder(level, x, y, z, holder);
    }
    @SuppressWarnings("unchecked")
    protected void setBiomeHolder(ServerLevel level, int x, int y, int z, Object holderObj){
        Holder<Biome> holder = (Holder<Biome>)holderObj;
        int[] quart = new int[]{x>>2, y>>2, z>>2};
        new BiomeManager((bx, by, bz) -> {
            quart[0] = bx;
            quart[1] = by;
            quart[2] = bz;
            return holder;
        }, BiomeManager.m_47877_(level.m_7328_())).m_204214_(new BlockPos(x, y, z));
        int minQy = minHeight(level)>>2;
        int maxQy = (maxHeight(level)-1)>>2;
        quart[1] = Math.max(minQy, Math.min(maxQy, quart[1]));
        LevelChunk chunk = level.m_6325_(quart[0]>>2, quart[2]>>2);
        int sectionIndex = level.m_151564_(quart[1]<<2);
        if(sectionIndex>=0 && sectionIndex<chunk.m_7103_().length){
            LevelChunkSection section = chunk.m_183278_(sectionIndex);
            PalettedContainer<Holder<Biome>> container = (PalettedContainer<Holder<Biome>>)section.m_187996_();
            container.m_156470_(quart[0] & 3, quart[1] & 3, quart[2] & 3, holder);
            markChunkDirty(chunk);
        }
    }
    protected void markChunkDirty(LevelChunk chunk){chunk.m_8092_(true);}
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
        level.m_8767_(effect, x, y, z, count, dx, dy, dz, speed);
    }
    @Override public void playSound(ServerLevel level, double x, double y, double z, SoundEvent sound, float volume, float pitch){
        level.m_6263_(null, x, y, z, sound, SoundSource.BLOCKS, volume, pitch);
    }
    @Override public void createExplosion(ServerLevel level, double x, double y, double z, float power, boolean fire){
        level.m_255391_(null, x, y, z, power, fire, Level.ExplosionInteraction.TNT);
    }
    @Override public List<Entity> allEntities(ServerLevel level){
        List<Entity> out = new ArrayList<>();
        for(Entity e : level.m_8583_())out.add(e);
        return out;
    }
    @Override public List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity be, ServerPlayer player, ItemStack tool){
        if(state.m_60834_() && !tool.m_41735_(state))return Collections.emptyList();
        return Block.m_49874_(state, level, pos, be, player, tool);
    }
    @Override public int getRandomTickSpeed(ServerLevel level){
        return level.m_46469_().m_46215_(GameRules.f_46143_);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, ServerLevel level, int value){
        level.m_46469_().m_46170_(GameRules.f_46143_).m_151489_(value, server);
    }
    @Override public boolean getMobSpawning(ServerLevel level){
        return level.m_46469_().m_46207_(GameRules.f_46134_);
    }
    @Override public void setMobSpawning(MinecraftServer server, ServerLevel level, boolean value){
        level.m_46469_().m_46170_(GameRules.f_46134_).m_46246_(value, server);
    }
    @Override public boolean getDaylightCycle(ServerLevel level){
        return level.m_46469_().m_46207_(GameRules.f_46140_);
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerLevel level, boolean value){
        level.m_46469_().m_46170_(GameRules.f_46140_).m_46246_(value, server);
    }
    @Override public void clearWeather(ServerLevel level){
        level.m_8606_(6000, 0, false, false);
    }
    @Override public void setTimeOfDay(ServerLevel level, long ticks){
        level.m_8615_(ticks);
    }
    @Override public long getTimeOfDay(ServerLevel level){
        return level.m_46468_();
    }
    @Override public void setBlockNoPhysics(ServerLevel level, BlockPos pos, BlockState state){
        if(state.m_60734_() instanceof FallingBlock){
            BlockState placeholder = Blocks.f_50069_.m_49966_();
            level.m_7731_(pos, placeholder, 2 | 16);
            LevelChunk chunk = level.m_6325_(pos.m_123341_()>>4, pos.m_123343_()>>4);
            int idx = (pos.m_123342_()>>4)-(minHeight(level)>>4);
            LevelChunkSection[] sections = chunk.m_7103_();
            if(idx>=0 && idx<sections.length && sections[idx]!=null){
                sections[idx].m_62986_(pos.m_123341_() & 15, pos.m_123342_() & 15, pos.m_123343_() & 15, state);
                markChunkDirty(chunk);
                level.m_7260_(pos, placeholder, state, 2);
                return;
            }
        }
        level.m_7731_(pos, state, 2 | 16);
    }
    @Override public boolean isClientSide(ServerLevel level){
        return level.f_46443_;
    }
}
