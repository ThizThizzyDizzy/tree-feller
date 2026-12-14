package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_17;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14.IntermediaryVersions;
import com.thizthizzydizzy.treefeller.platform.fabric.version.v1_16.IntermediaryPlayerOpsV1_16;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import net.minecraft.class_1160;
import net.minecraft.class_1277;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
import net.minecraft.class_5894;
import net.minecraft.class_747;
public class IntermediaryPlayerOpsV1_17 extends IntermediaryPlayerOpsV1_16{
    private static final Field BLOCK_STATE_FIELD = declaredField(class_2388.class, "field_11182");
    private static final Field ITEM_STACK_FIELD = declaredField(class_2392.class, "field_11190");
    @Override public class_1661 inventory(class_3222 player){return player.method_31548();}
    @Override public void setGameMode(class_3222 player, class_1934 mode){player.method_7336(mode);}
    @Override public void setMayFly(class_3222 player, boolean mayFly, boolean flying){
        player.method_31549().field_7478 = mayFly;
        player.method_31549().field_7479 = flying;
        player.method_7355();
    }
    @Override public boolean isEntityRemoved(class_1297 entity){return entity.method_31481();}
    @Override public void removeEntity(class_1297 entity){entity.method_31472();}
    @Override public void openControlMenu(class_3222 player, Screen screen, class_1277 container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        player.method_17355(new class_747((syncId, inv, p) -> new ControlMenuV1_17(syncId, inv, container, screen.size, onClick, onClose), literal(screen.title)));
    }
    @Override public void observePacket(Object value, PacketSink sink){
        if(value instanceof class_5894){
            sink.message(new MessageObservation(true, textString(((class_5894)value).method_34155())));
            return;
        }
        super.observePacket(value, sink);
    }
    @Override protected void observeParticleEffect(double x, double y, double z, double dx, double dy, double dz, double speed, int count, class_2394 effect, PacketSink sink){
        String desc = IntermediaryVersions.registries.particleId(effect.method_10295());
        double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
        if(effect instanceof class_2390){
            class_2390 dust = (class_2390)effect;
            class_1160 color = dust.method_33119();
            r = color.method_4943();
            g = color.method_4945();
            b = color.method_4947();
            size = dust.method_33120();
        }else if(effect instanceof class_2392 && ITEM_STACK_FIELD!=null){
            class_1799 stack = (class_1799)getField(ITEM_STACK_FIELD, effect);
            if(stack!=null)desc += " "+IntermediaryVersions.registries.itemId(stack.method_7909());
        }else if(effect instanceof class_2388 && BLOCK_STATE_FIELD!=null){
            class_2680 state = (class_2680)getField(BLOCK_STATE_FIELD, effect);
            if(state!=null)desc += " "+state;
        }
        sink.particle(new ParticleObservation(x, y, z, dx, dy, dz, speed, count, desc, r, g, b, size));
    }
    private static final class ControlMenuV1_17 extends class_1707{
        private final BiConsumer<Integer, Screen.Click> onClick;
        private final Runnable onClose;
        private final int size;
        ControlMenuV1_17(int syncId, class_1661 inv, class_1277 container, int size, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
            super(menuType(size), syncId, inv, container, size/9);
            this.size = size;
            this.onClick = onClick;
            this.onClose = onClose;
        }
        @Override public void method_7593(int slotId, int button, class_1713 actionType, class_1657 clickingPlayer){
            controlClick(size, slotId, button, actionType, onClick);
        }
        @Override public class_1799 method_7601(class_1657 p2, int index){return class_1799.field_8037;}
        @Override public void method_7595(class_1657 p2){
            super.method_7595(p2);
            onClose.run();
        }
    }
}
