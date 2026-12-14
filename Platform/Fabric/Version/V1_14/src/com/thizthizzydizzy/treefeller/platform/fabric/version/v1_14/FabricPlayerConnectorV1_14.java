package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
public class FabricPlayerConnectorV1_14 implements IPlayerConnector{
    final class_3222 player;
    class_1799 breakingTool;
    public FabricPlayerConnectorV1_14(class_3222 player){this.player = player;}
    @Override public FallVector position(){return IntermediaryVersions.player.entityPos(player);}
    @Override public int inventorySize(){return IntermediaryVersions.player.inventory(player).method_5439();}
    @Override public IItemConnector inventoryItem(int slot){
        return new FabricItemConnectorV1_14(IntermediaryVersions.player.inventory(player).method_5438(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        class_1799 stack = item==null ? class_1799.field_8037 : ((FabricItemConnectorV1_14)item).stack;
        IntermediaryVersions.player.inventory(player).method_5447(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        class_1799 stack = item==null ? class_1799.field_8037 : ((FabricItemConnectorV1_14)item).stack;
        player.method_6122(class_1268.field_5808, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        class_1799 copy = ((FabricItemConnectorV1_14)item).stack.method_7972();
        if(!IntermediaryVersions.player.inventory(player).method_7394(copy) && !copy.method_7960()){
            overflow.add(new FabricItemConnectorV1_14(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.method_7344().method_7580(food);}
    @Override public void setSaturationLevel(float saturation){IntermediaryVersions.player.setSaturation(player, saturation);}
    @Override public float getExhaustion(){return IntermediaryVersions.player.getExhaustion(player);}
    @Override public void setExhaustion(float exhaustion){IntermediaryVersions.player.setExhaustion(player, exhaustion);}
    @Override public void setHealth(float health){player.method_6033(health);}
    @Override public float getMaxHealth(){return player.method_6063();}
    @Override public void damage(float damage){
        IntermediaryVersions.player.damageEntity(IntermediaryVersions.player.playerWorld(player), player, damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = IntermediaryVersions.player.isOperator(FabricBackendV1_14.instance.server, player);
        return FabricPermissions.hasPermission(player.method_5667(), op, permission);
    }
    @Override public float getFoodLevel(){return player.method_7344().method_7586();}
    @Override public float getSaturationLevel(){return player.method_7344().method_7589();}
    @Override public float getHealth(){return player.method_6032();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(IntermediaryVersions.player.gameMode(player).method_8381().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.method_5715();}
    @Override public IItemConnector getTool(){
        return new FabricItemConnectorV1_14(breakingTool!=null ? breakingTool.method_7972() : player.method_6047());
    }
    @Override public void sendMessage(String message){IntermediaryVersions.player.sendMessage(player, message, false);}
    @Override public void sendActionbar(String message){IntermediaryVersions.player.sendMessage(player, message, true);}
    @Override public String getPlayerName(){return IntermediaryVersions.player.textString(player.method_5477());}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((FabricWorldConnectorV1_14)world).world!=IntermediaryVersions.player.playerWorld(player))return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        class_2680 state = FabricMaterialsV1_14.block(name);
        IntermediaryVersions.player.sendBlockChange(player, new class_2338(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        FabricWorldConnectorV1_14 connector = (FabricWorldConnectorV1_14)world;
        if(connector.world!=IntermediaryVersions.player.playerWorld(player))return;
        class_2338 point = new class_2338(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        IntermediaryVersions.player.sendBlockChange(player, point, connector.world.method_8320(point));
    }
}
