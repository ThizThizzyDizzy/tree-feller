package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.Property;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IBiomeMagnifier;
import net.minecraft.world.biome.BiomeContainer;
import net.minecraft.world.biome.BiomeManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.server.ServerWorld;
public class SrgFlattenedWorldOpsV1_16 implements SrgFlattenedWorldOps{
    private static Field biomeArrayField;
    private static Field intRuleValueField;
    @Override public int minHeight(ServerWorld level){return 0;}
    @Override public int maxHeight(ServerWorld level){return 256;}
    @Override public ServerWorld overworld(MinecraftServer server){return server.func_241755_D_();}
    protected Registry<Biome> biomeRegistry(ServerWorld level){
        return level.func_241828_r().func_243612_b(Registry.field_239720_u_);
    }
    @Override public String getBiome(ServerWorld level, BlockPos pos){
        ResourceLocation id = biomeRegistry(level).func_177774_c(level.func_226691_t_(pos));
        return id==null ? "minecraft:plains" : id.toString();
    }
    @Override public void setBiome(ServerWorld level, int x, int y, int z, String biomeId){
        Biome biome = biomeRegistry(level).func_82594_a(new ResourceLocation(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        writeBiomeContainer(level, x, y, z, biome);
    }
    protected IBiomeMagnifier biomeMagnifier(ServerWorld level){
        return level.func_230315_m_().func_227176_e_();
    }
    protected long obfuscatedSeed(ServerWorld level){
        return BiomeManager.func_235200_a_(level.func_72905_C());
    }
    protected void writeBiomeContainer(ServerWorld level, int x, int y, int z, Biome biome){
        int[] quart = new int[3];
        biomeMagnifier(level).func_225532_a_(obfuscatedSeed(level), x, y, z, (bx, by, bz) -> {
            quart[0] = bx;
            quart[1] = by;
            quart[2] = bz;
            return biome;
        });
        Chunk chunk = level.func_212866_a_(quart[0]>>2, quart[2]>>2);
        BiomeContainer container = chunk.func_225549_i_();
        if(container==null)return;
        try{
            if(biomeArrayField==null){
                biomeArrayField = BiomeContainer.class.getDeclaredField("field_227054_f_");
                biomeArrayField.setAccessible(true);
            }
            Biome[] biomes = (Biome[])biomeArrayField.get(container);
            int qx = quart[0] & 3;
            int qy = Math.max(0, Math.min(63, quart[1]));
            int qz = quart[2] & 3;
            biomes[(qy<<4) | (qz<<2) | qx] = biome;
            chunk.func_76630_e();
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot update BiomeContainer", ex);
        }
    }
    @Override public IParticleData dustParticle(int r, int g, int b, float scale){
        return new RedstoneParticleData(r/255f, g/255f, b/255f, scale);
    }
    @Override @SuppressWarnings("unchecked")
    public IParticleData itemParticle(ParticleType<?> type, ItemStack stack){
        return new ItemParticleData((ParticleType<ItemParticleData>)type, stack);
    }
    @Override @SuppressWarnings("unchecked")
    public IParticleData blockParticle(ParticleType<?> type, BlockState state){
        return new BlockParticleData((ParticleType<BlockParticleData>)type, state);
    }
    @Override public void sendParticles(ServerWorld level, IParticleData effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        level.func_195598_a(effect, x, y, z, count, dx, dy, dz, speed);
    }
    @Override public void playSound(ServerWorld level, double x, double y, double z, SoundEvent sound, float volume, float pitch){
        level.func_184148_a(null, x, y, z, sound, SoundCategory.BLOCKS, volume, pitch);
    }
    @Override public void createExplosion(ServerWorld level, double x, double y, double z, float power, boolean fire){
        level.func_217398_a(null, x, y, z, power, fire, Explosion.Mode.BREAK);
    }
    @Override public List<Entity> allEntities(ServerWorld level){
        List<Entity> out = new ArrayList<>();
        level.func_241136_z_().forEach(out::add);
        return out;
    }
    @Override public List<ItemStack> getDrops(BlockState state, ServerWorld level, BlockPos pos, TileEntity be, ServerPlayerEntity player, ItemStack tool){
        if(!canHarvest(state, tool))return Collections.emptyList();
        return Block.func_220077_a(state, level, pos, be, player, tool);
    }
    protected boolean canHarvest(BlockState state, ItemStack tool){
        return !state.func_235783_q_() || tool.func_150998_b(state);
    }
    @Override public int getRandomTickSpeed(ServerWorld level){
        return level.func_82736_K().func_223592_c(GameRules.field_223610_m);
    }
    @Override public void setRandomTickSpeed(MinecraftServer server, ServerWorld level, int value){
        GameRules.IntegerValue rule = level.func_82736_K().func_223585_a(GameRules.field_223610_m);
        try{
            if(intRuleValueField==null){
                intRuleValueField = GameRules.IntegerValue.class.getDeclaredField("field_223566_a");
                intRuleValueField.setAccessible(true);
            }
            intRuleValueField.setInt(rule, value);
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot set randomTickSpeed", ex);
        }
    }
    @Override public boolean getMobSpawning(ServerWorld level){
        return level.func_82736_K().func_223586_b(GameRules.field_223601_d);
    }
    @Override public void setMobSpawning(MinecraftServer server, ServerWorld level, boolean value){
        level.func_82736_K().func_223585_a(GameRules.field_223601_d).func_223570_a(value, server);
    }
    @Override public boolean getDaylightCycle(ServerWorld level){
        return level.func_82736_K().func_223586_b(GameRules.field_223607_j);
    }
    @Override public void setDaylightCycle(MinecraftServer server, ServerWorld level, boolean value){
        level.func_82736_K().func_223585_a(GameRules.field_223607_j).func_223570_a(value, server);
    }
    @Override public void clearWeather(ServerWorld level){
        level.func_241113_a_(6000, 0, false, false);
    }
    @Override public void setTimeOfDay(ServerWorld level, long ticks){
        level.func_241114_a_(ticks);
    }
    @Override public long getTimeOfDay(ServerWorld level){
        return level.func_72820_D();
    }
    @Override public void setBlockNoPhysics(ServerWorld level, BlockPos pos, BlockState state){
        if(state.func_177230_c() instanceof FallingBlock){
            BlockState placeholder = Blocks.field_150348_b.func_176223_P();
            level.func_180501_a(pos, placeholder, 2 | 16);
            Chunk chunk = level.func_212866_a_(pos.func_177958_n()>>4, pos.func_177952_p()>>4);
            int idx = pos.func_177956_o()>>4;
            ChunkSection[] sections = chunk.func_76587_i();
            if(idx>=0 && idx<sections.length && sections[idx]!=null){
                sections[idx].func_222629_a(pos.func_177958_n() & 15, pos.func_177956_o() & 15, pos.func_177952_p() & 15, state);
                chunk.func_177427_f(true);
                level.func_184138_a(pos, placeholder, state, 2);
                return;
            }
        }
        level.func_180501_a(pos, state, 2 | 16);
    }
    @Override public boolean isClientSide(ServerWorld level){return level.field_72995_K;}
    @Override public boolean hasProperty(BlockState state, String name){
        for(Property<?> p : state.func_235904_r_())if(p.func_177701_a().equals(name))return true;
        return false;
    }
    @Override public BlockState withBooleanProperty(BlockState state, String name, boolean value){
        for(Property<?> p : state.func_235904_r_()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty){
                return state.func_206870_a((BooleanProperty)p, value);
            }
        }
        return state;
    }
    @Override public BlockState withIntProperty(BlockState state, String name, int value){
        for(Property<?> p : state.func_235904_r_()){
            if(p.func_177701_a().equals(name) && p instanceof IntegerProperty){
                return state.func_206870_a((IntegerProperty)p, value);
            }
        }
        return state;
    }
    @Override public boolean getBooleanProperty(BlockState state, String name, boolean fallback){
        for(Property<?> p : state.func_235904_r_()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty){
                return state.func_177229_b((BooleanProperty)p);
            }
        }
        return fallback;
    }
    @Override public int getIntProperty(BlockState state, String name, int fallback){
        for(Property<?> p : state.func_235904_r_()){
            if(p.func_177701_a().equals(name) && p instanceof IntegerProperty){
                return state.func_177229_b((IntegerProperty)p);
            }
        }
        return fallback;
    }
    @Override public BlockState applyStateProperties(BlockState state, String spec){
        for(String part : spec.split(",")){
            String[] pair = part.split("=", 2);
            if(pair.length!=2)continue;
            Property<?> property = state.func_177230_c().func_176194_O().func_185920_a(pair[0].trim());
            if(property==null)throw new IllegalArgumentException("Unknown block state property: "+pair[0].trim());
            state = applyProp(state, property, pair[1].trim());
        }
        return state;
    }
    private static <T extends Comparable<T>> BlockState applyProp(BlockState state, Property<T> property, String value){
        return property.func_185929_b(value)
                .map(v -> state.func_206870_a(property, v))
                .orElseThrow(() -> new IllegalArgumentException("Invalid value "+value+" for property "+property.func_177701_a()));
    }
    @Override public Direction.Axis getAxis(BlockState state){
        if(!state.func_235901_b_(BlockStateProperties.field_208148_A))return null;
        return state.func_177229_b(BlockStateProperties.field_208148_A);
    }
    @Override public BlockState withAxis(BlockState state, Direction.Axis axis){
        if(axis==null||!state.func_235901_b_(BlockStateProperties.field_208148_A))return state;
        return state.func_206870_a(BlockStateProperties.field_208148_A, axis);
    }
}
