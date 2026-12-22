package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import com.flowpowered.math.vector.Vector3d;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import com.thizthizzydizzy.treefeller.core.connector.world.FallingBlockHandle;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import java.util.Collection;
import java.util.Collections;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockTypes;
import org.spongepowered.api.data.Transaction;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.event.SpongeEventFactory;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.cause.Cause;
import org.spongepowered.api.event.cause.EventContext;
import org.spongepowered.api.world.World;
public class SpongeWorldConnector implements IWorldConnector{
    final World world;
    public SpongeWorldConnector(World world){this.world=world;}
    BlockState block(long pos){return world.getBlock(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));}
    Vector3d vector(long pos){return new Vector3d(BlockPos.getX(pos)+.5,BlockPos.getY(pos)+.5,BlockPos.getZ(pos)+.5);}
    @Override public String material(long pos){return SpongeMaterials.identifier(block(pos));}
    @Override public BlockSnapshot snapshot(long pos){return new NbtBlockSnapshot(new SpongeSnapshot(block(pos)),SpongeNbt.block(this,pos));}
    @Override public void setBlock(long pos,BlockSnapshot snapshot){SpongeNativeBlocks.set(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),((SpongeSnapshot)(snapshot instanceof NbtBlockSnapshot?((NbtBlockSnapshot)snapshot).state:snapshot)).state);if(snapshot instanceof NbtBlockSnapshot){NbtBlockSnapshot nbt=(NbtBlockSnapshot)snapshot;if(nbt.hasNbt())SpongeNbt.block(this,pos,nbt.at(SpongeNbt.block(this,pos)));}}
    @Override public boolean isAir(long pos){return block(pos).getType()==BlockTypes.AIR;}
    @Override public boolean isPassable(long pos){return SpongeNativeBlocks.passable(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));}
    @Override public int minHeight(){return world.getBlockMin().getY();}
    @Override public int maxHeight(){return world.getBlockMax().getY()+1;}
    @Override public void removeBlock(long pos){SpongeNativeBlocks.set(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),BlockTypes.AIR.getDefaultState());}
    @Override public boolean isUnchanged(long pos,BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos,BlockSnapshot expected){if(!isUnchanged(pos,expected))return false;removeBlock(pos);return true;}
    @Override public void setBlock(long pos,IBlockDefinition definition){
        SpongeBlockDefinition target=(SpongeBlockDefinition)definition;
        BlockState state=target.material==null?block(pos):SpongeMaterials.block(target.material);
        if(target.persistent!=null)state=state.with(Keys.DECAYABLE,!target.persistent).orElse(state);
        SpongeNativeBlocks.set(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),state);
        if(target.appliesNbt(SpongeNbt.INSTANCE))SpongeNbt.block(this,pos,target.mergeBlockNbt(SpongeNbt.INSTANCE,SpongeNbt.block(this,pos)));
    }
    @Override public Collection<IItemConnector> getDrops(long pos,IItemConnector tool,IPlayerConnector player){
        return SpongeNativeDrops.drops(this,pos,(SpongeItemConnector)tool,(SpongePlayerConnector)player);
    }
    @Override public void dropItem(long pos,IItemConnector item){
        Entity entity=world.createEntity(EntityTypes.ITEM,vector(pos));entity.offer(Keys.REPRESENTED_ITEM,((SpongeItemConnector)item).stack.createSnapshot());TreeFellerSponge.internalChanges++;try{world.spawnEntity(entity);}finally{TreeFellerSponge.internalChanges--;}
    }
    @Override public void dropItem(long pos,IItemConnector item,IPlayerConnector player){dropItem(pos,item);}
    @Override public boolean sendBlockBreakEvent(long pos,IPlayerConnector player){
        org.spongepowered.api.block.BlockSnapshot original=world.createSnapshot(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));
        ChangeBlockEvent.Break event=SpongeEventFactory.createChangeBlockEventBreak(Cause.of(EventContext.empty(),((SpongePlayerConnector)player).player),Collections.singletonList(new Transaction<>(original,original.withState(BlockTypes.AIR.getDefaultState()))));
        TreeFellerSponge.internalChanges++;
        try{return !Sponge.getEventManager().post(event)&&event.getTransactions().get(0).isValid();}finally{TreeFellerSponge.internalChanges--;}
    }
    @Override public float getDayTime(){return world.getProperties().getWorldTime()%24000;}
    @Override public float getMoonPhase(){return (world.getProperties().getWorldTime()/24000)%8;}
    @Override public String getDimension(){return SpongeConnector.registerDimension(world);}
    @Override public String getBiome(long pos){return Identifiers.resolve(IdentifierType.BIOME,world.getBiome(BlockPos.getX(pos),0,BlockPos.getZ(pos)).getId());}
    @Override public boolean matches(long pos,IBlockDefinition definition){SpongeBlockDefinition target=(SpongeBlockDefinition)definition;return target.matches(block(pos))&&(target.nbt==null||target.matchesNbt(SpongeNbt.INSTANCE,SpongeNbt.block(this,pos)));}
    @Override public BlockAxis getBlockAxis(long pos){return new SpongeSnapshot(block(pos)).axis();}
    @Override public int getLeafDistance(long pos){return -1;}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY,BlockSnapshot data,FallVector velocity,BiConsumer<Long,Float> impact,LongConsumer failed){
        Entity entity=world.createEntity(EntityTypes.FALLING_BLOCK,feetY==null?vector(pos):new Vector3d(BlockPos.getX(pos)+.5,feetY,BlockPos.getZ(pos)+.5));
        entity.offer(Keys.FALLING_BLOCK_STATE,((SpongeSnapshot)(data instanceof NbtBlockSnapshot?((NbtBlockSnapshot)data).state:data)).state);entity.offer(Keys.CAN_DROP_AS_ITEM,false);entity.offer(Keys.FALLING_BLOCK_CAN_HURT_ENTITIES,false);
        entity.setVelocity(new Vector3d(velocity.x,velocity.y,velocity.z));
        SpongeFallingBlock handle=new SpongeFallingBlock(entity,impact,failed);
        TreeFellerSponge.instance.falling.put(entity.getUniqueId(),handle);
        handle.keepAlive();world.spawnEntity(entity);return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){return SpongeEffects.prepare(world,effect);}
}
