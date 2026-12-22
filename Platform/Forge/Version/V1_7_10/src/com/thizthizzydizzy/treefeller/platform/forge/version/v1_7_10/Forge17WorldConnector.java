package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.LongConsumer;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.ForgeHooks;
public class Forge17WorldConnector implements IWorldConnector{
    private static final Method CAN_SILK_HARVEST = blockMethod("canSilkHarvest", World.class, EntityPlayer.class, int.class, int.class, int.class, int.class);
    private static final Method SILK_DROP = declaredBlockMethod("func_149644_j", int.class);
    private static final Method GET_DROPS = blockMethod("getDrops", World.class, int.class, int.class, int.class, int.class, int.class);
    private static Method blockMethod(String name, Class<?>... params){
        try{return Block.class.getMethod(name, params);}
        catch(NoSuchMethodException ex){throw new ExceptionInInitializerError(ex);}
    }
    private static Method declaredBlockMethod(String name, Class<?>... params){
        try{
            Method m = Block.class.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        }catch(NoSuchMethodException ex){throw new ExceptionInInitializerError(ex);}
    }
    final WorldServer world;
    public Forge17WorldConnector(WorldServer world){this.world = world;}
    Block block(long pos){return world.func_147439_a(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));}
    int meta(long pos){return world.func_72805_g(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));}
    private byte[] blockNbt(long pos){
        TileEntity tile = world.func_147438_o(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        return Forge17Nbt.blockEntity(tile);
    }
    private void applyBlockNbt(long pos, byte[] bytes){
        TileEntity tile = world.func_147438_o(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        Forge17Nbt.blockEntity(tile, bytes);
    }
    @Override public String material(long pos){return Forge17Materials.resolveBlock(block(pos), meta(pos));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new Forge17Snapshot(block(pos), meta(pos)), blockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        Forge17Snapshot blockSnap = (Forge17Snapshot)(nbt==null ? snapshot : nbt.state);
        world.func_147465_d(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), blockSnap.block, blockSnap.meta, 2);
        if(nbt!=null && nbt.hasNbt())applyBlockNbt(pos, nbt.at(blockNbt(pos)));
    }
    @Override public boolean isAir(long pos){
        return block(pos)==Forge17Materials.block("minecraft:air").block;
    }
    @Override public boolean isPassable(long pos){
        Block b = block(pos);
        return b.func_149668_a(world, BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos))==null;
    }
    @Override public int minHeight(){return 0;}
    @Override public int maxHeight(){return 256;}
    @Override public void removeBlock(long pos){
        Forge17Materials.BlockEntry air = Forge17Materials.block("minecraft:air");
        world.func_147465_d(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), air.block, 0, 3);
    }
    @Override public boolean isUnchanged(long pos, BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos, BlockSnapshot expected){
        if(!isUnchanged(pos, expected))return false;
        removeBlock(pos);
        return true;
    }
    @Override public void setBlock(long pos, IBlockDefinition definition){
        Forge17BlockDefinition target = (Forge17BlockDefinition)definition;
        Block b = target.material==null ? block(pos) : target.entry().block;
        int m = target.material==null ? meta(pos) : target.entry().meta;
        if(target.persistent!=null && Forge17Materials.isLeaves(b)){
            m = target.persistent ? (m | 4) : (m & ~4);
        }
        world.func_147465_d(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos), b, m, 2);
        if(target.appliesNbt(Forge17Nbt.INSTANCE)){
            applyBlockNbt(pos, target.mergeBlockNbt(Forge17Nbt.INSTANCE, blockNbt(pos)));
        }
    }
    @Override @SuppressWarnings("unchecked")
    public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        List<IItemConnector> result = new ArrayList<>();
        int x = BlockPos.getX(pos), y = BlockPos.getY(pos), z = BlockPos.getZ(pos);
        Block b = block(pos);
        int m = meta(pos);
        Forge17ItemConnector item = (Forge17ItemConnector)tool;
        ItemStack stack = item==null ? null : item.stack;
        if(!b.func_149688_o().func_76229_l()
                && !(stack!=null && (stack.func_150998_b(b) || ForgeHooks.canToolHarvestBlock(b, m, stack))))return result;
        boolean silk = item!=null && item.enchantment("silk_touch")>0;
        int fortune = item==null ? 0 : item.enchantment("fortune");
        EntityPlayerMP sp = player instanceof Forge17PlayerConnector ? ((Forge17PlayerConnector)player).player : null;
        try{
            if(silk && Boolean.TRUE.equals(CAN_SILK_HARVEST.invoke(b, world, sp, x, y, z, m))){
                ItemStack silkDrop = (ItemStack)SILK_DROP.invoke(b, m);
                if(silkDrop!=null && silkDrop.field_77994_a>0){
                    result.add(new Forge17ItemConnector(silkDrop));
                }
                return result;
            }
            List<ItemStack> drops = (List<ItemStack>)GET_DROPS.invoke(b, world, x, y, z, m, fortune);
            if(drops!=null){
                for(ItemStack drop : drops){
                    if(drop!=null && drop.field_77994_a>0){
                        result.add(new Forge17ItemConnector(drop));
                    }
                }
            }
            return result;
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Failed to compute Forge 1.7.10 block drops", ex);
        }
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack src = ((Forge17ItemConnector)item).stack;
        if(src==null || src.field_77994_a<=0)return;
        int bx = BlockPos.getX(pos), bz = BlockPos.getZ(pos);
        world.func_72964_e(bx>>4, bz>>4).func_76630_e();
        EntityItem entity = new EntityItem(world, bx+0.5, BlockPos.getY(pos)+0.5, bz+0.5, src.func_77946_l());
        entity.field_145804_b = 10;
        Forge17Backend.internalChanges++;
        try{
            if(!world.func_72838_d(entity)){
                Forge17Backend.instance.connector.log("Failed to drop item at "+bx+","+BlockPos.getY(pos)+","+bz);
            }
        }
        finally{Forge17Backend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        EntityPlayerMP sp = ((Forge17PlayerConnector)player).player;
        Forge17Backend.internalChanges++;
        try{
            return TreeFellerForge.fireBlockBreak(world, sp, BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        }finally{
            Forge17Backend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return world.func_72820_D() % 24000L;}
    @Override public float getMoonPhase(){return (world.func_72820_D() / 24000L) % 8L;}
    @Override public String getDimension(){
        int dim = world.field_73011_w.field_76574_g;
        String key = dim==0 ? "minecraft:overworld" : dim==-1 ? "minecraft:the_nether" : dim==1 ? "minecraft:the_end" : "minecraft:dimension_"+dim;
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        BiomeGenBase biome = world.func_72807_a(BlockPos.getX(pos), BlockPos.getZ(pos));
        return Identifiers.resolve(IdentifierType.BIOME, Forge17Materials.biomeId(biome));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        Forge17BlockDefinition target = (Forge17BlockDefinition)definition;
        return target.matches(block(pos), meta(pos)) && (target.nbt==null || target.matchesNbt(Forge17Nbt.INSTANCE, blockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new Forge17Snapshot(block(pos), meta(pos)).axis();}
    @Override public int getLeafDistance(long pos){return -1;}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        Forge17Snapshot snap = (Forge17Snapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data);
        world.func_72964_e(BlockPos.getX(pos)>>4, BlockPos.getZ(pos)>>4);
        Forge17FallingBlock handle = new Forge17FallingBlock(world, pos, feetY, snap.block, snap.meta, velocity, impact, failed);
        Forge17Backend.instance.falling.put(handle.entity.func_110124_au(), handle);
        handle.keepAlive();
        if(!world.func_72838_d(handle.entity)){
            Forge17Backend.instance.falling.remove(handle.entity.func_110124_au());
            handle.impactReported = true;
            handle.entity.func_70106_y();
            failed.accept(pos);
        }
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return Forge17Effects.prepare(world, effect);
    }
}
