package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangTestOutputRecorder;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangVersions;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangWorldOpsV1_20_2;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
public class MojangWorldOpsV1_21_2 extends MojangWorldOpsV1_20_2{
    @Override public int minHeight(ServerLevel level){return level.getMinY();}
    @Override public int maxHeight(ServerLevel level){return level.getMaxY();}
    @Override protected void markChunkDirty(LevelChunk chunk){chunk.markUnsaved();}
    @Override public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Holder<Biome> holder = level.registryAccess().lookupOrThrow(Registries.BIOME)
                .getOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(biomeId)));
        setBiomeHolder(level, x, y, z, holder);
    }
    @Override public ParticleOptions dustParticle(int r, int g, int b, float scale){
        int rgb = ((r & 0xFF)<<16) | ((g & 0xFF)<<8) | (b & 0xFF);
        return new DustParticleOptions(rgb, scale);
    }
    @Override public void sendParticles(ServerLevel level, ParticleOptions effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        if(MojangVersions.structuredModelData){
            level.sendParticles(effect, false, false, x, y, z, count, dx, dy, dz, speed);
        }else{
            super.sendParticles(level, effect, x, y, z, count, dx, dy, dz, speed);
        }
    }
    @Override public void createExplosion(ServerLevel level, double x, double y, double z, float power, boolean fire){
        if(!MojangTestOutputRecorder.hasActiveRecorder()){
            level.explode(null, x, y, z, power, fire, Level.ExplosionInteraction.TNT);
            return;
        }
        int cx = (int)Math.floor(x), cy = (int)Math.floor(y), cz = (int)Math.floor(z);
        int radius = power<=0f ? 0 : Math.min(8, Math.max(1, (int)Math.ceil(power*2f)));
        int before = radius==0 ? 0 : countNonAir(level, cx, cy, cz, radius);
        level.explode(null, x, y, z, power, fire, Level.ExplosionInteraction.TNT);
        int after = radius==0 ? 0 : countNonAir(level, cx, cy, cz, radius);
        MojangTestOutputRecorder.onExplosion(level, x, y, z, Math.max(0, before-after));
    }
    private static int countNonAir(ServerLevel level, int cx, int cy, int cz, int radius){
        int count = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for(int dx = -radius; dx<=radius; dx++){
            for(int dy = -radius; dy<=radius; dy++){
                for(int dz = -radius; dz<=radius; dz++){
                    cursor.set(cx+dx, cy+dy, cz+dz);
                    if(!level.getBlockState(cursor).isAir())count++;
                }
            }
        }
        return count;
    }
}
