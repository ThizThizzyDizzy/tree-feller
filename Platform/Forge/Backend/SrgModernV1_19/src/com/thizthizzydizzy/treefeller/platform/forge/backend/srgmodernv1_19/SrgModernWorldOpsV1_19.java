package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19;
import com.mojang.math.Vector3f;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernWorldOpsV1_20_2;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.biome.Biome;
public class SrgModernWorldOpsV1_19 extends SrgModernWorldOpsV1_20_2{
    @Override public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Holder<Biome> holder = level.m_5962_().m_175515_(Registry.f_122885_)
                .m_206081_(ResourceKey.m_135785_(Registry.f_122885_, new ResourceLocation(biomeId)));
        setBiomeHolder(level, x, y, z, holder);
    }
    @Override public ParticleOptions dustParticle(int r, int g, int b, float scale){
        return new DustParticleOptions(new Vector3f(r/255f, g/255f, b/255f), scale);
    }
    @Override public void createExplosion(ServerLevel level, double x, double y, double z, float power, boolean fire){
        level.m_46518_(null, x, y, z, power, fire, Explosion.BlockInteraction.BREAK);
    }
}
