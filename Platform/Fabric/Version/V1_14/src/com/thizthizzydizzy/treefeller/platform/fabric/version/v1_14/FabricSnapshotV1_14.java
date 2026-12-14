package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockSnapshot;
import java.util.Locale;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
final class FabricSnapshotV1_14 implements BlockSnapshot{
    final class_2680 state;
    FabricSnapshotV1_14(class_2680 state){this.state = state;}
    static class_2769<?> property(class_2680 state, String name){
        return IntermediaryVersions.world.blockOf(state).method_9595().method_11663(name);
    }
    @Override public BlockAxis axis(){
        class_2769<?> prop = property(state, "axis");
        if(prop==null)return null;
        Object value = state.method_11654(prop);
        if(value==null)return null;
        String name = value.toString().toUpperCase(Locale.ROOT);
        if(name.equals("X"))return BlockAxis.X;
        if(name.equals("Y"))return BlockAxis.Y;
        if(name.equals("Z"))return BlockAxis.Z;
        return null;
    }
    @Override public BlockSnapshot withAxis(BlockAxis axis){
        if(axis==null)return this;
        class_2769<?> prop = property(state, "axis");
        if(prop==null)return this;
        return new FabricSnapshotV1_14(setProperty(state, prop, axis.name().toLowerCase(Locale.ROOT)));
    }
    static <T extends Comparable<T>> class_2680 setProperty(class_2680 state, class_2769<T> prop, String value){
        return IntermediaryVersions.world.setProperty(state, prop, value, false);
    }
    static Boolean getPersistent(class_2680 state){
        class_2769<?> prop = property(state, "persistent");
        if(prop==null)return null;
        Object val = state.method_11654(prop);
        return val instanceof Boolean ? (Boolean)val : null;
    }
    static class_2680 setPersistent(class_2680 state, boolean persistent){
        class_2769<?> prop = property(state, "persistent");
        if(prop==null)return state;
        return setProperty(state, prop, String.valueOf(persistent));
    }
    static int getLeafDistance(class_2680 state){
        class_2769<?> prop = property(state, "distance");
        if(prop==null)return -1;
        Object val = state.method_11654(prop);
        return val instanceof Integer ? (Integer)val : -1;
    }
    static class_2680 setLeafDistance(class_2680 state, int distance){
        class_2769<?> prop = property(state, "distance");
        if(prop==null)return state;
        return setProperty(state, prop, String.valueOf(Math.max(1, Math.min(7, distance))));
    }
    @Override public boolean matches(BlockSnapshot other){
        return other instanceof FabricSnapshotV1_14 && state.equals(((FabricSnapshotV1_14)other).state);
    }
}
