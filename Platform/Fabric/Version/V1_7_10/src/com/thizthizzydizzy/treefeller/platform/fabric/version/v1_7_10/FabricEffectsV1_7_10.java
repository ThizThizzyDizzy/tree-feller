package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.Locale;
import java.util.function.LongConsumer;
import net.minecraft.class_1069;
import net.minecraft.class_197;
import net.minecraft.class_795;
final class FabricEffectsV1_7_10{
    private FabricEffectsV1_7_10(){}
    static LongConsumer prepare(class_795 world, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(world, effect);
            case SOUND:return sound(world, effect);
            case EXPLOSION:return explosion(world, effect);
            case MARKER:return pos -> {}; // ArmorStand marker entities do not exist in Minecraft 1.7.10.
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(class_795 world, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        String particleName = mapParticle(effect);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        boolean dust = particleName.equals("reddust");
        double pdx = dust ? Math.max(0.0001, effect.r/255.0) : dx;
        double pdy = dust ? effect.g/255.0 : dy;
        double pdz = dust ? effect.b/255.0 : dz;
        double pspeed = dust ? 1.0 : speed;
        int pcount = dust ? 0 : count;
        return pos -> world.method_8132(particleName, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                pcount, pdx, pdy, pdz, pspeed);
    }
    private static String mapParticle(EffectConfiguration effect){
        String raw = effect.particle.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        switch(raw){
            case "dust":
            case "redstone":return "reddust";
            case "item":
            case "item_crack":{
                if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
                FabricItemDefinitionV1_7_10 def = (FabricItemDefinitionV1_7_10)effect.item;
                FabricMaterialsV1_7_10.ItemEntry entry = def.entry();
                int id = class_1069.field_6973.method_7330(entry.item);
                return "iconcrack_"+id+"_"+entry.meta;
            }
            case "block":
            case "block_crack":
            case "falling_dust":
            case "block_dust":{
                if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
                FabricMaterialsV1_7_10.BlockEntry entry = FabricMaterialsV1_7_10.block(effect.block);
                int id = class_197.field_7260.method_7330(entry.block);
                return "blockcrack_"+id+"_"+entry.meta;
            }
            default:return raw;
        }
    }
    private static LongConsumer sound(class_795 world, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String soundName = mapSound(effect.sound);
        float volume = effect.volume;
        float pitch = effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.method_3596(BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                soundName, volume, pitch);
    }
    static String mapSound(String raw){
        String key = raw.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        switch(key){
            case "block.note_block.pling":return "note.pling";
            case "block.note_block.harp":return "note.harp";
            case "block.note_block.bass":return "note.bass";
            case "block.note_block.snare":return "note.snare";
            case "block.note_block.hat":return "note.hat";
            case "block.note_block.basedrum":return "note.bd";
            case "entity.experience_orb.pickup":return "random.orb";
            case "entity.player.levelup":return "random.levelup";
            case "entity.generic.explode":return "random.explode";
            case "block.wood.break":return "dig.wood";
            case "block.grass.break":return "dig.grass";
            case "block.stone.break":return "dig.stone";
            case "block.gravel.break":return "dig.gravel";
            case "block.sand.break":return "dig.sand";
            default:return key;
        }
    }
    static String canonicalSound(String legacy){
        if(legacy==null)return "";
        String key = legacy.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        switch(key){
            case "note.pling":return "minecraft:block.note_block.pling";
            case "note.harp":return "minecraft:block.note_block.harp";
            case "note.bass":return "minecraft:block.note_block.bass";
            case "note.snare":return "minecraft:block.note_block.snare";
            case "note.hat":return "minecraft:block.note_block.hat";
            case "note.bd":return "minecraft:block.note_block.basedrum";
            case "random.orb":return "minecraft:entity.experience_orb.pickup";
            case "random.levelup":return "minecraft:entity.player.levelup";
            case "random.explode":return "minecraft:entity.generic.explode";
            case "dig.wood":return "minecraft:block.wood.break";
            case "dig.grass":return "minecraft:block.grass.break";
            case "dig.stone":return "minecraft:block.stone.break";
            case "dig.gravel":return "minecraft:block.gravel.break";
            case "dig.sand":return "minecraft:block.sand.break";
            default:return legacy.contains(":") ? legacy : "minecraft:"+legacy;
        }
    }
    private static LongConsumer explosion(class_795 world, EffectConfiguration effect){
        float power = effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.method_3630(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                power, fire, true);
    }
}
