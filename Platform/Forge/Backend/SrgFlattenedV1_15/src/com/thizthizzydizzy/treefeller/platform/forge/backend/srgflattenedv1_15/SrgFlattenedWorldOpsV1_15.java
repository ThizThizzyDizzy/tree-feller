package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattenedv1_15;
import com.google.common.hash.Hashing;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.world.biome.IBiomeMagnifier;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldInfo;
public class SrgFlattenedWorldOpsV1_15 extends SrgFlattenedWorldOpsV1_16_1{
    private static Field entitiesByIdField;
    @Override protected boolean canHarvest(BlockState state, ItemStack tool){
        return state.func_185904_a().func_76229_l() || tool.func_150998_b(state);
    }
    @Override public ServerWorld overworld(MinecraftServer server){
        return server.func_71218_a(DimensionType.field_223227_a_);
    }
    @Override protected IBiomeMagnifier biomeMagnifier(ServerWorld level){
        return level.func_201675_m().func_186058_p().func_227176_e_();
    }
    @Override protected long obfuscatedSeed(ServerWorld level){
        return Hashing.sha256().hashLong(level.func_72905_C()).asLong();
    }
    @Override @SuppressWarnings("unchecked")
    public List<Entity> allEntities(ServerWorld level){
        try{
            if(entitiesByIdField==null){
                entitiesByIdField = ServerWorld.class.getDeclaredField("field_217498_x");
                entitiesByIdField.setAccessible(true);
            }
            Int2ObjectMap<Entity> map = (Int2ObjectMap<Entity>)entitiesByIdField.get(level);
            return new ArrayList<>(map.values());
        }catch(ReflectiveOperationException ex){
            throw new IllegalStateException("Cannot read ServerWorld entities", ex);
        }
    }
    @Override public void clearWeather(ServerWorld level){
        WorldInfo info = level.func_72912_H();
        info.func_76084_b(false);
        info.func_76080_g(0);
        info.func_76069_a(false);
        info.func_76090_f(0);
    }
    @Override public void setTimeOfDay(ServerWorld level, long ticks){
        level.func_72877_b(ticks);
    }
    @Override public boolean hasProperty(BlockState state, String name){
        for(IProperty<?> p : state.func_206871_b().keySet())if(p.func_177701_a().equals(name))return true;
        return false;
    }
    @Override public BlockState withBooleanProperty(BlockState state, String name, boolean value){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty){
                return state.func_206870_a((BooleanProperty)p, value);
            }
        }
        return state;
    }
    @Override public BlockState withIntProperty(BlockState state, String name, int value){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof IntegerProperty){
                return state.func_206870_a((IntegerProperty)p, value);
            }
        }
        return state;
    }
    @Override public boolean getBooleanProperty(BlockState state, String name, boolean fallback){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty){
                return state.func_177229_b((BooleanProperty)p);
            }
        }
        return fallback;
    }
    @Override public int getIntProperty(BlockState state, String name, int fallback){
        for(IProperty<?> p : state.func_206871_b().keySet()){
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
            IProperty<?> property = state.func_177230_c().func_176194_O().func_185920_a(pair[0].trim());
            if(property==null)throw new IllegalArgumentException("Unknown block state property: "+pair[0].trim());
            state = applyProp(state, property, pair[1].trim());
        }
        return state;
    }
    private static <T extends Comparable<T>> BlockState applyProp(BlockState state, IProperty<T> property, String value){
        return property.func_185929_b(value)
                .map(v -> state.func_206870_a(property, v))
                .orElseThrow(() -> new IllegalArgumentException("Invalid value "+value+" for property "+property.func_177701_a()));
    }
    @Override public Direction.Axis getAxis(BlockState state){
        if(!state.func_206871_b().containsKey(BlockStateProperties.field_208148_A))return null;
        return state.func_177229_b(BlockStateProperties.field_208148_A);
    }
    @Override public BlockState withAxis(BlockState state, Direction.Axis axis){
        if(axis==null||!state.func_206871_b().containsKey(BlockStateProperties.field_208148_A))return state;
        return state.func_206870_a(BlockStateProperties.field_208148_A, axis);
    }
}
