package com.thizthizzydizzy.treefeller.platform.sponge.version.v26;
import java.util.function.Function;
import net.minecraft.core.particles.ItemParticleOption;
import org.spongepowered.api.item.ItemType;
import org.spongepowered.api.registry.RegistryTypes;
/** Item particle payloads use immutable item templates in Minecraft 26. */
public final class SpongeParticleItemV26 implements Function<Object,String>{
    @Override public String apply(Object particle){return RegistryTypes.ITEM_TYPE.get().valueKey((ItemType)(Object)((ItemParticleOption)particle).getItem().item().value()).formatted();}
}
