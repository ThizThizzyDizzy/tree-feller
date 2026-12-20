package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.particles.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.server.ServerWorld;
public interface SrgFlattenedRegistries{
    void collectBlocks(Map<String, Block> out);
    void collectItems(Map<String, Item> out);
    void collectParticles(Map<String, ParticleType<?>> out);
    void collectSounds(Map<String, SoundEvent> out);
    void collectEnchantments(MinecraftServer server, Map<String, Object> out);
    void collectBiomes(MinecraftServer server, Map<String, Object> out);
    String blockId(Block block);
    String itemId(Item item);
    String particleId(ParticleType<?> type);
    String soundId(SoundEvent sound);
    EntityType<?> entityType(String id);
    String dimensionId(ServerWorld level);
    SoundEvent soundOrCreate(String id);
}
