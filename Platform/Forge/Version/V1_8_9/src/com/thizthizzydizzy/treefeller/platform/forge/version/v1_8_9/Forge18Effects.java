package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.Locale;
import java.util.function.LongConsumer;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.WorldServer;
final class Forge18Effects{
    private Forge18Effects(){}
    static LongConsumer prepare(WorldServer world, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(world, effect);
            case SOUND:return sound(world, effect);
            case EXPLOSION:return explosion(world, effect);
            case MARKER:return pos -> {}; // ArmorStand marker entities do not exist in Minecraft 1.7.10.
            default:throw new IllegalArgumentException("Unknown effect type: "+effect.type);
        }
    }
    private static LongConsumer particle(WorldServer world, EffectConfiguration effect){
        if(effect.particle==null)throw new IllegalArgumentException("Particle effect requires a particle type");
        EnumParticleTypes type = resolveParticle(effect.particle);
        int count = effect.count;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        double dx = effect.dx, dy = effect.dy, dz = effect.dz;
        double speed = effect.speed;
        if(type==EnumParticleTypes.REDSTONE){
            double r = Math.max(0.0001, effect.r/255.0);
            double g = effect.g/255.0;
            double b = effect.b/255.0;
            return pos -> world.func_175739_a(type, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, 0, r, g, b, 1.0);
        }
        int[] args;
        if(type==EnumParticleTypes.ITEM_CRACK){
            if(effect.item==null)throw new IllegalArgumentException("Item particle requires an item");
            Forge18Materials.ItemEntry entry = ((Forge18ItemDefinition)effect.item).entry();
            args = new int[]{Item.func_150891_b(entry.item), entry.meta};
        }else if(type==EnumParticleTypes.BLOCK_CRACK || type==EnumParticleTypes.BLOCK_DUST){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            Forge18Materials.BlockEntry entry = Forge18Materials.block(effect.block);
            args = new int[]{Block.func_176210_f(entry.block.func_176203_a(entry.meta))};
        }else{
            args = new int[0];
        }
        return pos -> world.func_175739_a(type, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                count, dx, dy, dz, speed, args);
    }
    private static EnumParticleTypes resolveParticle(String name){
        String raw = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        switch(raw){
            case "dust":
            case "redstone":
            case "reddust":return EnumParticleTypes.REDSTONE;
            case "item":
            case "item_crack":return EnumParticleTypes.ITEM_CRACK;
            case "block":
            case "block_crack":
            case "falling_dust":
            case "block_dust":return EnumParticleTypes.BLOCK_CRACK;
            case "smoke":return EnumParticleTypes.SMOKE_NORMAL;
            case "poof":return EnumParticleTypes.EXPLOSION_NORMAL;
            default:
                for(EnumParticleTypes t : EnumParticleTypes.values()){
                    if(t.func_179346_b().equalsIgnoreCase(raw) || t.name().equalsIgnoreCase(raw))return t;
                }
                return EnumParticleTypes.SMOKE_NORMAL;
        }
    }
    private static LongConsumer sound(WorldServer world, EffectConfiguration effect){
        if(effect.sound==null)throw new IllegalArgumentException("Sound effect requires a sound");
        String soundName = mapSound(effect.sound);
        float volume = effect.volume;
        float pitch = effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.func_72908_a(BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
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
    private static LongConsumer explosion(WorldServer world, EffectConfiguration effect){
        float power = effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.func_72885_a(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                power, fire, true);
    }
}
