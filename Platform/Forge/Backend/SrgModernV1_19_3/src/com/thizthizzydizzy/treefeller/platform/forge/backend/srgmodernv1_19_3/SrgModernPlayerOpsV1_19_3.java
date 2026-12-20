package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19_3;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernVersions;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19.SrgModernPlayerOpsV1_19;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Fallable;
import org.joml.Vector3f;
public class SrgModernPlayerOpsV1_19_3 extends SrgModernPlayerOpsV1_19{
    // Fallable delegates to the entity-aware damage factory introduced in 1.19.3.
    private static final Fallable FALLING_BLOCK = new Fallable(){};
    @Override public void damageFalling(ServerLevel level, Entity source, LivingEntity target, float damage){
        target.m_6469_(FALLING_BLOCK.m_252932_(source), damage);
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof ClientboundSystemChatPacket){
            ClientboundSystemChatPacket packet = (ClientboundSystemChatPacket)value;
            sink.message(new MessageObservation(packet.f_240374_(), packet.f_237849_().getString()));
            return;
        }
        if(value instanceof ClientboundSetActionBarTextPacket){
            ClientboundSetActionBarTextPacket packet = (ClientboundSetActionBarTextPacket)value;
            sink.message(new MessageObservation(true, packet.m_179210_().getString()));
            return;
        }
        if(value instanceof ClientboundSoundPacket){
            ClientboundSoundPacket packet = (ClientboundSoundPacket)value;
            String soundName = SrgModernVersions.registries.soundId(packet.m_263229_().m_203334_());
            if(soundName.isEmpty())soundName = soundKeyFallback(packet);
            sink.sound(new SoundObservation(packet.m_133459_(), packet.m_133460_(), packet.m_133461_(), packet.m_133462_(), packet.m_133463_(), soundName, packet.m_133458_().name()));
            return;
        }
        if(value instanceof ClientboundLevelParticlesPacket){
            observeParticle((ClientboundLevelParticlesPacket)value, sink);
            return;
        }
        if(value instanceof ClientboundExplodePacket){
            observeExplosion((ClientboundExplodePacket)value, sink);
        }
    }
    @Override protected void observeParticle(ClientboundLevelParticlesPacket packet, PacketSink sink){
        ParticleOptions particle = packet.m_132322_();
        String description = SrgModernVersions.registries.particleId(particle.m_6012_());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(particle instanceof DustParticleOptions){
            DustParticleOptions dust = (DustParticleOptions)particle;
            Vector3f color = dust.m_252837_();
            r = color.x(); g = color.y(); b = color.z(); size = dust.m_175813_();
        }else if(particle instanceof ItemParticleOption){
            ItemParticleOption item = (ItemParticleOption)particle;
            description += " "+SrgModernMaterials.name(item.m_123718_().m_41720_());
        }else if(particle instanceof BlockParticleOption){
            BlockParticleOption block = (BlockParticleOption)particle;
            description += " "+block.m_123642_();
        }
        sink.particle(new ParticleObservation(packet.m_132314_(), packet.m_132315_(), packet.m_132316_(),
                packet.m_132317_(), packet.m_132318_(), packet.m_132319_(), packet.m_132320_(), packet.m_132321_(),
                description, r, g, b, size));
    }
}
