package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.class_1277;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1702;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2168;
import net.minecraft.class_2338;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2535;
import net.minecraft.class_2556;
import net.minecraft.class_2561;
import net.minecraft.class_2585;
import net.minecraft.class_2626;
import net.minecraft.class_2635;
import net.minecraft.class_2664;
import net.minecraft.class_2675;
import net.minecraft.class_2680;
import net.minecraft.class_2767;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3244;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_3917;
import net.minecraft.class_747;
import net.minecraft.server.MinecraftServer;
public class IntermediaryPlayerOpsV1_14 implements IntermediaryPlayerOps{
    private static final Field SATURATION_FIELD = declaredField(class_1702.class, "field_7753");
    private static final Field EXHAUSTION_FIELD = declaredField(class_1702.class, "field_7752");
    private static final Field CHANNEL_FIELD = declaredField(class_2535.class, "field_11651");
    private static final Field BLOCK_UPDATE_STATE = declaredField(class_2626.class, "field_12051");
    private static final Field PARTICLE_X = declaredField(class_2675.class, "field_12258");
    private static final Field PARTICLE_Y = declaredField(class_2675.class, "field_12257");
    private static final Field PARTICLE_Z = declaredField(class_2675.class, "field_12256");
    private static final Field PARTICLE_DX = declaredField(class_2675.class, "field_12255");
    private static final Field PARTICLE_DY = declaredField(class_2675.class, "field_12252");
    private static final Field PARTICLE_DZ = declaredField(class_2675.class, "field_12251");
    private static final Field PARTICLE_SPEED = declaredField(class_2675.class, "field_12260");
    private static final Field PARTICLE_COUNT = declaredField(class_2675.class, "field_12253");
    private static final Field PARTICLE_EFFECT = declaredField(class_2675.class, "field_12259");
    private static final Field DUST_R = declaredField(class_2390.class, "field_11187");
    private static final Field DUST_G = declaredField(class_2390.class, "field_11186");
    private static final Field DUST_B = declaredField(class_2390.class, "field_11185");
    private static final Field DUST_SCALE = declaredField(class_2390.class, "field_11184");
    private static final Field BLOCK_PARTICLE_STATE = declaredField(class_2388.class, "field_11182");
    protected static final Field ITEM_PARTICLE_STACK = declaredField(class_2392.class, "field_11192");
    private static final Field SOUND_EVENT = declaredField(class_2767.class, "field_12661");
    private static final Field SOUND_CAT = declaredField(class_2767.class, "field_12660");
    private static final Field SOUND_X = declaredField(class_2767.class, "field_12659");
    private static final Field SOUND_Y = declaredField(class_2767.class, "field_12658");
    private static final Field SOUND_Z = declaredField(class_2767.class, "field_12657");
    private static final Field SOUND_VOL = declaredField(class_2767.class, "field_12656");
    private static final Field SOUND_PITCH = declaredField(class_2767.class, "field_12662");
    private static final Field EXPLODE_X = declaredField(class_2664.class, "field_12180");
    private static final Field EXPLODE_Y = declaredField(class_2664.class, "field_12178");
    private static final Field EXPLODE_Z = declaredField(class_2664.class, "field_12177");
    private static final Field EXPLODE_BLOCKS = declaredField(class_2664.class, "field_12181");
    protected static Field declaredField(Class<?> owner, String name){
        try{
            Field f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }catch(NoSuchFieldException ex){
            return null;
        }
    }
    protected static Object getField(Field f, Object target){
        try{return f.get(target);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public class_1661 inventory(class_3222 player){return player.field_7514;}
    @Override public class_2561 literal(String text){return new class_2585(text);}
    @Override public String textString(class_2561 text){return text==null ? "" : text.method_10851();}
    @Override public void sendMessage(class_3222 player, String message, boolean actionBar){
        player.method_7353(literal(message), actionBar);
    }
    @Override public class_1934 gameMode(class_3222 player){return player.field_13974.method_14257();}
    @Override public void setGameMode(class_3222 player, class_1934 mode){player.method_7336(mode);}
    @Override public FallVector entityPos(class_1297 entity){
        class_243 p = entity.method_19538();
        return new FallVector(p.field_1352, p.field_1351, p.field_1350);
    }
    @Override public FallVector entityVelocity(class_1297 entity){
        class_243 v = entity.method_18798();
        return new FallVector(v.field_1352, v.field_1351, v.field_1350);
    }
    @Override public void setEntityVelocity(class_1297 entity, double vx, double vy, double vz){
        entity.method_18800(vx, vy, vz);
    }
    @Override public boolean isOnGround(class_1297 entity){return entity.field_5952;}
    @Override public double getFallDistance(class_1297 entity){return entity.field_6017;}
    @Override public void setFallDistance(class_1297 entity, double distance){entity.field_6017 = (float)distance;}
    @Override public boolean isEntityRemoved(class_1297 entity){return entity.field_5988;}
    @Override public void removeEntity(class_1297 entity){entity.method_5650();}
    @Override public void setEntityPos(class_1297 entity, double x, double y, double z){entity.method_5814(x, y, z);}
    @Override public void damageEntity(class_3218 world, class_1309 target, float damage){
        target.method_5643(class_1282.field_5850, damage);
    }
    @Override public void setSaturation(class_3222 player, float saturation){
        try{SATURATION_FIELD.setFloat(player.method_7344(), saturation);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public void setExhaustion(class_3222 player, float exhaustion){
        try{EXHAUSTION_FIELD.setFloat(player.method_7344(), exhaustion);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public float getExhaustion(class_3222 player){
        try{return EXHAUSTION_FIELD.getFloat(player.method_7344());}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    @Override public boolean isOperator(MinecraftServer server, class_3222 player){
        return server.method_3760().method_14569(player.method_7334());
    }
    @Override public class_3218 playerWorld(class_3222 player){return player.method_14220();}
    @Override public void sendBlockChange(class_3222 player, class_2338 pos, class_2680 state){
        class_2626 packet = new class_2626(playerWorld(player), pos);
        try{BLOCK_UPDATE_STATE.set(packet, state);}
        catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
        player.field_13987.method_14364(packet);
    }
    protected static void closeReplacedControlMenu(class_3222 player, class_1277 previous){
        // Keep the client in its current screen until the open packet replaces it.
        if(previous!=null && player.field_7512 instanceof class_1707
                && ((class_1707)player.field_7512).method_7629()==previous)player.method_14247();
    }
    @Override public void openControlMenu(class_3222 player, Screen screen, class_1277 container, class_1277 previous, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        closeReplacedControlMenu(player, previous);
        player.method_17355(new class_747((syncId, inv, p) -> new class_1707(menuType(screen.size), syncId, inv, container, screen.size/9){
            @Override public class_1799 method_7593(int slotId, int clickData, class_1713 actionType, class_1657 clickingPlayer){
                controlClick(screen.size, slotId, clickData, actionType, onClick);
                return class_1799.field_8037;
            }
            @Override public class_1799 method_7601(class_1657 p2, int index){return class_1799.field_8037;}
            @Override public void method_7595(class_1657 p2){
                super.method_7595(p2);
                onClose.run();
            }
        }, literal(screen.title)));
    }
    protected static class_3917<class_1707> menuType(int size){
        switch(size){
            case 9:return class_3917.field_18664;
            case 18:return class_3917.field_18665;
            case 27:return class_3917.field_17326;
            case 36:return class_3917.field_18666;
            case 45:return class_3917.field_18667;
            default:return class_3917.field_17327;
        }
    }
    protected static void controlClick(int size, int slot, int button, class_1713 action, BiConsumer<Integer, Screen.Click> onClick){
        if(slot>=0 && slot<size && (action==class_1713.field_7790||action==class_1713.field_7794) && (button==0||button==1)){
            onClick.accept(slot, Screen.Click.of(button==1, action==class_1713.field_7794));
        }
    }
    @Override public void closeScreen(class_3222 player){player.method_7346();}
    @Override public boolean isViewingInventory(class_3222 player){return player.field_7512!=player.field_7498;}
    @Override public Channel channel(class_3222 player){
        return (Channel)getField(CHANNEL_FIELD, player.field_13987.field_14127);
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(observeChatPacket(value, sink))return;
        if(value instanceof class_2767){
            observeSoundPacket(value, sink);
            return;
        }
        if(value instanceof class_2675){
            observeParticlePacket(value, sink);
            return;
        }
        if(value instanceof class_2664){
            observeExplosionPacket(value, sink);
        }
    }
    protected boolean observeChatPacket(Object value, PacketSink sink){
        return LegacyChatPacketHelper.observe(value, sink);
    }
    private static final class LegacyChatPacketHelper{
        private static final Field CHAT_TEXT = declaredField(class_2635.class, "field_12112");
        private static final Field CHAT_LOC = declaredField(class_2635.class, "field_12113");
        static boolean observe(Object value, PacketSink sink){
            if(!(value instanceof class_2635))return false;
            class_2561 text = (class_2561)getField(CHAT_TEXT, value);
            class_2556 loc = (class_2556)getField(CHAT_LOC, value);
            if(text!=null)sink.message(new MessageObservation(loc==class_2556.field_11733, text.method_10851()));
            return true;
        }
    }
    protected void observeSoundPacket(Object value, PacketSink sink){
        class_3414 sound = (class_3414)getField(SOUND_EVENT, value);
        class_3419 cat = (class_3419)getField(SOUND_CAT, value);
        double x = ((Integer)getField(SOUND_X, value))/8.0;
        double y = ((Integer)getField(SOUND_Y, value))/8.0;
        double z = ((Integer)getField(SOUND_Z, value))/8.0;
        float vol = (Float)getField(SOUND_VOL, value);
        float pitch = (Float)getField(SOUND_PITCH, value);
        sink.sound(new SoundObservation(x, y, z, vol, pitch, IntermediaryVersions.registries.soundId(sound), cat==null ? "" : cat.name()));
    }
    protected void observeParticlePacket(Object value, PacketSink sink){
        double x = ((Number)getField(PARTICLE_X, value)).doubleValue();
        double y = ((Number)getField(PARTICLE_Y, value)).doubleValue();
        double z = ((Number)getField(PARTICLE_Z, value)).doubleValue();
        double dx = ((Number)getField(PARTICLE_DX, value)).doubleValue();
        double dy = ((Number)getField(PARTICLE_DY, value)).doubleValue();
        double dz = ((Number)getField(PARTICLE_DZ, value)).doubleValue();
        double speed = ((Number)getField(PARTICLE_SPEED, value)).doubleValue();
        int count = (Integer)getField(PARTICLE_COUNT, value);
        class_2394 effect = (class_2394)getField(PARTICLE_EFFECT, value);
        observeParticleEffect(x, y, z, dx, dy, dz, speed, count, effect, sink);
    }
    protected void observeParticleEffect(double x, double y, double z, double dx, double dy, double dz, double speed, int count, class_2394 effect, PacketSink sink){
        String desc = IntermediaryVersions.registries.particleId(effect.method_10295());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(effect instanceof class_2390){
            r = ((Number)getField(DUST_R, effect)).doubleValue();
            g = ((Number)getField(DUST_G, effect)).doubleValue();
            b = ((Number)getField(DUST_B, effect)).doubleValue();
            size = ((Number)getField(DUST_SCALE, effect)).doubleValue();
        }else if(effect instanceof class_2392 && ITEM_PARTICLE_STACK!=null){
            class_1799 stack = (class_1799)getField(ITEM_PARTICLE_STACK, effect);
            if(stack!=null)desc += " "+IntermediaryVersions.registries.itemId(stack.method_7909());
        }else if(effect instanceof class_2388 && BLOCK_PARTICLE_STATE!=null){
            class_2680 state = (class_2680)getField(BLOCK_PARTICLE_STATE, effect);
            if(state!=null)desc += " "+state;
        }
        sink.particle(new ParticleObservation(x, y, z, dx, dy, dz, speed, count, desc, r, g, b, size));
    }
    protected void observeExplosionPacket(Object value, PacketSink sink){
        double x = ((Number)getField(EXPLODE_X, value)).doubleValue();
        double y = ((Number)getField(EXPLODE_Y, value)).doubleValue();
        double z = ((Number)getField(EXPLODE_Z, value)).doubleValue();
        List<?> blocks = (List<?>)getField(EXPLODE_BLOCKS, value);
        sink.explosion(new ExplosionObservation(x, y, z, blocks==null ? 0 : blocks.size()));
    }
    @Override public void setMayFly(class_3222 player, boolean mayFly, boolean flying){
        player.field_7503.field_7478 = mayFly;
        player.field_7503.field_7479 = flying;
        player.method_7355();
    }
    @Override public void setArmorStandMarker(class_1297 stand, class_3218 world, double x, double y, double z){
        stand.method_5648(true);
        stand.method_5684(true);
        stand.method_5875(true);
        class_2487 nbt = new class_2487();
        nbt.method_10556("Marker", true);
        nbt.method_10556("Invisible", true);
        nbt.method_10556("Invulnerable", true);
        nbt.method_10556("NoGravity", true);
        stand.method_5651(nbt);
        setEntityPos(stand, x, y, z);
    }
    @Override public boolean isArmorStandMarker(class_1297 stand){
        return stand instanceof class_1531 && ((class_1531)stand).method_6912();
    }
    @Override public boolean isArmorStandNoGravity(class_1297 stand){return stand.method_5740();}
    @Override public boolean isArmorStandInvulnerable(class_1297 stand){return stand.method_5655();}
    @Override public void setVillagerNoAi(class_1297 villager){
        if(villager instanceof class_1308)((class_1308)villager).method_5977(true);
    }
    @Override public void sendSystemFeedback(class_2168 source, String message){
        source.method_9226(literal(message), false);
    }
    @Override public class_3222 commandPlayer(class_2168 source){
        try{return source.method_9207();}
        catch(Exception ex){return null;}
    }
}
