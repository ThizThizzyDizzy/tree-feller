package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import net.minecraft.item.ItemStack;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import org.spongepowered.common.item.inventory.util.ItemStackUtil;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.api.world.World;
final class SpongeNativeParticles{
    static Consumer<Vector3d> prepare(World world,EffectConfiguration effect){
        EnumParticleTypes type=(EnumParticleTypes)Identifiers.nativeValue(IdentifierType.PARTICLE,effect.particle);
        if(type==null)throw new IllegalArgumentException("Unknown particle: "+effect.particle);
        int[] payload=new int[0];
        if(type==EnumParticleTypes.ITEM_CRACK){
            ItemStack stack=ItemStackUtil.toNative(SpongeMaterials.item(((SpongeItemDefinition)effect.item).material));
            payload=new int[]{Item.func_150891_b(stack.func_77973_b()),stack.func_77960_j()};
        }else if(type==EnumParticleTypes.BLOCK_CRACK||type==EnumParticleTypes.BLOCK_DUST)payload=new int[]{Block.func_176210_f((IBlockState)SpongeMaterials.block(effect.block))};
        final int[] data=payload;
        return position -> {
            boolean dust=type==EnumParticleTypes.REDSTONE;
            SPacketParticles packet=new SPacketParticles(type,false,(float)position.getX(),(float)position.getY(),(float)position.getZ(),dust?Math.max(Float.MIN_NORMAL,effect.r/255):effect.dx,dust?effect.g/255:effect.dy,dust?effect.b/255:effect.dz,dust?1:effect.speed,dust?0:effect.count,data);
            world.getPlayers().forEach(player -> ((EntityPlayerMP)player).field_71135_a.func_147359_a(packet));
        };
    }
}
