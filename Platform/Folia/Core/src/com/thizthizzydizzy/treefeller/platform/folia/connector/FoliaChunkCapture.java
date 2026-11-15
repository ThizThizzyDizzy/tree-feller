package com.thizthizzydizzy.treefeller.platform.folia.connector;
import org.bukkit.block.Block;
import com.thizthizzydizzy.treefeller.core.connector.world.*;
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitConnector;
import com.thizthizzydizzy.treefeller.platform.bukkit.connector.version.v1_13.BukkitBlockDataConnectorV1_13;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
/** Immutable native read view. Acquisition and validation run on the chunk's owning thread. */
final class FoliaChunkCapture{
    final World world;
    final int chunkX,chunkZ;
    private final ChunkSnapshot snapshot;
    private final FoliaChunkCapture beforeBreak;
    private final Map<Long,byte[]> nbt=new HashMap<>();
    private final Set<Long> read=new HashSet<>(),readNbt=new HashSet<>();
    private final byte[] empty=BukkitConnector.nbt.parse("{}");
    FoliaChunkCapture(World world,int chunkX,int chunkZ){
        this(world,chunkX,chunkZ,null);
    }
    FoliaChunkCapture(World world,int chunkX,int chunkZ,FoliaChunkCapture beforeBreak){
        this.world=world;this.chunkX=chunkX;this.chunkZ=chunkZ;
        this.beforeBreak=beforeBreak;
        Chunk chunk=world.getChunkAt(chunkX,chunkZ);
        snapshot=chunk.getChunkSnapshot(false,true,false);
        for(BlockState state:chunk.getTileEntities()){
            long pos=BlockPos.toPos(state.getX(),state.getY(),state.getZ());
            nbt.put(pos,BukkitConnector.nbt.block(state.getBlock()));
        }
    }
    BlockData data(long pos){
        if(BlockPos.getY(pos)<world.getMinHeight()||BlockPos.getY(pos)>=world.getMaxHeight())return Material.AIR.createBlockData();
        read.add(pos);
        int x=BlockPos.getX(pos)&15,y=BlockPos.getY(pos),z=BlockPos.getZ(pos)&15;
        BlockData data=snapshot.getBlockData(x,y,z);
        if(beforeBreak!=null&&data instanceof Leaves){
            BlockData original=beforeBreak.snapshot.getBlockData(x,y,z);
            if(original instanceof Leaves&&original.getMaterial()==data.getMaterial()
                    &&((Leaves)original).isPersistent()==((Leaves)data).isPersistent()){
                data=data.clone();
                ((Leaves)data).setDistance(((Leaves)original).getDistance());
            }
        }
        return data;
    }
    byte[] nbt(long pos){read.add(pos);readNbt.add(pos);return nbt.getOrDefault(pos,empty);}
    String biome(long pos){read.add(pos);return snapshot.getBiome(BlockPos.getX(pos)&15,BlockPos.getY(pos),BlockPos.getZ(pos)&15).name();}
    BlockSnapshot block(long pos){return new NbtBlockSnapshot(BukkitBlockDataConnectorV1_13.snapshotData(data(pos)),nbt(pos));}
    boolean unchanged(Long original){
        for(long pos:read){
            Block block=world.getBlockAt(BlockPos.getX(pos),BlockPos.getY(pos),BlockPos.getZ(pos));
            if(original!=null&&pos==original){if(!block.getType().name().endsWith("AIR"))return false;continue;}
            if(!BukkitBlockDataConnectorV1_13.matchesCapturedData(snapshot.getBlockData(BlockPos.getX(pos)&15,BlockPos.getY(pos),BlockPos.getZ(pos)&15),block.getBlockData()))return false;
            if(readNbt.contains(pos)&&!Arrays.equals(BukkitConnector.nbt.block(block),nbt.getOrDefault(pos,empty)))return false;
        }
        return true;
    }
}
