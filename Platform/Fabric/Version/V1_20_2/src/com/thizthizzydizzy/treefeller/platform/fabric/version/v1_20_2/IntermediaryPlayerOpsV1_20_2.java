package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_20_2;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import net.minecraft.class_2535;
import net.minecraft.class_3222;
import net.minecraft.class_8609;
public class IntermediaryPlayerOpsV1_20_2 extends IntermediaryPlayerOpsV1_20{
    private static final Field COMMON_CONNECTION = declaredField(class_8609.class, "field_45013");
    private static final Field NETTY_CHANNEL = declaredField(class_2535.class, "field_11651");
    @Override public Channel channel(class_3222 player){
        class_2535 conn = (class_2535)getField(COMMON_CONNECTION, player.field_13987);
        return (Channel)getField(NETTY_CHANNEL, conn);
    }
}
