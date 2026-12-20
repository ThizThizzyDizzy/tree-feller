package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_17_1;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19.SrgModernWorldOpsV1_19;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.LevelChunk;
public class SrgModernWorldOpsV1_17_1 extends SrgModernWorldOpsV1_19{
    private static Field biomesField;
    private static Field quartMinYField;
    private static Field quartHeightField;
    protected Registry<Biome> biomeRegistry(ServerLevel level){
        return level.m_5962_().m_175515_(Registry.f_122885_);
    }
    @Override public String getBiome(ServerLevel level, BlockPos pos){
        ResourceLocation id = biomeRegistry(level).m_7981_(level.m_46857_(pos));
        return id==null ? "minecraft:plains" : id.toString();
    }
    @Override public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Biome biome = biomeRegistry(level).m_7745_(new ResourceLocation(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        // The 1.17 overworld samples a constant column, unlike 1.18's 3D biomes.
        int[] quart = new int[3];
        level.m_6042_().m_63966_().m_7782_(BiomeManager.m_47877_(level.m_7328_()), x, y, z, (bx, by, bz) -> {
            quart[0] = bx;
            quart[1] = by;
            quart[2] = bz;
            return biome;
        });
        LevelChunk chunk = level.m_6325_(quart[0]>>2, quart[2]>>2);
        ChunkBiomeContainer container = chunk.m_6221_();
        if(container==null)return;
        try{
            if(biomesField==null){
                biomesField = ChunkBiomeContainer.class.getDeclaredField("f_62112_");
                biomesField.setAccessible(true);
                quartMinYField = ChunkBiomeContainer.class.getDeclaredField("f_156119_");
                quartMinYField.setAccessible(true);
                quartHeightField = ChunkBiomeContainer.class.getDeclaredField("f_156120_");
                quartHeightField.setAccessible(true);
            }
            Biome[] biomes = (Biome[])biomesField.get(container);
            int qMinY = quartMinYField.getInt(container);
            int qHeight = quartHeightField.getInt(container);
            int qx = quart[0] & 3;
            int qy = Mth.m_14045_(quart[1]-qMinY, 0, qHeight);
            int qz = quart[2] & 3;
            biomes[(qy<<4) | (qz<<2) | qx] = biome;
            markChunkDirty(chunk);
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot update 1.17.1 biome container", ex);
        }
    }
    public static int[] sampleQuart(ServerLevel level, int x, int y, int z){
        long seed = BiomeManager.m_47877_(level.m_7328_());
        int ix = x-2, iy = y-2, iz = z-2;
        int qx = ix>>2, qy = iy>>2, qz = iz>>2;
        double fx = (ix & 3)/4.0, fy = (iy & 3)/4.0, fz = (iz & 3)/4.0;
        int best = 0;
        double bestDist = Double.POSITIVE_INFINITY;
        for(int i = 0; i<8; i++){
            boolean ox = (i & 4)==0, oy = (i & 2)==0, oz = (i & 1)==0;
            int cx = ox ? qx : qx+1;
            int cy = oy ? qy : qy+1;
            int cz = oz ? qz : qz+1;
            double dx = ox ? fx : fx-1.0;
            double dy = oy ? fy : fy-1.0;
            double dz = oz ? fz : fz-1.0;
            double dist = fiddledDistance(seed, cx, cy, cz, dx, dy, dz);
            if(dist<bestDist){
                bestDist = dist;
                best = i;
            }
        }
        int minQy = level.m_141937_()>>2;
        int maxQy = (level.m_151558_()-1)>>2;
        int ry = Math.max(minQy, Math.min(maxQy, (best & 2)==0 ? qy : qy+1));
        return new int[]{(best & 4)==0 ? qx : qx+1, ry, (best & 1)==0 ? qz : qz+1};
    }
    private static double fiddledDistance(long seed, int x, int y, int z, double dx, double dy, double dz){
        long s = mix(seed, x);
        s = mix(s, y);
        s = mix(s, z);
        s = mix(s, x);
        s = mix(s, y);
        s = mix(s, z);
        double jx = fiddle(s);
        s = mix(s, seed);
        double jy = fiddle(s);
        s = mix(s, seed);
        double jz = fiddle(s);
        double a = dz+jz, b = dy+jy, c = dx+jx;
        return a*a + b*b + c*c;
    }
    private static long mix(long seed, long salt){
        seed *= seed * 6364136223846793005L + 1442695040888963407L;
        return seed + salt;
    }
    private static double fiddle(long s){
        double d = (double)Math.floorMod(s>>24, 1024)/1024.0;
        return (d-0.5)*0.9;
    }
}
