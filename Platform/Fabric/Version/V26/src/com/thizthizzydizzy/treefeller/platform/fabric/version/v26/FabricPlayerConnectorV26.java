package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
public class FabricPlayerConnectorV26 implements IPlayerConnector{
    private static final Field EXHAUSTION;
    static{
        try{
            EXHAUSTION = FoodData.class.getDeclaredField("exhaustionLevel");
            EXHAUSTION.setAccessible(true);
        }catch(ReflectiveOperationException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    final ServerPlayer player;
    ItemStack breakingTool;
    public FabricPlayerConnectorV26(ServerPlayer player){this.player = player;}
    @Override public FallVector position(){
        return new FallVector(player.getX(), player.getY(), player.getZ());
    }
    @Override public int inventorySize(){return player.getInventory().getContainerSize();}
    @Override public IItemConnector inventoryItem(int slot){
        return new FabricItemConnectorV26(player.getInventory().getItem(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? ItemStack.EMPTY : ((FabricItemConnectorV26)item).stack;
        player.getInventory().setItem(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        ItemStack stack = item==null ? ItemStack.EMPTY : ((FabricItemConnectorV26)item).stack;
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack copy = ((FabricItemConnectorV26)item).stack.copy();
        if(!player.getInventory().add(copy) && !copy.isEmpty()){
            overflow.add(new FabricItemConnectorV26(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.getFoodData().setFoodLevel(food);}
    @Override public void setSaturationLevel(float saturation){player.getFoodData().setSaturation(saturation);}
    @Override public float getExhaustion(){
        try{return EXHAUSTION.getFloat(player.getFoodData());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setExhaustion(float exhaustion){
        try{EXHAUSTION.setFloat(player.getFoodData(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setHealth(float health){player.setHealth(health);}
    @Override public float getMaxHealth(){return player.getMaxHealth();}
    @Override public void damage(float damage){
        player.hurtServer(player.level(), player.damageSources().generic(), damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = FabricBackendV26.instance.server.getPlayerList().isOp(player.nameAndId());
        return FabricPermissions.hasPermission(player.getUUID(), op, permission);
    }
    @Override public float getFoodLevel(){return player.getFoodData().getFoodLevel();}
    @Override public float getSaturationLevel(){return player.getFoodData().getSaturationLevel();}
    @Override public float getHealth(){return player.getHealth();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(player.gameMode().getName().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.isShiftKeyDown();}
    @Override public IItemConnector getTool(){
        return new FabricItemConnectorV26(breakingTool!=null ? breakingTool.copy() : player.getMainHandItem());
    }
    @Override public void sendMessage(String message){
        player.sendSystemMessage(Component.literal(message), false);
    }
    @Override public void sendActionbar(String message){
        player.sendSystemMessage(Component.literal(message), true);
    }
    @Override public String getPlayerName(){return player.getName().getString();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((FabricWorldConnectorV26)world).level!=player.level())return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        BlockState state = FabricMaterialsV26.block(name);
        player.connection.send(new ClientboundBlockUpdatePacket(new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state));
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        FabricWorldConnectorV26 connector = (FabricWorldConnectorV26)world;
        if(connector.level!=player.level())return;
        net.minecraft.core.BlockPos point = new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        player.connection.send(new ClientboundBlockUpdatePacket(point, connector.level.getBlockState(point)));
    }
}
