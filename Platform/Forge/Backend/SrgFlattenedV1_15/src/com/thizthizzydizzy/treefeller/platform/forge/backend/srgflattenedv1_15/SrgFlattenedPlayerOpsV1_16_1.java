package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened.SrgFlattenedPlayerOpsV1_16;
import java.lang.reflect.Field;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.play.server.SChangeBlockPacket;
import net.minecraft.util.math.BlockPos;
public class SrgFlattenedPlayerOpsV1_16_1 extends SrgFlattenedPlayerOpsV1_16{
    private static final Field BLOCK_CHANGE_STATE = blockChangeStateField();
    private static Field blockChangeStateField(){
        try{
            Field f = SChangeBlockPacket.class.getDeclaredField("field_197686_b");
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    @Override public void sendBlockChange(ServerPlayerEntity player, BlockPos pos, BlockState state){
        SChangeBlockPacket packet = new SChangeBlockPacket(player.func_71121_q(), pos);
        try{BLOCK_CHANGE_STATE.set(packet, state);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
        player.field_71135_a.func_147359_a(packet);
    }
}
