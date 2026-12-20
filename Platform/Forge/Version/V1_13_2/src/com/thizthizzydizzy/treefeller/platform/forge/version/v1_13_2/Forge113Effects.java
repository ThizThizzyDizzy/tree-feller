package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongConsumer;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.init.Particles;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.world.WorldServer;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.block.state.IBlockState;
final class Forge113Effects{
    private Forge113Effects(){}
    static LongConsumer prepare(WorldServer level, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(level, effect);
            case SOUND:return sound(level, effect);
            case EXPLOSION:return explosion(level, effect);
            case MARKER:return marker(level, effect);
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(WorldServer level, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        String id = Forge113Materials.name(particleName(effect.particle));
        Map<String, ParticleType<?>> particles = new LinkedHashMap<>();
        Forge113Ops.collectParticles(particles);
        ParticleType<?> type = particles.get(id);
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        IParticleData options = buildParticle(type, id, effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        return pos -> Forge113Ops.sendParticles(level, options, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, count, dx, dy, dz, speed);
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
        if(type==Particles.field_197619_l){
            int r = Math.max(0, Math.min(255, (int)effect.r));
            int g = Math.max(0, Math.min(255, (int)effect.g));
            int b = Math.max(0, Math.min(255, (int)effect.b));
            return Forge113Ops.dustParticle(r, g, b, effect.size);
        }
        if(type==Particles.field_197591_B){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            Forge113ItemDefinition itemDef = (Forge113ItemDefinition)effect.item;
            if(itemDef.material==null)throw new IllegalArgumentException("Particle item material is required");
            return Forge113Ops.itemParticle(type, Forge113Materials.item(itemDef.material));
        }
        if(id.equals("minecraft:block") || id.equals("minecraft:falling_dust") || id.equals("minecraft:block_marker") || id.equals("minecraft:dust_pillar") || id.equals("minecraft:block_crumble")){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            IBlockState state = Forge113Materials.block(effect.block);
            return Forge113Ops.blockParticle(type, state);
        }
        if(type instanceof BasicParticleType)return (BasicParticleType)type;
        throw new IllegalArgumentException("Unsupported particle payload for "+id);
    }
    private static LongConsumer sound(WorldServer level, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String id = Forge113Materials.name(effect.sound);
        SoundEvent resolved = Forge113Ops.soundOrCreate(id);
        float volume = (float)effect.volume;
        float pitch = (float)effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> Forge113Ops.playSound(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, resolved, volume, pitch);
    }
    private static LongConsumer explosion(WorldServer level, EffectConfiguration effect){
        float power = (float)effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> Forge113Ops.createExplosion(level, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, power, fire);
    }
    private static LongConsumer marker(WorldServer level, EffectConfiguration effect){
        boolean permanent = effect.permanent;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> {
            double x = BlockPos.getX(pos)+0.5+ox;
            double y = BlockPos.getY(pos)+0.5+oy;
            double z = BlockPos.getZ(pos)+0.5+oz;
            EntityArmorStand stand = new EntityArmorStand(level, x, y, z);
            Forge113Ops.setArmorStandMarker(stand, level, x, y, z);
            stand.func_184211_a("tree_feller");
            if(effect.tags!=null){
                for(String tag : effect.tags)stand.func_184211_a(tag);
            }
            level.func_72838_d(stand);
            Forge113TestOutputRecorder.onMarkerSpawned(level, stand, permanent);
            if(!permanent){
                Forge113Backend.instance.connector.schedule(1, () -> {
                    if(!Forge113Ops.isEntityRemoved(stand))stand.func_70106_y();
                });
            }
        };
    }
}
