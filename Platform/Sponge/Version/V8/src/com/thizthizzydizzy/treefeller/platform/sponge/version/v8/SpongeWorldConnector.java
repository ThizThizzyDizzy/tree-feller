package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import org.spongepowered.api.block.transaction.BlockTransaction;
import org.spongepowered.api.block.transaction.Operations;
import org.spongepowered.math.vector.Vector3d;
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
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import java.util.Collection;
import java.util.Collections;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockTypes;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.event.SpongeEventFactory;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.Cause;
import org.spongepowered.api.event.EventContext;
import org.spongepowered.api.world.BlockChangeFlags;
import org.spongepowered.api.world.server.ServerWorld;
public class SpongeWorldConnector implements IWorldConnector{
    final ServerWorld world;
    public SpongeWorldConnector(ServerWorld world){this.world=world;}
    BlockState block(long pos){return world.block(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));}
    Vector3d vector(long pos){return new Vector3d(BlockPos.getX(pos)+.5,BlockPos.getY(pos)+.5,BlockPos.getZ(pos)+.5);}
    @Override public String material(long pos){return Identifiers.resolve(IdentifierType.BLOCK,SpongeMaterials.name(block(pos)));}
    @Override public BlockSnapshot snapshot(long pos){return new NbtBlockSnapshot(new SpongeSnapshot(block(pos)),SpongeNbt.block(this,pos));}
    @Override public void setBlock(long pos,BlockSnapshot snapshot){
        NbtBlockSnapshot nbt=snapshot instanceof NbtBlockSnapshot?(NbtBlockSnapshot)snapshot:null;
        SpongeSnapshot state=(SpongeSnapshot)(nbt==null?snapshot:nbt.state);
        world.setBlock(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),state.state,BlockChangeFlags.NONE.withNotifyClients(true));
        if(nbt!=null&&nbt.hasNbt())SpongeNbt.block(this,pos,nbt.at(SpongeNbt.block(this,pos)));
    }
    @Override public boolean isAir(long pos){return SpongeNativeDrops.air(world,pos);}
    @Override public boolean isPassable(long pos){return !material(pos).equals("minecraft:powder_snow")&&SpongeNativeDrops.passable(world,pos);}
    @Override public int minHeight(){return SpongeVersions.heights.min(world);}
    @Override public int maxHeight(){return SpongeVersions.heights.max(world);}
    @Override public void removeBlock(long pos){world.setBlock(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),BlockTypes.AIR.get().defaultState(),BlockChangeFlags.ALL);}
    @Override public boolean isUnchanged(long pos,BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos,BlockSnapshot expected){if(!isUnchanged(pos,expected))return false;removeBlock(pos);return true;}
    @Override public void setBlock(long pos,IBlockDefinition definition){
        SpongeBlockDefinition target=(SpongeBlockDefinition)definition;
        BlockState state=target.material==null?block(pos):SpongeMaterials.block(target.material);
        if(target.persistent!=null)state=state.with(Keys.IS_PERSISTENT,target.persistent).orElse(state);
        world.setBlock(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos),state,BlockChangeFlags.NONE.withNotifyClients(true));
        if(target.appliesNbt(SpongeNbt.INSTANCE))SpongeNbt.block(this,pos,target.mergeBlockNbt(SpongeNbt.INSTANCE,SpongeNbt.block(this,pos)));
    }
    @Override public Collection<IItemConnector> getDrops(long pos,IItemConnector tool,IPlayerConnector player){
        return SpongeVersions.loot.drops(world,pos,((SpongeItemConnector)tool).stack,((SpongePlayerConnector)player).player);
    }
    @Override public void dropItem(long pos,IItemConnector item){
        Entity entity=world.createEntity(EntityTypes.ITEM.get(),vector(pos));entity.offer(Keys.ITEM_STACK_SNAPSHOT,SpongeVersions.inventory.snapshot(((SpongeItemConnector)item).stack));TreeFellerSponge.internalChanges++;try{world.spawnEntity(entity);}finally{TreeFellerSponge.internalChanges--;}
    }
    @Override public void dropItem(long pos,IItemConnector item,IPlayerConnector player){dropItem(pos,item);}
    @Override public boolean sendBlockBreakEvent(long pos,IPlayerConnector player){
        org.spongepowered.api.block.BlockSnapshot original=world.createSnapshot(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));
        ChangeBlockEvent.All event=SpongeEventFactory.createChangeBlockEventAll(Cause.of(EventContext.empty(),((SpongePlayerConnector)player).player),Collections.singletonList(new BlockTransaction(original,original.withState(BlockTypes.AIR.get().defaultState()),Operations.BREAK.get())),world);
        TreeFellerSponge.internalChanges++;
        try{return !Sponge.eventManager().post(event)&&event.transactions().get(0).isValid();}finally{TreeFellerSponge.internalChanges--;}
    }
    @Override public float getDayTime(){return SpongeVersions.time.time(world)%24000;}
    @Override public float getMoonPhase(){return (SpongeVersions.time.time(world)/24000)%8;}
    @Override public String getDimension(){String key=world.key().formatted();Identifiers.register(IdentifierType.DIMENSION,key,key);return key;}
    @Override public String getBiome(long pos){return Identifiers.resolve(IdentifierType.BIOME,SpongeVersions.biomes.name(world,BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos)));}
    @Override public boolean matches(long pos,IBlockDefinition definition){SpongeBlockDefinition target=(SpongeBlockDefinition)definition;return target.matches(block(pos))&&(target.nbt==null||target.matchesNbt(SpongeNbt.INSTANCE,SpongeNbt.block(this,pos)));}
    @Override public BlockAxis getBlockAxis(long pos){return new SpongeSnapshot(block(pos)).axis();}
    @Override public int getLeafDistance(long pos){return block(pos).get(Keys.DECAY_DISTANCE).orElse(-1);}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY,BlockSnapshot data,FallVector velocity,BiConsumer<Long,Float> impact,LongConsumer failed){
        Entity entity=world.createEntity(EntityTypes.FALLING_BLOCK.get(),feetY==null?vector(pos):new Vector3d(BlockPos.getX(pos)+.5,feetY,BlockPos.getZ(pos)+.5));
        entity.offer(Keys.BLOCK_STATE,((SpongeSnapshot)(data instanceof NbtBlockSnapshot?((NbtBlockSnapshot)data).state:data)).state);entity.offer(Keys.CAN_DROP_AS_ITEM,false);entity.offer(Keys.CAN_HURT_ENTITIES,false);
        entity.offer(Keys.VELOCITY,new Vector3d(velocity.x,velocity.y,velocity.z));
        SpongeFallingBlock handle=new SpongeFallingBlock(entity,impact,failed);
        TreeFellerSponge.instance.falling.put(entity.uniqueId(),handle);
        handle.keepAlive();world.spawnEntity(entity);return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){return SpongeEffects.prepare(world,effect);}
}
