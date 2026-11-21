package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import org.spongepowered.api.block.BlockState;
import java.util.Locale;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import java.util.ArrayList;
import java.util.Collection;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.cause.entity.damage.source.DamageSources;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.entity.PlayerInventory;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.equipment.EquipmentTypes;
import org.spongepowered.api.item.inventory.equipment.EquipmentType;
import org.spongepowered.api.text.Text;
import org.spongepowered.api.text.chat.ChatTypes;
public class SpongePlayerConnector implements IPlayerConnector{
    final Player player;
    ItemStack breakingTool;
    public SpongePlayerConnector(Player player){this.player=player;}
    @Override public FallVector position(){Vector3d p=player.getPosition();return new FallVector(p.getX(),p.getY(),p.getZ());}
    private Inventory slot(int index){
        if(index<0||index>=41)throw new IndexOutOfBoundsException("Inventory slot "+index);
        PlayerInventory inventory=(PlayerInventory)player.getInventory();
        if(index==40)return inventory.getOffhand();
        if(index>=36)return inventory.getEquipment().getSlot(new EquipmentType[]{EquipmentTypes.BOOTS,EquipmentTypes.LEGGINGS,EquipmentTypes.CHESTPLATE,EquipmentTypes.HEADWEAR}[index-36]).get();
        Inventory section=index<9?inventory.getHotbar():inventory.getMainGrid();
        int target=index<9?index:index-9;
        int i=0;for(Inventory slot:section.slots())if(i++==target)return slot;
        throw new IndexOutOfBoundsException("Inventory slot "+index);
    }
    @Override public int inventorySize(){return 41;}
    @Override public IItemConnector inventoryItem(int slot){return this.slot(slot).peek().map(SpongeItemConnector::new).orElse(null);}
    @Override public void setInventoryItem(int slot,IItemConnector item){this.slot(slot).set(((SpongeItemConnector)item).stack);}
    @Override public void setTool(IItemConnector item){SpongeNativeInventory.tool(player,((SpongeItemConnector)item).stack);}
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> result=new ArrayList<>();
        ((PlayerInventory)player.getInventory()).getMain().offer(((SpongeItemConnector)item).stack.copy()).getRejectedItems().forEach(stack -> result.add(new SpongeItemConnector(stack.createStack())));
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
    @Override public PlayerGameMode getGameMode(){try{return PlayerGameMode.valueOf(player.get(Keys.GAME_MODE).get().getId().replace("minecraft:","").toUpperCase(Locale.ROOT));}catch(IllegalArgumentException ex){return PlayerGameMode.UNKNOWN;}}
    @Override public boolean isSneaking(){return player.get(Keys.IS_SNEAKING).orElse(false);}
    @Override public IItemConnector getTool(){return new SpongeItemConnector(breakingTool==null?player.getEquipped(EquipmentTypes.MAIN_HAND).orElse(ItemStack.empty()):breakingTool.copy());}
    @Override public void sendMessage(String message){player.sendMessage(Text.of(message));}
    @Override public void sendActionbar(String message){player.sendMessage(ChatTypes.ACTION_BAR,Text.of(message));}
    @Override public String getPlayerName(){return player.getName();}
    @Override public void debugOverlay(IWorldConnector world,long pos,OverlayMark mark,String material){
        if(((SpongeWorldConnector)world).world!=player.getWorld())return;
        String name=material==null?mark.material():material.toLowerCase(Locale.ROOT);
        BlockState state=SpongeMaterials.blocks.get(SpongeMaterials.name(name));
        if(state==null)state=SpongeMaterials.block("glass");
        player.sendBlockChange(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),state);
    }
    @Override public void debugRestore(IWorldConnector world,long pos){
        SpongeWorldConnector connector=(SpongeWorldConnector)world;
        if(connector.world==player.getWorld())player.sendBlockChange(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),connector.block(pos));
    }
}
