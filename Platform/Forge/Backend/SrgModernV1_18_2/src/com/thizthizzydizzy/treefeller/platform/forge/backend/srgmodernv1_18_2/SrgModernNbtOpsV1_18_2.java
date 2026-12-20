package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_18_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernNbtOpsV1_20_2;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
public class SrgModernNbtOpsV1_18_2 extends SrgModernNbtOpsV1_20_2{
    @Override protected Component literal(String text){return new TextComponent(text);}
}
