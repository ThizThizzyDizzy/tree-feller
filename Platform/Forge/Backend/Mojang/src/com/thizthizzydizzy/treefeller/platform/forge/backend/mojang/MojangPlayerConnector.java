package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
public class MojangPlayerConnector implements IPlayerConnector{
    final ServerPlayer player;
    ItemStack breakingTool;
    public MojangPlayerConnector(ServerPlayer player){this.player = player;}
    @Override public FallVector position(){
        return new FallVector(player.getX(), player.getY(), player.getZ());
    }
    @Override public int inventorySize(){return player.getInventory().getContainerSize();}
    @Override public IItemConnector inventoryItem(int slot){
        return new MojangItemConnector(player.getInventory().getItem(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? ItemStack.EMPTY : ((MojangItemConnector)item).stack;
        player.getInventory().setItem(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        ItemStack stack = item==null ? ItemStack.EMPTY : ((MojangItemConnector)item).stack;
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack copy = ((MojangItemConnector)item).stack.copy();
        if(!player.getInventory().add(copy) && !copy.isEmpty()){
            overflow.add(new MojangItemConnector(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.getFoodData().setFoodLevel(food);}
    @Override public void setSaturationLevel(float saturation){player.getFoodData().setSaturation(saturation);}
    @Override public float getExhaustion(){return MojangVersions.player.getExhaustion(player);}
    @Override public void setExhaustion(float exhaustion){MojangVersions.player.setExhaustion(player, exhaustion);}
    @Override public void setHealth(float health){player.setHealth(health);}
    @Override public float getMaxHealth(){return player.getMaxHealth();}
    @Override public void damage(float damage){
        MojangVersions.player.damageEntity(MojangVersions.player.playerWorld(player), player, damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = MojangVersions.player.isOperator(MojangBackend.instance.server, player);
        return ForgePermissions.hasPermission(player.getUUID(), op, permission);
    }
    @Override public float getFoodLevel(){return player.getFoodData().getFoodLevel();}
    @Override public float getSaturationLevel(){return player.getFoodData().getSaturationLevel();}
    @Override public float getHealth(){return player.getHealth();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(MojangVersions.player.gameMode(player).getName().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.isShiftKeyDown();}
    @Override public IItemConnector getTool(){
        return new MojangItemConnector(breakingTool!=null ? breakingTool.copy() : player.getMainHandItem());
    }
    @Override public void sendMessage(String message){MojangVersions.player.sendMessage(player, message, false);}
    @Override public void sendActionbar(String message){MojangVersions.player.sendMessage(player, message, true);}
    @Override public String getPlayerName(){return player.getName().getString();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((MojangWorldConnector)world).level!=MojangVersions.player.playerWorld(player))return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        BlockState state = MojangMaterials.block(name);
        MojangVersions.player.sendBlockChange(player, new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        MojangWorldConnector connector = (MojangWorldConnector)world;
        if(connector.level!=MojangVersions.player.playerWorld(player))return;
        net.minecraft.core.BlockPos point = new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        MojangVersions.player.sendBlockChange(player, point, connector.level.getBlockState(point));
    }
}
