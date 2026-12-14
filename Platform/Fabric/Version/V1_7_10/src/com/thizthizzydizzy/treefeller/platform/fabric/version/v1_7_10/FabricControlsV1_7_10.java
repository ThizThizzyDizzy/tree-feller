package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.control.TreeFellerCommands;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.class_1007;
import net.minecraft.class_1008;
import net.minecraft.class_1061;
import net.minecraft.class_1071;
import net.minecraft.class_1989;
import net.minecraft.class_322;
import net.minecraft.class_474;
import net.minecraft.class_579;
import net.minecraft.class_798;
import net.minecraft.class_849;
import net.minecraft.class_852;
import net.minecraft.class_955;
import net.minecraft.class_988;
final class FabricControlsV1_7_10{
    private final FabricBackendV1_7_10 backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, class_852> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    FabricControlsV1_7_10(FabricBackendV1_7_10 backend){this.backend = backend;}
    class_955 command(){
        return new class_955(){
            @Override public String method_3277(){return "treefeller";}
            @Override public List<String> method_3274(){return Collections.singletonList("tf");}
            @Override public String method_3275(class_1061 sender){return "/treefeller";}
            @Override public boolean method_3278(class_1061 sender){return true;}
            @Override public void method_3279(class_1061 sender, String[] args){
                TreeFellerCommands.execute(audience(sender), args);
            }
            @Override public List<String> method_3276(class_1061 sender, String[] args){
                return TreeFellerCommands.complete(audience(sender), args);
            }
            @Override public int compareTo(Object other){return method_2885((class_1007)other);}
        };
    }
    private ControlAudience audience(class_1061 sender){
        return new ControlAudience(){
            @Override public boolean hasPermission(String permission){
                if(!(sender instanceof class_798))return true;
                class_798 player = (class_798)sender;
                boolean op = backend.server.method_3004().method_8229(player.method_8429());
                return FabricPermissions.hasPermission(player.method_6099(), op, permission);
            }
            @Override public void sendMessage(String message){
                sender.method_5505(new class_1989(message));
            }
            @Override public IPlayerConnector player(){
                return sender instanceof class_798 ? backend.player((class_798)sender) : null;
            }
            @Override public void show(Screen screen){
                if(!(sender instanceof class_798))return;
                class_798 player = (class_798)sender;
                screens.put(player.method_6099(), screen);
                String title = screen.title.length()>32 ? screen.title.substring(0, 32) : screen.title;
                class_852 inv = new class_852(title, true, 54);
                for(int i = 0; i<Math.min(screen.entries.size(), 54); i++){
                    inv.method_2383(i, icon(screen.entries.get(i)));
                }
                inventories.put(player.method_6099(), inv);
                player.method_3160(inv);
                player.field_3972 = new ControlContainer(player.field_3999, inv, player, screen);
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                if(!(sender instanceof class_798))return;
                class_798 player = (class_798)sender;
                player.method_3208();
                inputs.put(player.method_6099(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                player.method_5505(new class_1989(title+" (current: "+initialValue+"; type cancel to cancel)"));
            }
        };
    }
    private static class_1071 icon(Screen.Entry entry){
        class_1071 stack = FabricMaterialsV1_7_10.item("minecraft:paper");
        class_322 tag = new class_322();
        class_322 display = new class_322();
        display.method_815("Name", entry.title);
        if(entry.description!=null && !entry.description.isEmpty()){
            class_474 lore = new class_474();
            for(String line : entry.description.split("\n"))lore.method_7351(new class_579(line));
            display.method_814("Lore", lore);
        }
        tag.method_814("display", display);
        stack.method_3433(tag);
        return stack;
    }
    boolean onChat(class_798 player, String message){
        Consumer<String> input = inputs.get(player.method_6099());
        if(input==null)return true;
        UUID id = player.method_6099();
        backend.connector.schedule(1, () -> {
            if(inputs.remove(id, input))input.accept(message);
        });
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<String> entries(class_798 player){
        List<String> list = new ArrayList<>();
        Screen screen = screens.get(player.method_6099());
        if(screen!=null)for(Screen.Entry e : screen.entries)list.add(e.title);
        return list;
    }
    void click(class_798 player, int slot){
        Screen screen = screens.get(player.method_6099());
        if(screen!=null && slot>=0 && slot<screen.entries.size()){
            screen.entries.get(slot).activate.run();
        }
    }
    void submit(class_798 player, String text){
        Consumer<String> input = inputs.remove(player.method_6099());
        if(input!=null)input.accept(text);
    }
    private final class ControlContainer extends class_1008{
        private final class_798 owner;
        private final Screen screen;
        private final class_852 container;
        ControlContainer(class_849 playerInv, class_852 container, class_798 owner, Screen screen){
            super(playerInv, container);
            this.owner = owner;
            this.screen = screen;
            this.container = container;
        }
        @Override public class_1071 method_3252(int slotId, int button, int mode, class_988 player){
            if(slotId>=0 && slotId<54){
                backend.connector.schedule(1, () -> {
                    if(screens.get(owner.method_6099())==screen && inventories.get(owner.method_6099())==container){
                        click(owner, slotId);
                    }
                });
            }
            return null;
        }
        @Override public void method_3257(class_988 player){
            super.method_3257(player);
            if(inventories.remove(owner.method_6099(), container))screens.remove(owner.method_6099());
        }
    }
}
