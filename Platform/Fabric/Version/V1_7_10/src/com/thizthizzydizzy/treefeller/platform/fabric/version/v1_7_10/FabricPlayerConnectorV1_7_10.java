package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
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
import net.minecraft.class_1001;
import net.minecraft.class_1071;
import net.minecraft.class_1989;
import net.minecraft.class_2005;
import net.minecraft.class_798;
import net.minecraft.class_856;
public class FabricPlayerConnectorV1_7_10 implements IPlayerConnector{
    private static final Field FOOD_LEVEL = declaredField(class_1001.class, "field_4081");
    private static final Field SATURATION = declaredField(class_1001.class, "field_4082");
    private static final Field EXHAUSTION = declaredField(class_1001.class, "field_4083");
    private static final Field BLOCK_CHANGE_BLOCK = declaredField(class_2005.class, "field_8591");
    private static final Field BLOCK_CHANGE_META = declaredField(class_2005.class, "field_8592");
    private static Field declaredField(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    final class_798 player;
    class_1071 breakingTool;
    public FabricPlayerConnectorV1_7_10(class_798 player){this.player = player;}
    @Override public FallVector position(){return new FallVector(player.field_3252, player.field_3253, player.field_3254);}
    @Override public int inventorySize(){return player.field_3999.method_2388();}
    @Override public IItemConnector inventoryItem(int slot){
        return new FabricItemConnectorV1_7_10(player.field_3999.method_2381(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        class_1071 stack = item==null ? null : ((FabricItemConnectorV1_7_10)item).stack;
        if(stack!=null && stack.field_4376<=0)stack = null;
        player.field_3999.method_2383(slot, stack);
    }
    @Override public void setTool(IItemConnector item){
        setInventoryItem(player.field_3999.field_3966, item);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        class_1071 src = ((FabricItemConnectorV1_7_10)item).stack;
        if(src==null || src.field_4376<=0)return overflow;
        class_1071 copy = src.method_3442();
        if(!player.field_3999.method_3129(copy) && copy.field_4376>0){
            overflow.add(new FabricItemConnectorV1_7_10(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){
        try{FOOD_LEVEL.setInt(player.method_3188(), food);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setSaturationLevel(float saturation){
        try{SATURATION.setFloat(player.method_3188(), saturation);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(){
        try{return EXHAUSTION.getFloat(player.method_3188());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setExhaustion(float exhaustion){
        try{EXHAUSTION.setFloat(player.method_3188(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setHealth(float health){player.method_6142(health);}
    @Override public float getMaxHealth(){return player.method_6125();}
    @Override public void damage(float damage){player.method_2499(class_856.field_5313, damage);}
    @Override public boolean hasPermission(String permission){
        boolean op = FabricBackendV1_7_10.instance.server.method_3004().method_8229(player.method_8429());
        return FabricPermissions.hasPermission(player.method_6099(), op, permission);
    }
    @Override public float getFoodLevel(){return player.method_3188().method_3238();}
    @Override public float getSaturationLevel(){return player.method_3188().method_3249();}
    @Override public float getHealth(){return player.method_6122();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(player.field_2825.method_2172().method_3767().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.method_2513();}
    @Override public IItemConnector getTool(){
        class_1071 current = breakingTool!=null ? breakingTool.method_3442() : player.field_3999.method_3142();
        return new FabricItemConnectorV1_7_10(current);
    }
    @Override public void sendMessage(String message){player.method_5505(new class_1989(message));}
    @Override public void sendActionbar(String message){/* Minecraft 1.7.10 has no actionbar packet. */}
    @Override public String getPlayerName(){return player.method_2518();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((FabricWorldConnectorV1_7_10)world).world!=player.field_3248)return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        FabricMaterialsV1_7_10.BlockEntry entry = FabricMaterialsV1_7_10.block(name);
        class_2005 packet = new class_2005(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), player.field_3248);
        try{
            BLOCK_CHANGE_BLOCK.set(packet, entry.block);
            BLOCK_CHANGE_META.setInt(packet, entry.meta);
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
        player.field_2823.method_8166(packet);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        FabricWorldConnectorV1_7_10 connector = (FabricWorldConnectorV1_7_10)world;
        if(connector.world!=player.field_3248)return;
        player.field_2823.method_8166(new class_2005(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), connector.world));
    }
}
