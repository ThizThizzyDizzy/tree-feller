package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_18_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_17_1.SrgModernWorldOpsV1_17_1;
import java.lang.reflect.Field;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
public class SrgModernWorldOpsV1_18 extends SrgModernWorldOpsV1_17_1{
    private static Field sectionBiomesField;
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override public void setBiome(ServerLevel level, int x, int y, int z, String biomeId){
        Biome biome = biomeRegistry(level).m_7745_(new ResourceLocation(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        int[] quart = sampleQuart(level, x, y, z);
        LevelChunk chunk = level.m_6325_(quart[0]>>2, quart[2]>>2);
        int sectionIndex = level.m_151564_(quart[1]<<2);
        if(sectionIndex>=0 && sectionIndex<chunk.m_7103_().length){
            LevelChunkSection section = chunk.m_183278_(sectionIndex);
            try{
                if(sectionBiomesField==null){
                    sectionBiomesField = LevelChunkSection.class.getDeclaredField("f_187995_");
                    sectionBiomesField.setAccessible(true);
                }
                PalettedContainer container = (PalettedContainer)sectionBiomesField.get(section);
                container.m_156470_(quart[0] & 3, quart[1] & 3, quart[2] & 3, biome);
                markChunkDirty(chunk);
            }catch(ReflectiveOperationException ex){
                throw new IllegalStateException("Cannot update 1.18 biome container", ex);
            }
        }
    }
}
