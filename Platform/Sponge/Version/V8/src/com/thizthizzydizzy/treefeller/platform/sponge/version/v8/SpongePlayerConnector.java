package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import java.util.Locale;
import org.spongepowered.api.item.inventory.Slot;
import org.spongepowered.api.registry.RegistryTypes;
import org.spongepowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import java.util.ArrayList;
import java.util.Collection;
import org.spongepowered.api.block.BlockType;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.event.cause.entity.damage.source.DamageSources;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.ItemStack;
import net.kyori.adventure.text.Component;

public class SpongePlayerConnector implements IPlayerConnector{
    final ServerPlayer player;
    ItemStack breakingTool;
    public SpongePlayerConnector(ServerPlayer player){this.player=player;}
    @Override public FallVector position(){Vector3d p=player.position();return new FallVector(p.x(),p.y(),p.z());}
    private Inventory slot(int index){
        if(index<0||index>=41)throw new IndexOutOfBoundsException("Inventory slot "+index);
        if(index==40)return player.inventory().offhand();
        Inventory section=index<9?player.inventory().hotbar():index<36?player.inventory().storage():player.inventory().armor();
        int target=index<9?index:index<36?index-9:index-36;
        int i=0;for(Inventory slot:section.slots())if(i++==target)return slot;
        throw new IndexOutOfBoundsException("Inventory slot "+index);
    }
    @Override public int inventorySize(){return 41;}
    @Override public IItemConnector inventoryItem(int slot){return new SpongeItemConnector(this.slot(slot).peek());}
    @Override public void setInventoryItem(int slot,IItemConnector item){SpongeVersions.inventory.set((Slot)this.slot(slot),((SpongeItemConnector)item).stack);}
    @Override public void setTool(IItemConnector item){SpongeNativeInventory.tool(player,((SpongeItemConnector)item).stack);}
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> result=new ArrayList<>();
        SpongeVersions.inventory.give(player.inventory().primary(),((SpongeItemConnector)item).stack.copy()).forEach(stack -> result.add(new SpongeItemConnector(stack)));
        return result;
    }
    @Override public void setFoodLevel(int food){player.offer(Keys.FOOD_LEVEL,food);}
    @Override public void setSaturationLevel(float saturation){player.offer(Keys.SATURATION,(double)saturation);}
    @Override public float getExhaustion(){return player.get(Keys.EXHAUSTION).orElse(0d).floatValue();}
    @Override public void setExhaustion(float exhaustion){player.offer(Keys.EXHAUSTION,(double)exhaustion);}
    @Override public void setHealth(float health){player.offer(Keys.HEALTH,(double)health);}
    @Override public float getMaxHealth(){return player.get(Keys.MAX_HEALTH).orElse(20d).floatValue();}
    @Override public void damage(float damage){player.damage(damage,DamageSources.GENERIC);}
    @Override public boolean hasPermission(String permission){return player.hasPermission(permission);}
    @Override public float getFoodLevel(){return player.get(Keys.FOOD_LEVEL).orElse(20);}
    @Override public float getSaturationLevel(){return player.get(Keys.SATURATION).orElse(0d).floatValue();}
    @Override public float getHealth(){return player.get(Keys.HEALTH).orElse(20d).floatValue();}
    @Override public PlayerGameMode getGameMode(){try{return PlayerGameMode.valueOf(RegistryTypes.GAME_MODE.get().valueKey(player.get(Keys.GAME_MODE).get()).value().toUpperCase(Locale.ROOT));}catch(IllegalArgumentException ex){return PlayerGameMode.UNKNOWN;}}
    @Override public boolean isSneaking(){return player.get(Keys.IS_SNEAKING).orElse(false);}
    @Override public IItemConnector getTool(){return new SpongeItemConnector(breakingTool==null?player.inventory().hotbar().peekAt(player.inventory().hotbar().selectedSlotIndex()).orElse(ItemStack.empty()):breakingTool.copy());}
    @Override public void sendMessage(String message){player.sendMessage(Component.text(message));}
    @Override public void sendActionbar(String message){player.sendActionBar(Component.text(message));}
    @Override public String getPlayerName(){return player.name();}
    @Override public void debugOverlay(IWorldConnector world,long pos,OverlayMark mark,String material){
        if(((SpongeWorldConnector)world).world!=player.world())return;
        String name=material==null?mark.material():material.toLowerCase(Locale.ROOT);
        BlockType type=SpongeMaterials.block(name).type();
        player.sendBlockChange(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),type.defaultState());
    }
    @Override public void debugRestore(IWorldConnector world,long pos){
        SpongeWorldConnector connector=(SpongeWorldConnector)world;
        if(connector.world==player.world())player.sendBlockChange(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),connector.block(pos));
    }
}
