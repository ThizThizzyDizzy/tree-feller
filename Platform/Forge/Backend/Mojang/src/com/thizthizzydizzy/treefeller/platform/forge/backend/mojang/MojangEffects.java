package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongConsumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
final class MojangEffects{
    private MojangEffects(){}
    static LongConsumer prepare(ServerLevel level, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(level, effect);
            case SOUND:return sound(level, effect);
            case EXPLOSION:return explosion(level, effect);
            case MARKER:return marker(level, effect);
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(ServerLevel level, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        String id = MojangMaterials.name(particleName(effect.particle));
        Map<String, ParticleType<?>> particles = new LinkedHashMap<>();
        MojangVersions.registries.collectParticles(particles);
        ParticleType<?> type = particles.get(id);
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        ParticleOptions options = buildParticle(type, id, effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        return pos -> MojangVersions.world.sendParticles(level, options, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, count, dx, dy, dz, speed);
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
    private static ParticleOptions buildParticle(ParticleType<?> type, String id, EffectConfiguration effect){
        if(type==ParticleTypes.DUST){
            int r = Math.max(0, Math.min(255, (int)effect.r));
            int g = Math.max(0, Math.min(255, (int)effect.g));
            int b = Math.max(0, Math.min(255, (int)effect.b));
            return MojangVersions.world.dustParticle(r, g, b, effect.size);
        }
        if(type==ParticleTypes.ITEM){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            MojangItemDefinition itemDef = (MojangItemDefinition)effect.item;
            if(itemDef.material==null)throw new IllegalArgumentException("Particle item material is required");
            return MojangVersions.world.itemParticle(type, MojangMaterials.item(itemDef.material));
        }
        if(id.equals("minecraft:block") || id.equals("minecraft:falling_dust") || id.equals("minecraft:block_marker") || id.equals("minecraft:dust_pillar") || id.equals("minecraft:block_crumble")){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            BlockState state = MojangMaterials.block(effect.block);
            return MojangVersions.world.blockParticle(type, state);
        }
        if(type instanceof SimpleParticleType)return (SimpleParticleType)type;
        throw new IllegalArgumentException("Unsupported particle payload for "+id);
    }
    private static LongConsumer sound(ServerLevel level, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String id = MojangMaterials.name(effect.sound);
        SoundEvent resolved = MojangVersions.registries.soundOrCreate(id);
        float volume = (float)effect.volume;
        float pitch = (float)effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> MojangVersions.world.playSound(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, resolved, volume, pitch);
    }
    private static LongConsumer explosion(ServerLevel level, EffectConfiguration effect){
        float power = (float)effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> MojangVersions.world.createExplosion(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, power, fire);
    }
    private static LongConsumer marker(ServerLevel level, EffectConfiguration effect){
        boolean permanent = effect.permanent;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> {
            double x = BlockPos.getX(pos)+0.5+ox;
            double y = BlockPos.getY(pos)+0.5+oy;
            double z = BlockPos.getZ(pos)+0.5+oz;
            ArmorStand stand = new ArmorStand(level, x, y, z);
            MojangVersions.player.setArmorStandMarker(stand, level, x, y, z);
            stand.addTag("tree_feller");
            if(effect.tags!=null){
                for(String tag : effect.tags)stand.addTag(tag);
            }
            level.addFreshEntity(stand);
            MojangTestOutputRecorder.onMarkerSpawned(level, stand, permanent);
            if(!permanent){
                MojangBackend.instance.connector.schedule(1, () -> {
                    if(!stand.isRemoved())stand.discard();
                });
            }
        };
    }
}
