package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_18_2;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17.IntermediaryWorldOpsV1_17;
import net.minecraft.class_1959;
import net.minecraft.class_2378;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_3218;
import net.minecraft.class_4543;
public class IntermediaryWorldOpsV1_18 extends IntermediaryWorldOpsV1_17{
    protected static int[] sampleQuart(class_3218 world, int x, int y, int z){
        long seed = class_4543.method_27984(world.method_8412());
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
        int minQy = IntermediaryVersions.world.minHeight(world)>>2;
        int maxQy = (IntermediaryVersions.world.maxHeight(world)-1)>>2;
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
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override public void setBiome(class_3218 world, int x, int y, int z, String biomeId){
        class_2378<class_1959> registry = biomeRegistry(world);
        class_1959 biome = registry.method_10223(IntermediaryVersions.registries.id(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        int[] quart = sampleQuart(world, x, y, z);
        class_2818 chunk = world.method_8497(quart[0]>>2, quart[2]>>2);
        int idx = world.method_31602(quart[1]<<2);
        class_2826[] sections = chunk.method_12006();
        if(idx>=0 && idx<sections.length){
            class_2841 container = sections[idx].method_38294();
            container.method_12328(quart[0] & 3, quart[1] & 3, quart[2] & 3, biome);
            chunk.method_12008(true);
        }
    }
}
