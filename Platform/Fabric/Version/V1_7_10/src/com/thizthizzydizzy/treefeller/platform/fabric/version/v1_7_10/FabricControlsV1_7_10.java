package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.control.TreeFellerCommands;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ControlSlot;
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
                class_852 inv = new class_852(title, true, screen.size);
                for(Screen.Entry entry : screen.entries)inv.method_2383(entry.slot, icon(entry));
                inventories.put(player.method_6099(), inv);
                player.method_3160(inv);
                // Keep the window ID that vanilla just sent to the client.
                ControlContainer menu = new ControlContainer(player.field_3999, inv, player, screen);
                menu.field_4088 = player.field_3972.field_4088;
                player.field_3972 = menu;
                menu.method_3260(player);
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                if(!(sender instanceof class_798))return;
                class_798 player = (class_798)sender;
                forget(player.method_6099());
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
        class_1071 stack;
        String material = entry.icon.equals("barrier") ? "redstone_block" : entry.icon.replace("_concrete", "_wool");
        try{stack = FabricMaterialsV1_7_10.item(material);}
        catch(IllegalArgumentException unavailable){stack = FabricMaterialsV1_7_10.item("paper");}
        stack.field_4376 = entry.count;
        class_322 tag = new class_322();
        class_322 display = new class_322();
        display.method_815("Name", entry.title);
        if(!entry.lore.isEmpty()){
            class_474 lore = new class_474();
            for(String line : entry.lore)lore.method_7351(new class_579(line));
            display.method_814("Lore", lore);
        }
        tag.method_814("display", display);
        if(entry.glint)tag.method_814("ench", new class_474());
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
    List<ControlSlot> slots(class_798 player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(player.method_6099());
        class_852 container = inventories.get(player.method_6099());
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            class_1071 item = container.method_2381(slot);
            if(item==null){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            class_474 lines = item.method_3446().method_831("display").method_7348("Lore", 8);
            List<String> lore = new ArrayList<>();
            for(int index = 0; index<lines.method_7354(); index++)lore.add(plain(lines.method_7357(index)));
            slots.add(new ControlSlot(slot, FabricMaterialsV1_7_10.name(item), item.field_4376, plain(item.method_4623()), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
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
            backend.connector.schedule(1, () -> {
                if(owner.field_3972!=this||inventories.get(owner.method_6099())!=container)return;
                if(slotId>=0 && slotId<screen.size && (mode==0||mode==1) && (button==0||button==1)){
                    Screen.Entry entry = screen.entryAt(slotId);
                    if(entry!=null&&entry.onClick!=null)entry.onClick.accept(Screen.Click.of(button==1, mode==1));
                }
                // Undo any inventory changes the client predicted for this click.
                if(owner.field_3972==this)owner.method_2152(this);
            });
            return null;
        }
        @Override public void method_3257(class_988 player){
            super.method_3257(player);
            UUID id = owner.method_6099();
            if(!inventories.remove(id, container))return;
            screens.remove(id);
            if(screen.onClose!=null){
                backend.connector.schedule(1, () -> {
                    if(backend.server.method_3004().field_2708.contains(owner)
                            &&owner.field_3972==owner.field_4000&&!inputs.containsKey(id)){
                        screen.onClose.run();
                    }
                });
            }
        }
    }
}
