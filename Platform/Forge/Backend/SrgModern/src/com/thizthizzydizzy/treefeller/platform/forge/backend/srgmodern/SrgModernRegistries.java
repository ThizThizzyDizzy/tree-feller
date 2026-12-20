package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import java.util.Map;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
public interface SrgModernRegistries{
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
    String dimensionId(ServerLevel level);
    SoundEvent soundOrCreate(String id);
}
