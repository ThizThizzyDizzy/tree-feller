package com.thizthizzydizzy.treefeller.platform.forge.version.v1_12_2;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.Locale;
import java.util.function.LongConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.WorldServer;
final class Forge112Effects{
    private Forge112Effects(){}
    static LongConsumer prepare(WorldServer world, EffectConfiguration effect){
        if(effect.type==null)throw new IllegalArgumentException("Effect type is required");
        switch(effect.type){
            case PARTICLE:return particle(world, effect);
            case SOUND:return sound(world, effect);
            case EXPLOSION:return explosion(world, effect);
            case MARKER:return marker(world, effect);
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
            Forge112Materials.ItemEntry entry = ((Forge112ItemDefinition)effect.item).entry();
            args = new int[]{Item.func_150891_b(entry.item), entry.meta};
        }else if(type==EnumParticleTypes.BLOCK_CRACK || type==EnumParticleTypes.BLOCK_DUST){
            if(effect.block==null)throw new IllegalArgumentException("Block particle requires a block");
            Forge112Materials.BlockEntry entry = Forge112Materials.block(effect.block);
            IBlockState state = entry.block.func_176203_a(entry.meta);
            args = new int[]{Block.func_176210_f(state)};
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
        ResourceLocation id = new ResourceLocation(Forge112Materials.qualify(effect.sound));
        SoundEvent sound = SoundEvent.field_187505_a.func_82594_a(id);
        if(sound==null && id.toString().contains(".note_block.")){
            sound = SoundEvent.field_187505_a.func_82594_a(new ResourceLocation(id.toString().replace(".note_block.", ".note.")));
        }
        if(sound==null)sound = new SoundEvent(id);
        SoundEvent target = sound;
        float volume = effect.volume;
        float pitch = effect.pitch;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.func_184148_a(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz,
                target, SoundCategory.BLOCKS, volume, pitch);
    }
    private static LongConsumer explosion(WorldServer world, EffectConfiguration effect){
        float power = effect.power;
        boolean fire = effect.fire;
        double ox = effect.x, oy = effect.y, oz = effect.z;
        return pos -> world.func_72885_a(null, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz, power, fire, true);
    }
    private static LongConsumer marker(WorldServer world, EffectConfiguration effect){
        double ox = effect.x, oy = effect.y, oz = effect.z;
        boolean permanent = effect.permanent;
        String[] tags = effect.tags==null ? new String[0] : effect.tags;
        return pos -> {
            EntityArmorStand stand = new EntityArmorStand(world, BlockPos.getX(pos)+0.5+ox, BlockPos.getY(pos)+0.5+oy, BlockPos.getZ(pos)+0.5+oz);
            stand.func_82142_c(true);
            stand.func_184224_h(true);
            stand.func_189654_d(true);
            NBTTagCompound nbt = new NBTTagCompound();
            stand.func_189511_e(nbt);
            nbt.func_74757_a("Marker", true);
            nbt.func_74757_a("Invisible", true);
            nbt.func_74757_a("Invulnerable", true);
            nbt.func_74757_a("NoGravity", true);
            stand.func_70020_e(nbt);
            stand.func_184211_a("tree_feller");
            for(String tag : tags)stand.func_184211_a(tag);
            world.func_72838_d(stand);
            Forge112TestOutputRecorder.recordMarker(world, stand, permanent);
            if(!permanent){
                Forge112Backend.instance.connector.schedule(1, () -> {
                    if(!stand.field_70128_L)stand.func_70106_y();
                });
            }
        };
    }
}
