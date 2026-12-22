package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import org.bukkit.plugin.java.JavaPlugin;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.compatibility.TreeFellerCompatibility;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.definition.BukkitBlockDefinition;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.event.BukkitEvents;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class BukkitWorldConnector implements IWorldConnector{
    @Override public void schedule(long pos,int delay,Runnable action){
        JavaPlugin.getPlugin(TreeFellerBukkit.class).scheduling.location(
            new Location(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos)),delay,action);
    }
    private final World world;
    public World getWorld(){return world;}
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        Consumer<Location> playback=BukkitEffectPlayback.prepare(effect);
        return pos -> playback.accept(block(pos).getLocation().add(.5,.5,.5));
    }
    @Override public String material(long pos){return Identifiers.name(IdentifierType.BLOCK,block(pos).getType());}
    @Override public BlockSnapshot snapshot(long pos){return new NbtBlockSnapshot(BukkitConnector.blockData.snapshot(block(pos)),BukkitConnector.nbt.block(block(pos)));}
    @Override public void setBlock(long pos,BlockSnapshot data){
        NbtBlockSnapshot snapshot=data instanceof NbtBlockSnapshot?(NbtBlockSnapshot)data:null;
        BukkitConnector.blockData.place(block(pos),snapshot==null?data:snapshot.state);
        if(snapshot!=null&&snapshot.hasNbt())BukkitConnector.nbt.block(block(pos),snapshot.at(BukkitConnector.nbt.block(block(pos))));
    }
    @Override public boolean isAir(long pos){return block(pos).getType().name().endsWith("AIR");}
    @Override public boolean isPassable(long pos){return BukkitConnector.blockData.passable(block(pos));}
    @Override public int minHeight(){
        try{return (Integer)World.class.getMethod("getMinHeight").invoke(world);}
        catch(NoSuchMethodException ex){return 0;}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }
    @Override public int maxHeight(){return world.getMaxHeight();}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY,
            BlockSnapshot data,
            FallVector velocity,
            BiConsumer<Long,Float> impact,LongConsumer failed){
        FallingBlock entity=BukkitConnector.blockData.spawn(
                new Location(world,BlockPos.getX(pos)+.5,feetY==null?BlockPos.getY(pos)+.5:feetY,BlockPos.getZ(pos)+.5),data instanceof NbtBlockSnapshot?((NbtBlockSnapshot)data).state:data);
        entity.setDropItem(false);
        entity.setVelocity(new Vector(velocity.x,velocity.y,velocity.z));
        return JavaPlugin.getPlugin(TreeFellerBukkit.class).createFallingBlock(entity,impact,failed);
    }

    public BukkitWorldConnector(World world){
        this.world = world;
    }
    @Override public boolean canAccess(long pos){
        return JavaPlugin.getPlugin(TreeFellerBukkit.class).scheduling.owns(new Location(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos)));
    }
    private Block block(long pos){
        return world.getBlockAt(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    @Override
    public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        List<IItemConnector> drops = new ArrayList<>();
        for(ItemStack stack : BukkitConnector.blockData.getDrops(block(pos), ((BukkitItemConnector)tool).getStack(), ((BukkitPlayerConnector)player).getPlayer()))
            drops.add(new BukkitItemConnector(stack));
        return drops;
    }
    @Override public boolean sendBlockBreakEvent(long pos,IPlayerConnector player){
        BlockBreakEvent event=new BlockBreakEvent(block(pos),((BukkitPlayerConnector)player).getPlayer());
        BukkitEvents.sentBlockBreakEvents.add(event);
        try{Bukkit.getPluginManager().callEvent(event);return !event.isCancelled();}
        finally{BukkitEvents.sentBlockBreakEvents.remove(event);}
    }
    @Override public void dropItem(long pos,IItemConnector item,IPlayerConnector player){
        Item dropped=world.dropItemNaturally(block(pos).getLocation().add(.5,.5,.5),((BukkitItemConnector)item).getStack());
        TreeFellerCompatibility.dropItem(player,dropped);
    }
    @Override
    public void removeBlock(long pos){
        BukkitConnector.blockData.removeBlock(block(pos));
    }
    @Override
    public void setBlock(long pos, IBlockDefinition definition){
        BukkitBlockDefinition target=(BukkitBlockDefinition)definition;
        Material material=target.type();
        if(material!=null)BukkitConnector.blockData.setMaterial(block(pos),material,target.material);
        if(target.appliesNbt(BukkitConnector.nbt))BukkitConnector.nbt.block(block(pos),target.mergeBlockNbt(BukkitConnector.nbt,BukkitConnector.nbt.block(block(pos))));
    }
    @Override
    public void dropItem(long pos, IItemConnector item){
        world.dropItemNaturally(block(pos).getLocation().add(0.5, 0.5, 0.5), ((BukkitItemConnector)item).getStack());
    }
    @Override
    public float getDayTime(){
        return world.getTime();
    }
    @Override
    public float getMoonPhase(){
        return (world.getFullTime()/24000)%8;
    }
    @Override
    public String getDimension(){
        String key=BukkitConnector.identifiers.dimensionKey(world);
        Identifiers.register(IdentifierType.DIMENSION,key,key,world.getName());
        return key;
    }
    @Override
    public String getBiome(long pos){
        return BukkitConnector.identifiers.biomeKey(block(pos).getBiome());
    }
    @Override
    public boolean matches(long pos, IBlockDefinition definition){
        if(definition instanceof BukkitBlockDefinition){
            BukkitBlockDefinition block = (BukkitBlockDefinition)definition;
            return block.matches(block(pos));
        }
        throw new AssertionError("Unsupported block definition: "+definition.getClass().getName());
    }
    @Override
    public BlockAxis getBlockAxis(long pos){
        return BukkitConnector.blockData.getBlockAxis(block(pos));
    }
    @Override
    public int getLeafDistance(long pos){
        return BukkitConnector.blockData.getLeafDistance(block(pos));
    }
}
