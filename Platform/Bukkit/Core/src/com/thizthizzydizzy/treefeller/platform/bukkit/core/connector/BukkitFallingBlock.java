package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import org.bukkit.plugin.java.JavaPlugin;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import java.util.concurrent.ConcurrentHashMap;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import java.util.UUID;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
/** Native handles and callbacks only; all landing decisions are made in Core. */
public class BukkitFallingBlock implements FallingBlockHandle{
    @Override public void schedule(int delay,Runnable action){scheduling().entity(entity,delay,action);}
    @Override public void schedule(int delay,Runnable action,Runnable retired){
        Location last=entity.getLocation();
        scheduling().entity(entity,delay,action,() -> scheduling().location(last,1,retired));
    }
    private BukkitScheduling scheduling(){return JavaPlugin.getPlugin(TreeFellerBukkit.class).scheduling;}
    private static final Map<UUID,BukkitFallingBlock> tracked=new ConcurrentHashMap<>();
    protected final FallingBlock entity;
    private final BiConsumer<Long,Float> impact;
    private final LongConsumer failed;
    public BukkitFallingBlock(FallingBlock entity,BiConsumer<Long,Float> impact,LongConsumer failed){
        this.entity=entity;this.impact=impact;this.failed=failed;
        tracked.put(entity.getUniqueId(),this);
    }
    public static BukkitFallingBlock get(Entity entity){return tracked.get(entity.getUniqueId());}
    public void impact(long pos){impact.accept(pos,entity.getFallDistance());}
    public void failed(){Location p=entity.getLocation();failed.accept(BlockPos.toPos(p.getBlockX(),p.getBlockY(),p.getBlockZ()));}
    @Override public boolean alive(){return entity.isValid()&&!entity.isDead();}
    @Override public FallVector position(){Location p=entity.getLocation();return new FallVector(p.getX(),p.getY(),p.getZ());}
    @Override public FallVector velocity(){org.bukkit.util.Vector v=entity.getVelocity();return new FallVector(v.getX(),v.getY(),v.getZ());}
    private void gravity(boolean enabled){
        try{Entity.class.getMethod("setGravity",boolean.class).invoke(entity,enabled);}
        catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot control falling block gravity",ex);}
    }
    @Override public void hold(FallVector position){
        gravity(false);
        entity.setVelocity(new org.bukkit.util.Vector(0,0,0));
        scheduling().teleport(entity,new Location(entity.getWorld(),position.x,position.y,position.z));
    }
    @Override public void release(FallVector velocity){
        gravity(true);
        entity.setVelocity(new org.bukkit.util.Vector(velocity.x,velocity.y,velocity.z));
    }
    @Override public void keepAlive(){entity.setTicksLived(1);}
    @Override public void remove(){
        tracked.remove(entity.getUniqueId());
        if(scheduling().owns(entity))entity.remove();else scheduling().entity(entity,1,entity::remove);
    }
    @Override public void damageOverlappingEntities(float amount){
        for(Entity target : entity.getNearbyEntities(0,0,0))if(target instanceof LivingEntity)((LivingEntity)target).damage(amount,entity);
    }
}
