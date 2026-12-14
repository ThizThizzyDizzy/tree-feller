package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_2396;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.server.MinecraftServer;
public interface IntermediaryRegistries{
    class_2960 id(String value);
    void collectBlocks(Map<String, class_2248> out);
    void collectItems(Map<String, class_1792> out);
    void collectParticles(Map<String, class_2396<?>> out);
    void collectSounds(Map<String, class_3414> out);
    void collectEnchantments(MinecraftServer server, Map<String, Object> out);
    void collectBiomes(MinecraftServer server, Map<String, Object> out);
    String blockId(class_2248 block);
    String itemId(class_1792 item);
    String particleId(class_2396<?> type);
    String soundId(class_3414 sound);
    class_1299<?> entityType(String id);
    String dimensionId(class_3218 world);
    class_3414 soundOrCreate(String id);
}
