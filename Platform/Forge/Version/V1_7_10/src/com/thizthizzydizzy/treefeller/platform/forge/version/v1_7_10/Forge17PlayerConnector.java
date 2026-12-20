package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.debug.OverlayMark;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.util.FoodStats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
public class Forge17PlayerConnector implements IPlayerConnector{
    private static final Field FOOD_LEVEL = declaredField(FoodStats.class, "field_75127_a");
    private static final Field SATURATION = declaredField(FoodStats.class, "field_75125_b");
    private static final Field EXHAUSTION = declaredField(FoodStats.class, "field_75126_c");
    private static final Field BLOCK_CHANGE_BLOCK = declaredField(S23PacketBlockChange.class, "field_148883_d");
    private static final Field BLOCK_CHANGE_META = declaredField(S23PacketBlockChange.class, "field_148884_e");
    private static Field declaredField(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            throw new ExceptionInInitializerError(ex);
        }
    }
    final EntityPlayerMP player;
    ItemStack breakingTool;
    public Forge17PlayerConnector(EntityPlayerMP player){this.player = player;}
    @Override public FallVector position(){return new FallVector(player.field_70165_t, player.field_70163_u, player.field_70161_v);}
    @Override public int inventorySize(){return player.field_71071_by.func_70302_i_();}
    @Override public IItemConnector inventoryItem(int slot){
        return new Forge17ItemConnector(player.field_71071_by.func_70301_a(slot));
    }
    @Override public void setInventoryItem(int slot, IItemConnector item){
        ItemStack stack = item==null ? null : ((Forge17ItemConnector)item).stack;
        if(stack!=null && stack.field_77994_a<=0)stack = null;
        player.field_71071_by.func_70299_a(slot, stack);
        player.field_71069_bz.func_75142_b();
    }
    @Override public void setTool(IItemConnector item){
        setInventoryItem(player.field_71071_by.field_70461_c, item);
    }
    @Override public Collection<IItemConnector> giveItems(IItemConnector item){
        Collection<IItemConnector> overflow = new ArrayList<>();
        ItemStack src = ((Forge17ItemConnector)item).stack;
        if(src==null || src.field_77994_a<=0)return overflow;
        ItemStack copy = src.func_77946_l();
        if(!player.field_71071_by.func_70441_a(copy) && copy.field_77994_a>0){
            overflow.add(new Forge17ItemConnector(copy));
        }
        return overflow;
    }
    @Override public void setFoodLevel(int food){
        try{FOOD_LEVEL.setInt(player.func_71024_bL(), food);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setSaturationLevel(float saturation){
        try{SATURATION.setFloat(player.func_71024_bL(), saturation);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(){
        try{return EXHAUSTION.getFloat(player.func_71024_bL());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setExhaustion(float exhaustion){
        try{EXHAUSTION.setFloat(player.func_71024_bL(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setHealth(float health){player.func_70606_j(health);}
    @Override public float getMaxHealth(){return player.func_110138_aP();}
    @Override public void damage(float damage){player.func_70097_a(DamageSource.field_82728_o, damage);}
    @Override public boolean hasPermission(String permission){
        boolean op = Forge17Backend.instance.server.func_71203_ab().func_152596_g(player.func_146103_bH());
        return ForgePermissions.hasPermission(player.func_110124_au(), op, permission);
    }
    @Override public float getFoodLevel(){return player.func_71024_bL().func_75116_a();}
    @Override public float getSaturationLevel(){return player.func_71024_bL().func_75115_e();}
    @Override public float getHealth(){return player.func_110143_aJ();}
    @Override public PlayerGameMode getGameMode(){
        try{
            return PlayerGameMode.valueOf(player.field_71134_c.func_73081_b().func_77149_b().toUpperCase(Locale.ROOT));
        }catch(IllegalArgumentException ex){
            return PlayerGameMode.UNKNOWN;
        }
    }
    @Override public boolean isSneaking(){return player.func_70093_af();}
    @Override public IItemConnector getTool(){
        ItemStack current = breakingTool!=null ? breakingTool.func_77946_l() : player.field_71071_by.func_70448_g();
        return new Forge17ItemConnector(current);
    }
    @Override public void sendMessage(String message){player.func_145747_a(new ChatComponentText(message));}
    @Override public void sendActionbar(String message){/* Minecraft 1.7.10 has no actionbar packet. */}
    @Override public String getPlayerName(){return player.func_70005_c_();}
    @Override public void debugOverlay(IWorldConnector world, long pos, OverlayMark mark, String material){
        if(((Forge17WorldConnector)world).world!=player.field_70170_p)return;
        String name = material==null ? mark.material() : material.toLowerCase(Locale.ROOT);
        Forge17Materials.BlockEntry entry = Forge17Materials.block(name);
        S23PacketBlockChange packet = new S23PacketBlockChange(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), player.field_70170_p);
        try{
            BLOCK_CHANGE_BLOCK.set(packet, entry.block);
            BLOCK_CHANGE_META.setInt(packet, entry.meta);
        }catch(IllegalAccessException ex){
            throw new IllegalStateException(ex);
        }
        player.field_71135_a.func_147359_a(packet);
    }
    @Override public void debugRestore(IWorldConnector world, long pos){
        Forge17WorldConnector connector = (Forge17WorldConnector)world;
        if(connector.world!=player.field_70170_p)return;
        player.field_71135_a.func_147359_a(new S23PacketBlockChange(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), connector.world));
    }
}
