package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodernv1_19;
import com.mojang.math.Vector3f;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernPlayerOpsV1_20_2;
import com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern.SrgModernVersions;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
public class SrgModernPlayerOpsV1_19 extends SrgModernPlayerOpsV1_20_2{
    private static final Field CONN_1_19 = field(ServerGamePacketListenerImpl.class, "f_9742_");
    @Override protected Connection connection(ServerPlayer player) throws IllegalAccessException{
        return (Connection)CONN_1_19.get(player.f_8906_);
    }
    @Override public ServerLevel playerWorld(ServerPlayer player){
        return (ServerLevel)entityLevel(player);
    }
    @Override public void sendBlockChange(ServerPlayer player, BlockPos pos, BlockState state){
        player.f_8906_.m_9829_(new ClientboundBlockUpdatePacket(pos, state));
    }
    @Override public void damageEntity(ServerLevel level, LivingEntity target, float damage){
        target.m_6469_(DamageSource.f_19318_, damage);
    }
    @Override public void damageFalling(ServerLevel level, Entity source, LivingEntity target, float damage){
        target.m_6469_(DamageSource.f_19322_, damage);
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
            String soundName = SrgModernVersions.registries.soundId(packet.m_133455_());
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
            Vector3f color = dust.m_175812_();
            r = color.m_122239_(); g = color.m_122260_(); b = color.m_122269_(); size = dust.m_175813_();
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
