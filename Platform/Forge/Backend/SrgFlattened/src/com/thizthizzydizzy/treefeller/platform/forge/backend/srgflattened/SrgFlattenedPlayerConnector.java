package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
public class SrgFlattenedPlayerConnector implements IPlayerConnector{
    final ServerPlayerEntity player;
    ItemStack breakingTool;
    public SrgFlattenedPlayerConnector(ServerPlayerEntity player){this.player = player;}
    @Override public FallVector position(){
        return new FallVector(SrgFlattenedVersions.player.entityX(player), SrgFlattenedVersions.player.entityY(player), SrgFlattenedVersions.player.entityZ(player));
    }
    @Override public int inventorySize(){return player.field_71071_by.func_70302_i_();}
    @Override public IItemConnector inventoryItem(int slot){
        return new SrgFlattenedItemConnector(player.field_71071_by.func_70301_a(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? ItemStack.field_190927_a : ((SrgFlattenedItemConnector)item).stack;
        player.field_71071_by.func_70299_a(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        ItemStack stack = item==null ? ItemStack.field_190927_a : ((SrgFlattenedItemConnector)item).stack;
        player.func_184611_a(Hand.MAIN_HAND, stack);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack copy = ((SrgFlattenedItemConnector)item).stack.func_77946_l();
        if(!player.field_71071_by.func_70441_a(copy) && !copy.func_190926_b()){
            overflow.add(new SrgFlattenedItemConnector(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){player.func_71024_bL().func_75114_a(food);}
    @Override public void setSaturationLevel(float saturation){SrgFlattenedVersions.player.setSaturation(player, saturation);}
    @Override public float getExhaustion(){return SrgFlattenedVersions.player.getExhaustion(player);}
    @Override public void setExhaustion(float exhaustion){SrgFlattenedVersions.player.setExhaustion(player, exhaustion);}
    @Override public void setHealth(float health){player.func_70606_j(health);}
    @Override public float getMaxHealth(){return player.func_110138_aP();}
    @Override public void damage(float damage){
        SrgFlattenedVersions.player.damageEntity(SrgFlattenedVersions.player.playerWorld(player), player, damage);
    }
    @Override public boolean hasPermission(String permission){
        boolean op = SrgFlattenedVersions.player.isOperator(SrgFlattenedBackend.instance.server, player);
        return ForgePermissions.hasPermission(SrgFlattenedVersions.player.entityUuid(player), op, permission);
    }
    @Override public float getFoodLevel(){return player.func_71024_bL().func_75116_a();}
    @Override public float getSaturationLevel(){return player.func_71024_bL().func_75115_e();}
    @Override public float getHealth(){return player.func_110143_aJ();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(SrgFlattenedVersions.player.gameMode(player).func_77149_b().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return SrgFlattenedVersions.player.isSneaking(player);}
    @Override public IItemConnector getTool(){
        return new SrgFlattenedItemConnector(breakingTool!=null ? breakingTool.func_77946_l() : player.func_184614_ca());
    }
    @Override public void sendMessage(String message){SrgFlattenedVersions.player.sendMessage(player, message, false);}
    @Override public void sendActionbar(String message){SrgFlattenedVersions.player.sendMessage(player, message, true);}
    @Override public String getPlayerName(){return player.func_200200_C_().getString();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((SrgFlattenedWorldConnector)world).level!=SrgFlattenedVersions.player.playerWorld(player))return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        BlockState state = SrgFlattenedMaterials.block(name);
        SrgFlattenedVersions.player.sendBlockChange(player, new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)), state);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        SrgFlattenedWorldConnector connector = (SrgFlattenedWorldConnector)world;
        if(connector.level!=SrgFlattenedVersions.player.playerWorld(player))return;
        net.minecraft.util.math.BlockPos point = new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        SrgFlattenedVersions.player.sendBlockChange(player, point, connector.level.func_180495_p(point));
    }
}
