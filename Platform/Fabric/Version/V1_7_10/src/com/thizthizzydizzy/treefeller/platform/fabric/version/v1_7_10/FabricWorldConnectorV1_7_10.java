package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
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
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.nbt.NbtBlockSnapshot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.class_1069;
import net.minecraft.class_1071;
import net.minecraft.class_1170;
import net.minecraft.class_197;
import net.minecraft.class_226;
import net.minecraft.class_795;
import net.minecraft.class_798;
import net.minecraft.class_964;
public class FabricWorldConnectorV1_7_10 implements IWorldConnector{
    private static final Random RANDOM = new Random();
    final class_795 world;
    public FabricWorldConnectorV1_7_10(class_795 world){this.world = world;}
    class_197 block(long pos){return world.method_3774(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));}
    int meta(long pos){return world.method_3777(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));}
    private byte[] blockNbt(long pos){
        class_226 tile = world.method_3781(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        return FabricNbtV1_7_10.blockEntity(tile);
    }
    private void applyBlockNbt(long pos, byte[] bytes){
        class_226 tile = world.method_3781(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        FabricNbtV1_7_10.blockEntity(tile, bytes);
    }
    @Override public String material(long pos){return FabricMaterialsV1_7_10.resolveBlock(block(pos), meta(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new FabricSnapshotV1_7_10(block(pos), meta(pos)), blockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        FabricSnapshotV1_7_10 blockSnap = (FabricSnapshotV1_7_10)(nbt==null ? snapshot : nbt.state);
        world.method_4721(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), blockSnap.block, blockSnap.meta, 2);
        if(nbt!=null && nbt.hasNbt())applyBlockNbt(pos, nbt.at(blockNbt(pos)));
    }
    @Override public boolean isAir(long pos){
        return block(pos)==FabricMaterialsV1_7_10.block("minecraft:air").block;
    }
    @Override public boolean isPassable(long pos){
        class_197 b = block(pos);
        return b.method_454(world, BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos))==null;
    }
    @Override public int minHeight(){return 0;}
    @Override public int maxHeight(){return 256;}
    @Override public void removeBlock(long pos){
        FabricMaterialsV1_7_10.BlockEntry air = FabricMaterialsV1_7_10.block("minecraft:air");
        world.method_4721(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), air.block, 0, 3);
    }
    @Override public boolean isUnchanged(long pos, BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos, BlockSnapshot expected){
        if(!isUnchanged(pos, expected))return false;
        removeBlock(pos);
        return true;
    }
    @Override public void setBlock(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV1_7_10 target = (FabricBlockDefinitionV1_7_10)definition;
        class_197 b = target.material==null ? block(pos) : target.entry().block;
        int m = target.material==null ? meta(pos) : target.entry().meta;
        if(target.persistent!=null && FabricMaterialsV1_7_10.isLeaves(b)){
            m = target.persistent ? (m | 4) : (m & ~4);
        }
        world.method_4721(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), b, m, 2);
        if(target.appliesNbt(FabricNbtV1_7_10.INSTANCE)){
            applyBlockNbt(pos, target.mergeBlockNbt(FabricNbtV1_7_10.INSTANCE, blockNbt(pos)));
        }
    }
    @Override public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        List<IItemConnector> result = new ArrayList<>();
        class_197 b = block(pos);
        int m = meta(pos);
        FabricItemConnectorV1_7_10 item = (FabricItemConnectorV1_7_10)tool;
        boolean silk = item!=null && item.enchantment("silk_touch")>0;
        int fortune = item==null ? 0 : item.enchantment("fortune");
        if(silk){
            class_1069 blockItem = class_1069.method_6363(b);
            if(blockItem!=null){
                int dropMeta = FabricMaterialsV1_7_10.isLog(b) || FabricMaterialsV1_7_10.isLeaves(b) ? (m & 3) : m;
                result.add(new FabricItemConnectorV1_7_10(new class_1071(blockItem, 1, dropMeta)));
                return result;
            }
        }
        if(FabricMaterialsV1_7_10.isLeaves(b)){
            String leafName = FabricMaterialsV1_7_10.name(b, m);
            int saplingChance = leafName.equals("minecraft:jungle_leaves") ? 40 : 20;
            if(fortune>0)saplingChance = Math.max(10, saplingChance - (2<<fortune));
            if(RANDOM.nextInt(saplingChance)==0){
                class_1069 dropped = b.method_398(m, RANDOM, fortune);
                if(dropped!=null){
                    result.add(new FabricItemConnectorV1_7_10(new class_1071(dropped, 1, b.method_431(m))));
                }
            }
            if(leafName.equals("minecraft:oak_leaves") || leafName.equals("minecraft:dark_oak_leaves")){
                int appleChance = 200;
                if(fortune>0)appleChance = Math.max(40, appleChance - (10<<fortune));
                if(RANDOM.nextInt(appleChance)==0){
                    result.add(new FabricItemConnectorV1_7_10(FabricMaterialsV1_7_10.item("minecraft:apple")));
                }
            }
            return result;
        }
        int count = b.method_397(fortune, RANDOM);
        for(int i = 0; i<count; i++){
            class_1069 dropped = b.method_398(m, RANDOM, fortune);
            if(dropped!=null){
                result.add(new FabricItemConnectorV1_7_10(new class_1071(dropped, 1, b.method_431(m))));
            }
        }
        return result;
    }
    @Override public void dropItem(long pos, IItemConnector item){
        class_1071 src = ((FabricItemConnectorV1_7_10)item).stack;
        if(src==null || src.field_4376<=0)return;
        int bx = BlockPos.getX(pos), bz = BlockPos.getZ(pos);
        world.method_3688(bx>>4, bz>>4);
        class_964 entity = new class_964(world, bx+0.5, BlockPos.getY(pos)+0.5, bz+0.5, src.method_3442());
        entity.field_3894 = 10;
        FabricBackendV1_7_10.internalChanges++;
        try{
            if(!world.method_3686(entity)){
                FabricBackendV1_7_10.instance.connector.log("Failed to drop item at "+bx+","+BlockPos.getY(pos)+","+bz);
            }
        }
        finally{FabricBackendV1_7_10.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        class_798 sp = ((FabricPlayerConnectorV1_7_10)player).player;
        for(FabricBackendV1_7_10.BreakHook hook : FabricBackendV1_7_10.instance.breakHooks){
            if(!hook.allow(world, sp, BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)))return false;
        }
        return true;
    }
    @Override public float getDayTime(){return world.method_3583() % 24000L;}
    @Override public float getMoonPhase(){return (world.method_3583() / 24000L) % 8L;}
    @Override public String getDimension(){
        int dim = world.field_4558.field_4791;
        String key = dim==0 ? "minecraft:overworld" : dim==-1 ? "minecraft:the_nether" : dim==1 ? "minecraft:the_end" : "minecraft:dimension_"+dim;
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        class_1170 biome = world.a(BlockPos.getX(pos), BlockPos.getZ(pos));
        return Identifiers.resolve(IdentifierType.BIOME, FabricMaterialsV1_7_10.biomeId(biome));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        FabricBlockDefinitionV1_7_10 target = (FabricBlockDefinitionV1_7_10)definition;
        return target.matches(block(pos), meta(pos)) && (target.nbt==null || target.matchesNbt(FabricNbtV1_7_10.INSTANCE, blockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new FabricSnapshotV1_7_10(block(pos), meta(pos)).axis();}
    @Override public int getLeafDistance(long pos){return -1;}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        FabricSnapshotV1_7_10 snap = (FabricSnapshotV1_7_10)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data);
        world.method_3688(BlockPos.getX(pos)>>4, BlockPos.getZ(pos)>>4);
        FabricFallingBlockV1_7_10 handle = new FabricFallingBlockV1_7_10(world, pos, feetY, snap.block, snap.meta, velocity, impact, failed);
        FabricBackendV1_7_10.instance.falling.put(handle.entity.method_6099(), handle);
        handle.keepAlive();
        if(!world.method_3686(handle.entity)){
            FabricBackendV1_7_10.instance.falling.remove(handle.entity.method_6099());
            handle.impactReported = true;
            handle.entity.method_2563();
            failed.accept(pos);
        }
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return FabricEffectsV1_7_10.prepare(world, effect);
    }
}
