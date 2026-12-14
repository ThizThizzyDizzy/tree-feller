package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongConsumer;
import net.minecraft.class_1531;
import net.minecraft.class_1799;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2400;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
final class FabricEffectsV1_14{
    private FabricEffectsV1_14(){}
    static LongConsumer prepare(class_3218 world, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(world, effect);
            case SOUND:return sound(world, effect);
            case EXPLOSION:return explosion(world, effect);
            case MARKER:return marker(world, effect);
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(class_3218 world, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        String id = FabricMaterialsV1_14.name(particleName(effect.particle));
        Map<String, class_2396<?>> particles = new LinkedHashMap<>();
        IntermediaryVersions.registries.collectParticles(particles);
        class_2396<?> type = particles.get(id);
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        class_2394 options = buildParticle(type, id, effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        return pos -> IntermediaryVersions.world.sendParticles(world, options,
                BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                count, dx, dy, dz, speed);
    }
    private static String particleName(String value){
        switch(value.toUpperCase(Locale.ROOT)){
            case "REDSTONE":return "dust";
            case "ITEM_CRACK":return "item";
            case "BLOCK_CRACK":return "block";
            case "BLOCK_DUST":return "falling_dust";
            default:return value;
        }
    }
    private static class_2394 buildParticle(class_2396<?> type, String id, EffectConfiguration effect){
        if(id.equals("minecraft:dust")){
            int r = Math.max(0, Math.min(255, (int)effect.r));
            int g = Math.max(0, Math.min(255, (int)effect.g));
            int b = Math.max(0, Math.min(255, (int)effect.b));
            return IntermediaryVersions.world.dustParticle(r, g, b, effect.size);
        }
        if(id.equals("minecraft:item")){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            FabricItemDefinitionV1_14 itemDef = (FabricItemDefinitionV1_14)effect.item;
            if(itemDef.material==null)throw new IllegalArgumentException("Particle item material is required");
            class_1799 stack = FabricMaterialsV1_14.item(itemDef.material);
            return IntermediaryVersions.world.itemParticle(type, stack);
        }
        if(id.equals("minecraft:block") || id.equals("minecraft:falling_dust") || id.equals("minecraft:block_marker")
                || id.equals("minecraft:dust_pillar") || id.equals("minecraft:block_crumble")){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            class_2680 state = FabricMaterialsV1_14.block(effect.block);
            return IntermediaryVersions.world.blockParticle(type, state);
        }
        if(type instanceof class_2400)return (class_2400)type;
        if(type instanceof class_2394)return (class_2394)type;
        throw new IllegalArgumentException("Unsupported particle payload for "+id);
    }
    private static LongConsumer sound(class_3218 world, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        class_3414 sound = IntermediaryVersions.registries.soundOrCreate(effect.sound);
        float volume = effect.volume;
        float pitch = effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> IntermediaryVersions.world.playSound(world,
                BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                sound, volume, pitch);
    }
    private static LongConsumer explosion(class_3218 world, EffectConfiguration effect){
        float power = effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> IntermediaryVersions.world.createExplosion(world,
                BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                power, fire);
    }
    private static LongConsumer marker(class_3218 world, EffectConfiguration effect){
        boolean permanent = effect.permanent;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> {
            double x = BlockPos.getX(pos)+0.5+ox;
            double y = BlockPos.getY(pos)+0.5+oy;
            double z = BlockPos.getZ(pos)+0.5+oz;
            class_1531 stand = new class_1531(world, x, y, z);
            IntermediaryVersions.player.setArmorStandMarker(stand, world, x, y, z);
            stand.method_5780("tree_feller");
            if(effect.tags!=null){
                for(String tag : effect.tags)stand.method_5780(tag);
            }
            world.method_8649(stand);
            FabricTestOutputRecorderV1_14.onMarkerSpawned(world, stand, permanent);
            if(!permanent){
                FabricBackendV1_14.instance.connector.schedule(1, () -> {
                    if(!IntermediaryVersions.player.isEntityRemoved(stand))IntermediaryVersions.player.removeEntity(stand);
                });
            }
        };
    }
}
