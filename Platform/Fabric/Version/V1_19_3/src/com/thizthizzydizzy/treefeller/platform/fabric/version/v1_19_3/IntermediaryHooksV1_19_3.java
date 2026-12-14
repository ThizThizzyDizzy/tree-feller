package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19_3;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_19.IntermediaryHooksV1_19;
import java.util.function.BiPredicate;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.class_3222;
public class IntermediaryHooksV1_19_3 extends IntermediaryHooksV1_19{
    @Override public void registerChat(BiPredicate<class_3222, String> allowChat){
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) ->
                allowChat.test(sender, message.method_44862()));
    }
}
