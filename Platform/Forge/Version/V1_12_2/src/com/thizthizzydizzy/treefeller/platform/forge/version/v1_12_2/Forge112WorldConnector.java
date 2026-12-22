package com.thizthizzydizzy.treefeller.platform.forge.version.v1_12_2;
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
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.ForgeHooks;
public class Forge112WorldConnector implements IWorldConnector{
    private static final Method CAN_SILK_HARVEST = blockMethod("canSilkHarvest", World.class, net.minecraft.util.math.BlockPos.class, IBlockState.class, EntityPlayer.class);
    private static final Method SILK_DROP = declaredBlockMethod("func_180643_i", IBlockState.class);
    private static final Method GET_DROPS = blockMethod("getDrops", IBlockAccess.class, net.minecraft.util.math.BlockPos.class, IBlockState.class, int.class);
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
    public Forge112WorldConnector(WorldServer world){this.world = world;}
    private static net.minecraft.util.math.BlockPos mcPos(long pos){
        return new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
    }
    Block block(long pos){return world.func_180495_p(mcPos(pos)).func_177230_c();}
    int meta(long pos){
        IBlockState s = world.func_180495_p(mcPos(pos));
        return s.func_177230_c().func_176201_c(s);
    }
    private byte[] blockNbt(long pos){
        TileEntity tile = world.func_175625_s(mcPos(pos));
        return Forge112Nbt.blockEntity(tile);
    }
    private void applyBlockNbt(long pos, byte[] bytes){
        TileEntity tile = world.func_175625_s(mcPos(pos));
        Forge112Nbt.blockEntity(tile, bytes);
    }
    @Override public String material(long pos){return Identifiers.resolve(IdentifierType.BLOCK, Forge112Materials.name(block(pos), meta(pos)));}
    @Override public BlockSnapshot snapshot(long pos){
        return new NbtBlockSnapshot(new Forge112Snapshot(block(pos), meta(pos)), blockNbt(pos));
    }
    @Override public void setBlock(long pos, BlockSnapshot snapshot){
        NbtBlockSnapshot nbt = snapshot instanceof NbtBlockSnapshot ? (NbtBlockSnapshot)snapshot : null;
        Forge112Snapshot blockSnap = (Forge112Snapshot)(nbt==null ? snapshot : nbt.state);
        world.func_180501_a(mcPos(pos), blockSnap.block.func_176203_a(blockSnap.meta), 2);
        if(nbt!=null && nbt.hasNbt())applyBlockNbt(pos, nbt.at(blockNbt(pos)));
    }
    @Override public boolean isAir(long pos){
        return block(pos)==Forge112Materials.block("minecraft:air").block;
    }
    @Override public boolean isPassable(long pos){
        net.minecraft.util.math.BlockPos p = mcPos(pos);
        return world.func_180495_p(p).func_185890_d(world, p)==Block.field_185506_k;
    }
    @Override public int minHeight(){return 0;}
    @Override public int maxHeight(){return 256;}
    @Override public void removeBlock(long pos){
        Forge112Materials.BlockEntry air = Forge112Materials.block("minecraft:air");
        world.func_180501_a(mcPos(pos), air.block.func_176223_P(), 3);
    }
    @Override public boolean isUnchanged(long pos, BlockSnapshot expected){return expected.matches(snapshot(pos));}
    @Override public boolean removeBlock(long pos, BlockSnapshot expected){
        if(!isUnchanged(pos, expected))return false;
        removeBlock(pos);
        return true;
    }
    @Override public void setBlock(long pos, IBlockDefinition definition){
        Forge112BlockDefinition target = (Forge112BlockDefinition)definition;
        Block b = target.material==null ? block(pos) : target.entry().block;
        int m = target.material==null ? meta(pos) : target.entry().meta;
        if(target.persistent!=null && Forge112Materials.isLeaves(b)){
            m = target.persistent ? (m | 4) : (m & ~4);
        }
        world.func_180501_a(mcPos(pos), b.func_176203_a(m), 2);
        if(target.appliesNbt(Forge112Nbt.INSTANCE)){
            applyBlockNbt(pos, target.mergeBlockNbt(Forge112Nbt.INSTANCE, blockNbt(pos)));
        }
    }
    @Override @SuppressWarnings("unchecked")
    public Collection<IItemConnector> getDrops(long pos, IItemConnector tool, IPlayerConnector player){
        List<IItemConnector> result = new ArrayList<>();
        net.minecraft.util.math.BlockPos p = mcPos(pos);
        IBlockState state = world.func_180495_p(p);
        Block b = state.func_177230_c();
        Forge112ItemConnector item = (Forge112ItemConnector)tool;
        ItemStack stack = item==null ? ItemStack.field_190927_a : item.stack;
        if(!state.func_185904_a().func_76229_l()
                && !(!stack.func_190926_b() && (stack.func_150998_b(state) || ForgeHooks.canToolHarvestBlock(world, p, stack))))return result;
        boolean silk = item!=null && item.enchantment("silk_touch")>0;
        int fortune = item==null ? 0 : item.enchantment("fortune");
        EntityPlayerMP sp = player instanceof Forge112PlayerConnector ? ((Forge112PlayerConnector)player).player : null;
        try{
            if(silk && Boolean.TRUE.equals(CAN_SILK_HARVEST.invoke(b, world, p, state, sp))){
                ItemStack silkDrop = (ItemStack)SILK_DROP.invoke(b, state);
                if(silkDrop!=null && !silkDrop.func_190926_b()){
                    result.add(new Forge112ItemConnector(silkDrop));
                }
                return result;
            }
            List<ItemStack> drops = (List<ItemStack>)GET_DROPS.invoke(b, world, p, state, fortune);
            if(drops!=null){
                for(ItemStack drop : drops){
                    if(drop!=null && !drop.func_190926_b()){
                        result.add(new Forge112ItemConnector(drop));
                    }
                }
            }
            return result;
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Failed to compute Forge 1.12 block drops", ex);
        }
    }
    @Override public void dropItem(long pos, IItemConnector item){
        ItemStack src = ((Forge112ItemConnector)item).stack;
        if(src==null || src.func_190916_E()<=0)return;
        int bx = BlockPos.getX(pos), bz = BlockPos.getZ(pos);
        world.func_72964_e(bx>>4, bz>>4).func_76630_e();
        EntityItem entity = new EntityItem(world, bx+0.5, BlockPos.getY(pos)+0.5, bz+0.5, src.func_77946_l());
        entity.func_174869_p();
        Forge112Backend.internalChanges++;
        try{
            if(!world.func_72838_d(entity)){
                Forge112Backend.instance.connector.log("Failed to drop item at "+bx+","+BlockPos.getY(pos)+","+bz);
            }
        }
        finally{Forge112Backend.internalChanges--;}
    }
    @Override public void dropItem(long pos, IItemConnector item, IPlayerConnector player){dropItem(pos, item);}
    @Override public boolean sendBlockBreakEvent(long pos, IPlayerConnector player){
        EntityPlayerMP sp = ((Forge112PlayerConnector)player).player;
        Forge112Backend.internalChanges++;
        try{
            return TreeFellerForge.fireBlockBreak(world, sp, mcPos(pos));
        }finally{
            Forge112Backend.internalChanges--;
        }
    }
    @Override public float getDayTime(){return world.func_72820_D() % 24000L;}
    @Override public float getMoonPhase(){return (world.func_72820_D() / 24000L) % 8L;}
    @Override public String getDimension(){
        int dim = world.field_73011_w.func_186058_p().func_186068_a();
        String key = dim==0 ? "minecraft:overworld" : dim==-1 ? "minecraft:the_nether" : dim==1 ? "minecraft:the_end" : "minecraft:dimension_"+dim;
        Identifiers.register(IdentifierType.DIMENSION, key, key);
        return key;
    }
    @Override public String getBiome(long pos){
        Biome biome = world.func_180494_b(new net.minecraft.util.math.BlockPos(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos)));
        return Identifiers.resolve(IdentifierType.BIOME, Forge112Materials.biomeId(biome));
    }
    @Override public boolean matches(long pos, IBlockDefinition definition){
        Forge112BlockDefinition target = (Forge112BlockDefinition)definition;
        return target.matches(block(pos), meta(pos)) && (target.nbt==null || target.matchesNbt(Forge112Nbt.INSTANCE, blockNbt(pos)));
    }
    @Override public BlockAxis getBlockAxis(long pos){return new Forge112Snapshot(block(pos), meta(pos)).axis();}
    @Override public int getLeafDistance(long pos){return -1;}
    @Override public FallingBlockHandle spawnFallingBlock(long pos,Double feetY, BlockSnapshot data, FallVector velocity, BiConsumer<Long, Float> impact, LongConsumer failed){
        Forge112Snapshot snap = (Forge112Snapshot)(data instanceof NbtBlockSnapshot ? ((NbtBlockSnapshot)data).state : data);
        world.func_72964_e(BlockPos.getX(pos)>>4, BlockPos.getZ(pos)>>4);
        Forge112FallingBlock handle = new Forge112FallingBlock(world, pos, feetY, snap.block, snap.meta, velocity, impact, failed);
        Forge112Backend.instance.falling.put(handle.entity.func_110124_au(), handle);
        handle.keepAlive();
        if(!world.func_72838_d(handle.entity)){
            Forge112Backend.instance.falling.remove(handle.entity.func_110124_au());
            handle.impactReported = true;
            handle.entity.func_70106_y();
            failed.accept(pos);
        }
        return handle;
    }
    @Override public LongConsumer prepareEffect(EffectConfiguration effect){
        return Forge112Effects.prepare(world, effect);
    }
}
