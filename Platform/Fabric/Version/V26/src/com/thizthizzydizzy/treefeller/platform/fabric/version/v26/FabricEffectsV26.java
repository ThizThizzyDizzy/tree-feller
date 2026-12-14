package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.Locale;
import java.util.function.LongConsumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
final class FabricEffectsV26{
    private FabricEffectsV26(){}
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
        String id = FabricMaterialsV26.name(particleName(effect.particle));
        ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.getValue(Identifier.parse(id));
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        ParticleOptions options = buildParticle(type, id, effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        return pos -> level.sendParticles(options, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, count, dx, dy, dz, speed);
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
    @SuppressWarnings("unchecked")
    private static ParticleOptions buildParticle(ParticleType<?> type, String id, EffectConfiguration effect){
        if(type==ParticleTypes.DUST){
            int r = Math.max(0, Math.min(255, (int)effect.r));
            int g = Math.max(0, Math.min(255, (int)effect.g));
            int b = Math.max(0, Math.min(255, (int)effect.b));
            int rgb = (r<<16) | (g<<8) | b;
            return new DustParticleOptions(rgb, effect.size);
        }
        if(type==ParticleTypes.ITEM){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            FabricItemDefinitionV26 itemDef = (FabricItemDefinitionV26)effect.item;
            if(itemDef.material==null)throw new IllegalArgumentException("Particle item material is required");
            return new ItemParticleOption((ParticleType<ItemParticleOption>)type, FabricMaterialsV26.itemType(itemDef.material));
        }
        if(type==ParticleTypes.BLOCK || type==ParticleTypes.FALLING_DUST || type==ParticleTypes.BLOCK_MARKER || type==ParticleTypes.DUST_PILLAR || type==ParticleTypes.BLOCK_CRUMBLE){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            BlockState state = FabricMaterialsV26.block(effect.block);
            return new BlockParticleOption((ParticleType<BlockParticleOption>)type, state);
        }
        if(type instanceof SimpleParticleType)return (SimpleParticleType)type;
        throw new IllegalArgumentException("Unsupported particle payload for "+id);
    }
    private static LongConsumer sound(ServerLevel level, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String id = FabricMaterialsV26.name(effect.sound);
        Identifier key = Identifier.parse(id);
        SoundEvent event = BuiltInRegistries.SOUND_EVENT.getValue(key);
        if(event==null)event = SoundEvent.createVariableRangeEvent(key);
        SoundEvent resolved = event;
        float volume = (float)effect.volume;
        float pitch = (float)effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> level.playSound(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, resolved, SoundSource.BLOCKS, volume, pitch);
    }
    private static LongConsumer explosion(ServerLevel level, EffectConfiguration effect){
        float power = (float)effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> level.explode(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, power, fire, Level.ExplosionInteraction.TNT);
    }
    private static LongConsumer marker(ServerLevel level, EffectConfiguration effect){
        boolean permanent = effect.permanent;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> {
            double x = BlockPos.getX(pos)+0.5+ox;
            double y = BlockPos.getY(pos)+0.5+oy;
            double z = BlockPos.getZ(pos)+0.5+oz;
            ArmorStand stand = new ArmorStand(level, x, y, z);
            stand.setInvisible(true);
            stand.setInvulnerable(true);
            stand.setNoGravity(true);
            CompoundTag nbt = new CompoundTag();
            nbt.putBoolean("Marker", true);
            nbt.putBoolean("Invisible", true);
            nbt.putBoolean("Invulnerable", true);
            nbt.putBoolean("NoGravity", true);
            stand.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), nbt));
            stand.setPos(x, y, z);
            stand.addTag("tree_feller");
            if(effect.tags!=null){
                for(String tag : effect.tags)stand.addTag(tag);
            }
            level.addFreshEntity(stand);
            FabricTestOutputRecorderV26.onMarkerSpawned(level, stand, permanent);
            if(!permanent){
                FabricBackendV26.instance.connector.schedule(1, () -> {
                    if(!stand.isRemoved())stand.discard();
                });
            }
        };
    }
}
