package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongConsumer;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.block.BlockState;
final class SrgFlattenedEffects{
    private SrgFlattenedEffects(){}
    static LongConsumer prepare(ServerWorld level, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(level, effect);
            case SOUND:return sound(level, effect);
            case EXPLOSION:return explosion(level, effect);
            case MARKER:return marker(level, effect);
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(ServerWorld level, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        String id = SrgFlattenedMaterials.name(particleName(effect.particle));
        Map<String, ParticleType<?>> particles = new LinkedHashMap<>();
        SrgFlattenedVersions.registries.collectParticles(particles);
        ParticleType<?> type = particles.get(id);
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        IParticleData options = buildParticle(type, id, effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        return pos -> SrgFlattenedVersions.world.sendParticles(level, options, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, count, dx, dy, dz, speed);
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
    private static IParticleData buildParticle(ParticleType<?> type, String id, EffectConfiguration effect){
        if(type==ParticleTypes.field_197619_l){
            int r = Math.max(0, Math.min(255, (int)effect.r));
            int g = Math.max(0, Math.min(255, (int)effect.g));
            int b = Math.max(0, Math.min(255, (int)effect.b));
            return SrgFlattenedVersions.world.dustParticle(r, g, b, effect.size);
        }
        if(type==ParticleTypes.field_197591_B){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            SrgFlattenedItemDefinition itemDef = (SrgFlattenedItemDefinition)effect.item;
            if(itemDef.material==null)throw new IllegalArgumentException("Particle item material is required");
            return SrgFlattenedVersions.world.itemParticle(type, SrgFlattenedMaterials.item(itemDef.material));
        }
        if(id.equals("minecraft:block") || id.equals("minecraft:falling_dust") || id.equals("minecraft:block_marker") || id.equals("minecraft:dust_pillar") || id.equals("minecraft:block_crumble")){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            BlockState state = SrgFlattenedMaterials.block(effect.block);
            return SrgFlattenedVersions.world.blockParticle(type, state);
        }
        if(type instanceof BasicParticleType)return (BasicParticleType)type;
        throw new IllegalArgumentException("Unsupported particle payload for "+id);
    }
    private static LongConsumer sound(ServerWorld level, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String id = SrgFlattenedMaterials.name(effect.sound);
        SoundEvent resolved = SrgFlattenedVersions.registries.soundOrCreate(id);
        float volume = (float)effect.volume;
        float pitch = (float)effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> SrgFlattenedVersions.world.playSound(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, resolved, volume, pitch);
    }
    private static LongConsumer explosion(ServerWorld level, EffectConfiguration effect){
        float power = (float)effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> SrgFlattenedVersions.world.createExplosion(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, power, fire);
    }
    private static LongConsumer marker(ServerWorld level, EffectConfiguration effect){
        boolean permanent = effect.permanent;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> {
            double x = BlockPos.getX(pos)+0.5+ox;
            double y = BlockPos.getY(pos)+0.5+oy;
            double z = BlockPos.getZ(pos)+0.5+oz;
            ArmorStandEntity stand = new ArmorStandEntity(level, x, y, z);
            SrgFlattenedVersions.player.setArmorStandMarker(stand, level, x, y, z);
            stand.func_184211_a("tree_feller");
            if(effect.tags!=null){
                for(String tag : effect.tags)stand.func_184211_a(tag);
            }
            level.func_217376_c(stand);
            SrgFlattenedTestOutputRecorder.onMarkerSpawned(level, stand, permanent);
            if(!permanent){
                SrgFlattenedBackend.instance.connector.schedule(1, () -> {
                    if(!SrgFlattenedVersions.player.isEntityRemoved(stand))stand.func_70106_y();
                });
            }
        };
    }
}
