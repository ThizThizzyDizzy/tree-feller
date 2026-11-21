package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import java.util.Arrays;
import java.util.function.Consumer;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.function.LongConsumer;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.effect.sound.SoundType;
import org.spongepowered.api.effect.sound.SoundCategories;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.world.World;
import org.spongepowered.api.world.explosion.Explosion;
final class SpongeEffects{
    static LongConsumer prepare(World world,EffectConfiguration e){
        switch(e.type){
            case SOUND:
                SoundType sound=Sponge.getRegistry().getType(SoundType.class,e.sound.replace("block.note_block.","block.note.")).orElseThrow(() -> new IllegalArgumentException("Unknown sound: "+e.sound));
                return pos -> world.playSound(sound,SoundCategories.BLOCK,location(pos,e),e.volume,e.pitch);
            case PARTICLE:
                Consumer<Vector3d> playback=SpongeNativeParticles.prepare(world,e);
                return pos -> playback.accept(location(pos,e));
            case EXPLOSION:
                return pos -> world.triggerExplosion(Explosion.builder().location(world.getLocation(location(pos,e))).radius(e.power).canCauseFire(e.fire).shouldBreakBlocks(true).shouldDamageEntities(true).build());
            case MARKER:
                return pos -> {Entity marker=world.createEntity(EntityTypes.ARMOR_STAND,location(pos,e));
                    marker.offer(Keys.INVISIBLE,true);marker.offer(Keys.INVULNERABLE,true);marker.offer(Keys.HAS_GRAVITY,false);marker.offer(Keys.ARMOR_STAND_MARKER,true);
                    marker.addTag("tree_feller");Arrays.asList(e.tags).forEach(marker::addTag);world.spawnEntity(marker);
                    if(!e.permanent)TreeFellerCore.connector.schedule(1,marker::remove);
                };
            default:throw new IllegalArgumentException("Unknown effect: "+e.type);
        }
    }
    private static Vector3d location(long pos,EffectConfiguration e){return new Vector3d(BlockPos.getX(pos)+.5+e.x,BlockPos.getY(pos)+.5+e.y,BlockPos.getZ(pos)+.5+e.z);}
}
