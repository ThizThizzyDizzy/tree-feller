package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.Item;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.api.Sponge;
import org.spongepowered.common.event.tracking.PhaseContext;
import org.spongepowered.common.event.tracking.phase.plugin.PluginPhase;
import org.spongepowered.common.item.inventory.util.ItemStackUtil;
/** Native 1.12.2 drops; Sponge API 7's digBlockWith is unimplemented. */
final class SpongeNativeDrops{
    static List<IItemConnector> drops(SpongeWorldConnector connector,long position,SpongeItemConnector tool,SpongePlayerConnector player){
        List<IItemConnector> result=new ArrayList<>();Set<UUID> seen=new HashSet<>();
        EventListener<SpawnEntityEvent> capture=event -> {
            for(Entity entity:event.getEntities())if(entity instanceof Item&&seen.add(entity.getUniqueId()))result.add(new SpongeItemConnector(((Item)entity).item().get().createStack()));
            event.setCancelled(true);
        };
        World world=(World)connector.world;
        net.minecraft.util.math.BlockPos pos=new net.minecraft.util.math.BlockPos(BlockPos.getX(position),BlockPos.getY(position),BlockPos.getZ(position));
        IBlockState state=world.func_180495_p(pos);
        ItemStack stack = ItemStackUtil.toNative(tool.stack);
        if(!state.func_185904_a().func_76229_l() && !stack.func_150998_b(state))return result;
        double exhaustion=player.player.get(Keys.EXHAUSTION).orElse(0d);
        Sponge.getEventManager().registerListener(TreeFellerSponge.instance,SpawnEntityEvent.class,capture);
        TreeFellerSponge.internalChanges++;
        try(PhaseContext<?> context=PluginPhase.State.BLOCK_WORKER.createPhaseContext().source(TreeFellerSponge.instance).buildAndSwitch()){
            state.func_177230_c().func_180657_a(world,(EntityPlayer)player.player,pos,state,world.func_175726_f(pos).func_177434_r().get(pos),stack);
        }finally{
            try{player.player.offer(Keys.EXHAUSTION,exhaustion);}
            finally{
                TreeFellerSponge.internalChanges--;
                Sponge.getEventManager().unregisterListeners(capture);
            }
        }
        return result;
    }
}
