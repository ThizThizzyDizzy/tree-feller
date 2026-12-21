package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v26;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangMaterials;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.MojangVersions;
import com.thizthizzydizzy.treefeller.platform.forge.backend.mojang.v1_21_11.MojangPlayerOpsV1_21_11;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
public class MojangPlayerOpsV26 extends MojangPlayerOpsV1_21_11{
    @Override public Set<String> entityTags(Entity entity){return entity.entityTags();}
    @Override public void openControlMenu(ServerPlayer player, Screen screen, SimpleContainer container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        // Keep the client in its current screen until the open packet replaces it.
        if(player.containerMenu instanceof ControlMenuV26)player.doCloseContainer();
        player.openMenu(new SimpleMenuProvider((syncId, inv, p) -> new ControlMenuV26(syncId, inv, container, screen, onClick, onClose), Component.literal(screen.title)));
    }
    @Override protected void observeParticle(ClientboundLevelParticlesPacket packet, PacketSink sink){
        ParticleOptions particle = packet.getParticle();
        String description = MojangVersions.registries.particleId(particle.getType());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(particle instanceof DustParticleOptions){
            DustParticleOptions dust = (DustParticleOptions)particle;
            Vector3f color = dust.getColor();
            r = color.x(); g = color.y(); b = color.z(); size = dust.getScale();
        }else if(particle instanceof ItemParticleOption){
            ItemParticleOption item = (ItemParticleOption)particle;
            description += " "+MojangMaterials.name(item.getItem().item().value());
        }else if(particle instanceof BlockParticleOption){
            BlockParticleOption block = (BlockParticleOption)particle;
            description += " "+block.getState();
        }
        sink.particle(new ParticleObservation(packet.getX(), packet.getY(), packet.getZ(),
                packet.getXDist(), packet.getYDist(), packet.getZDist(), packet.getMaxSpeed(), packet.getCount(),
                description, r, g, b, size));
    }
    private static final class ControlMenuV26 extends ChestMenu{
        private final Screen screen;
        private final BiConsumer<Integer, Screen.Click> onClick;
        private final Runnable onClose;
        ControlMenuV26(int syncId, Inventory inv, SimpleContainer container, Screen screen, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
            super(menuType(screen.size), syncId, inv, container, screen.size/9);
            this.screen = screen;
            this.onClick = onClick;
            this.onClose = onClose;
        }
        @Override public void clicked(int slotId, int button, ContainerInput inputType, Player player){
            if(slotId>=0 && slotId<screen.size && (inputType==ContainerInput.PICKUP||inputType==ContainerInput.QUICK_MOVE) && (button==0||button==1)){
                onClick.accept(slotId, Screen.Click.of(button==1, inputType==ContainerInput.QUICK_MOVE));
            }
        }
        @Override public ItemStack quickMoveStack(Player player, int index){return ItemStack.EMPTY;}
        @Override public void removed(Player player){
            super.removed(player);
            onClose.run();
        }
    }
}
