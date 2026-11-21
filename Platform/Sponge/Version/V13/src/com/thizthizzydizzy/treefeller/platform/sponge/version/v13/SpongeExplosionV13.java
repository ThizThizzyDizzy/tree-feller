package com.thizthizzydizzy.treefeller.platform.sponge.version.v13;
import com.thizthizzydizzy.treefeller.platform.sponge.version.v8.SpongeExplosion;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.api.world.explosion.Explosion;
import org.spongepowered.api.world.server.ServerLocation;
/** Sponge 1.21.2 passes an immutable event result to Minecraft's in-place shuffle. */
public final class SpongeExplosionV13 implements SpongeExplosion{
    @Override public Explosion create(ServerLocation location,float power,boolean fire){
        return (Explosion)(Object)new MutableExplosion((ServerLevel)location.world(),new Vec3(location.x(),location.y(),location.z()),power,fire);
    }
    private static final class MutableExplosion extends ServerExplosion{
        private static final Field BLOCKS,SMOKE;
        private final boolean causesFire;
        private static final Method INTERACT,FIRE;
        static{
            try{
                BLOCKS=ServerExplosion.class.getDeclaredField("impl$affectedBlocks");BLOCKS.setAccessible(true);
                SMOKE=ServerExplosion.class.getDeclaredField("impl$shouldPlaySmoke");SMOKE.setAccessible(true);
                INTERACT=ServerExplosion.class.getDeclaredMethod("interactWithBlocks",List.class);INTERACT.setAccessible(true);
                FIRE=ServerExplosion.class.getDeclaredMethod("createFire",List.class);FIRE.setAccessible(true);
            }catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}
        }
        MutableExplosion(ServerLevel world,Vec3 center,float power,boolean fire){
            super(world,null,null,null,center,power,fire,net.minecraft.world.level.Explosion.BlockInteraction.DESTROY);
            causesFire=fire;
            try{SMOKE.setBoolean(this,true);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
        }
        @Override public void explode(){
            try{super.explode();}
            catch(UnsupportedOperationException failure){
                boolean shuffle=false;
                for(StackTraceElement frame:failure.getStackTrace())if(frame.getClassName().equals("net.minecraft.Util")&&frame.getMethodName().equals("shuffle"))shuffle=true;
                if(!shuffle)throw failure;
                // No block has been processed yet: shuffle precedes the interaction loop.
                // Resume only that unfinished part, preserving the already fired event and damage.
                try{
                    List<?> original=(List<?>)BLOCKS.get(this);
                    if(original==null||!original.getClass().getName().startsWith("java.util.ImmutableCollections$"))throw failure;
                    List<?> mutable=new ArrayList<>(original);BLOCKS.set(this,mutable);
                    INTERACT.invoke(this,mutable);if(causesFire)FIRE.invoke(this,mutable);
                }catch(InvocationTargetException ex){
                    Throwable cause=ex.getCause();
                    if(cause instanceof RuntimeException)throw (RuntimeException)cause;
                    if(cause instanceof Error)throw (Error)cause;
                    throw new IllegalStateException("Cannot complete Sponge explosion",cause);
                }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot repair Sponge explosion block list",ex);}
            }
        }
    }
}
