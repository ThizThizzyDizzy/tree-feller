package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import net.kyori.adventure.sound.Sound;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.api.registry.RegistryTypes;
import org.spongepowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.function.LongConsumer;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.effect.particle.ParticleEffect;
import org.spongepowered.api.effect.particle.ParticleOptions;
import org.spongepowered.api.effect.particle.ParticleType;
import org.spongepowered.api.effect.sound.SoundType;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.util.Color;
import org.spongepowered.api.world.server.ServerWorld;
final class SpongeEffects{
    static LongConsumer prepare(ServerWorld world,EffectConfiguration e){
        switch(e.type){
            case SOUND:
                SoundType sound=RegistryTypes.SOUND_TYPE.get().value(ResourceKey.resolve(e.sound));
                return pos -> world.playSound(Sound.sound(sound,Sound.Source.BLOCK,e.volume,e.pitch),location(pos,e).x(),location(pos,e).y(),location(pos,e).z());
            case PARTICLE:
                ParticleType type=RegistryTypes.PARTICLE_TYPE.get().value(ResourceKey.resolve(SpongeMaterials.name(particleName(e.particle))));
                ParticleEffect.Builder builder=ParticleEffect.builder().type(type).quantity(Math.max(1,e.count)).offset(new Vector3d(e.dx,e.dy,e.dz));
                if(e.block!=null)builder.option(ParticleOptions.BLOCK_STATE,SpongeMaterials.block(e.block));
                if(e.item!=null){
                    SpongeItemDefinition item=(SpongeItemDefinition)e.item;
                    if(item.material==null)throw new IllegalArgumentException("Particle item material is required");
                    SpongeItemConnector payload=new SpongeItemConnector(SpongeMaterials.item(item.material));
                    if(payload.stack.isEmpty())throw new IllegalArgumentException("Particle item must not be empty");
                    payload=(SpongeItemConnector)payload.convert(item);
                    builder.option(ParticleOptions.ITEM_STACK_SNAPSHOT,SpongeVersions.inventory.snapshot(payload.stack));
                }
                if(type.defaultOption(ParticleOptions.COLOR).isPresent())builder.option(ParticleOptions.COLOR,Color.ofRgb((int)e.r,(int)e.g,(int)e.b));
                if(type.defaultOption(ParticleOptions.SCALE).isPresent())builder.option(ParticleOptions.SCALE,(double)e.size);
                ParticleEffect effect=builder.build();BiConsumer<ServerWorld,Vector3d> playback=SpongeParticlePlayback.prepare(effect,e.count,e.speed);return pos -> playback.accept(world,location(pos,e));
            case EXPLOSION:
                return pos -> world.triggerExplosion(SpongeVersions.explosions.create(world.location(location(pos,e)),e.power,e.fire));
            case MARKER:
                return pos -> {Entity marker=world.createEntity(EntityTypes.ARMOR_STAND.get(),location(pos,e));
                    marker.offer(Keys.IS_INVISIBLE,true);marker.offer(Keys.INVULNERABLE,true);marker.offer(Keys.IS_GRAVITY_AFFECTED,false);marker.offer(Keys.HAS_MARKER,true);
                    Set<String> tags=new HashSet<>(Arrays.asList(e.tags));tags.add("tree_feller");marker.offer(Keys.SCOREBOARD_TAGS,tags);world.spawnEntity(marker);
                    if(!e.permanent)TreeFellerCore.connector.schedule(1,marker::remove);
                };
            default:throw new IllegalArgumentException("Unknown effect: "+e.type);
        }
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
    private static Vector3d location(long pos,EffectConfiguration e){return new Vector3d(BlockPos.getX(pos)+.5+e.x,BlockPos.getY(pos)+.5+e.y,BlockPos.getZ(pos)+.5+e.z);}
}
