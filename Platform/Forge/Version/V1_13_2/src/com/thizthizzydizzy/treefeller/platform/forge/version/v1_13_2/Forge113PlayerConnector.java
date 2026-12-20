package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumHand;
import net.minecraft.item.ItemStack;
import net.minecraft.block.state.IBlockState;
public class Forge113PlayerConnector implements IPlayerConnector{
    final EntityPlayerMP player;
    ItemStack breakingTool;
    public Forge113PlayerConnector(EntityPlayerMP player){this.player = player;}
    @Override public FallVector position(){
        return new FallVector(Forge113Ops.entityX(player), Forge113Ops.entityY(player), Forge113Ops.entityZ(player));
    }
    @Override public int inventorySize(){return player.field_71071_by.func_70302_i_();}
    @Override public IItemConnector inventoryItem(int slot){
        return new Forge113ItemConnector(player.field_71071_by.func_70301_a(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? ItemStack.field_190927_a : ((Forge113ItemConnector)item).stack;
        player.field_71071_by.func_70299_a(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        ItemStack stack = item==null ? ItemStack.field_190927_a : ((Forge113ItemConnector)item).stack;
        player.func_184611_a(EnumHand.MAIN_HAND, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack copy = ((Forge113ItemConnector)item).stack.func_77946_l();
        if(!player.field_71071_by.func_70441_a(copy) && !copy.func_190926_b()){
            overflow.add(new Forge113ItemConnector(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.func_71024_bL().func_75114_a(food);}
    @Override public void setSaturationLevel(float saturation){Forge113Ops.setSaturation(player, saturation);}
    @Override public float getExhaustion(){return Forge113Ops.getExhaustion(player);}
    @Override public void setExhaustion(float exhaustion){Forge113Ops.setExhaustion(player, exhaustion);}
    @Override public void setHealth(float health){player.func_70606_j(health);}
    @Override public float getMaxHealth(){return player.func_110138_aP();}
    @Override public void damage(float damage){
        Forge113Ops.damageEntity(Forge113Ops.playerWorld(player), player, damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = Forge113Ops.isOperator(Forge113Backend.instance.server, player);
        return ForgePermissions.hasPermission(Forge113Ops.entityUuid(player), op, permission);
    }
    @Override public float getFoodLevel(){return player.func_71024_bL().func_75116_a();}
    @Override public float getSaturationLevel(){return player.func_71024_bL().func_75115_e();}
    @Override public float getHealth(){return player.func_110143_aJ();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(Forge113Ops.gameMode(player).func_77149_b().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return Forge113Ops.isSneaking(player);}
    @Override public IItemConnector getTool(){
        return new Forge113ItemConnector(breakingTool!=null ? breakingTool.func_77946_l() : player.func_184614_ca());
    }
    @Override public void sendMessage(String message){Forge113Ops.sendMessage(player, message, false);}
    @Override public void sendActionbar(String message){Forge113Ops.sendMessage(player, message, true);}
    @Override public String getPlayerName(){return player.func_145748_c_().getString();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((Forge113WorldConnector)world).level!=Forge113Ops.playerWorld(player))return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        IBlockState state = Forge113Materials.block(name);
        Forge113Ops.sendBlockChange(player, new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        Forge113WorldConnector connector = (Forge113WorldConnector)world;
        if(connector.level!=Forge113Ops.playerWorld(player))return;
        net.minecraft.util.math.BlockPos point = new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        Forge113Ops.sendBlockChange(player, point, connector.level.func_180495_p(point));
    }
}
