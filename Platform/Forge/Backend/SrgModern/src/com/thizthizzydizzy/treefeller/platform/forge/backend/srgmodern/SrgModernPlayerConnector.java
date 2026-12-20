package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
public class SrgModernPlayerConnector implements IPlayerConnector{
    final ServerPlayer player;
    ItemStack breakingTool;
    public SrgModernPlayerConnector(ServerPlayer player){this.player = player;}
    @Override public FallVector position(){
        return new FallVector(player.m_20185_(), player.m_20186_(), player.m_20189_());
    }
    @Override public int inventorySize(){return player.m_150109_().m_6643_();}
    @Override public IItemConnector inventoryItem(int slot){
        return new SrgModernItemConnector(player.m_150109_().m_8020_(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? ItemStack.f_41583_ : ((SrgModernItemConnector)item).stack;
        player.m_150109_().m_6836_(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        ItemStack stack = item==null ? ItemStack.f_41583_ : ((SrgModernItemConnector)item).stack;
        player.m_21008_(InteractionHand.MAIN_HAND, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack copy = ((SrgModernItemConnector)item).stack.m_41777_();
        if(!player.m_150109_().m_36054_(copy) && !copy.m_41619_()){
            overflow.add(new SrgModernItemConnector(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.m_36324_().m_38705_(food);}
    @Override public void setSaturationLevel(float saturation){player.m_36324_().m_38717_(saturation);}
    @Override public float getExhaustion(){return SrgModernVersions.player.getExhaustion(player);}
    @Override public void setExhaustion(float exhaustion){SrgModernVersions.player.setExhaustion(player, exhaustion);}
    @Override public void setHealth(float health){player.m_21153_(health);}
    @Override public float getMaxHealth(){return player.m_21233_();}
    @Override public void damage(float damage){
        SrgModernVersions.player.damageEntity(SrgModernVersions.player.playerWorld(player), player, damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = SrgModernVersions.player.isOperator(SrgModernBackend.instance.server, player);
        return ForgePermissions.hasPermission(SrgModernVersions.player.entityUuid(player), op, permission);
    }
    @Override public float getFoodLevel(){return player.m_36324_().m_38702_();}
    @Override public float getSaturationLevel(){return player.m_36324_().m_38722_();}
    @Override public float getHealth(){return player.m_21223_();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(SrgModernVersions.player.gameMode(player).m_46405_().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.m_6144_();}
    @Override public IItemConnector getTool(){
        return new SrgModernItemConnector(breakingTool!=null ? breakingTool.m_41777_() : player.m_21205_());
    }
    @Override public void sendMessage(String message){SrgModernVersions.player.sendMessage(player, message, false);}
    @Override public void sendActionbar(String message){SrgModernVersions.player.sendMessage(player, message, true);}
    @Override public String getPlayerName(){return player.m_7755_().getString();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((SrgModernWorldConnector)world).level!=SrgModernVersions.player.playerWorld(player))return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        BlockState state = SrgModernMaterials.block(name);
        SrgModernVersions.player.sendBlockChange(player, new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        SrgModernWorldConnector connector = (SrgModernWorldConnector)world;
        if(connector.level!=SrgModernVersions.player.playerWorld(player))return;
        net.minecraft.core.BlockPos point = new net.minecraft.core.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        SrgModernVersions.player.sendBlockChange(player, point, connector.level.m_8055_(point));
    }
}
