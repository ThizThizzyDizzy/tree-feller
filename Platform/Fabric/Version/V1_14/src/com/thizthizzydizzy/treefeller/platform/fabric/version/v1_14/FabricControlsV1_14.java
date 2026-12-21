package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.class_1277;
import net.minecraft.class_1799;
import net.minecraft.class_2168;
import net.minecraft.class_3222;
final class FabricControlsV1_14{
    private final FabricBackendV1_14 backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, class_1277> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    FabricControlsV1_14(FabricBackendV1_14 backend){this.backend = backend;}
    void registerCommands(CommandDispatcher<class_2168> dispatcher){
        for(String root : new String[]{"treefeller", "tf"}){
            dispatcher.register(LiteralArgumentBuilder.<class_2168>literal(root)
                    .executes(ctx -> run(ctx.getSource(), new String[0]))
                    .then(RequiredArgumentBuilder.<class_2168, String>argument("args", StringArgumentType.greedyString())
                            .suggests(this::suggest)
                            .executes(ctx -> {
                                String raw = StringArgumentType.getString(ctx, "args").trim();
                                return run(ctx.getSource(), raw.isEmpty() ? new String[0] : raw.split(" "));
                            })));
        }
    }
    private int run(class_2168 source, String[] args){
        TreeFellerCommands.execute(audience(source), args);
        return 1;
    }
    private CompletableFuture<Suggestions> suggest(CommandContext<class_2168> ctx, SuggestionsBuilder builder){
        String remaining = builder.getRemaining();
        String[] parts = remaining.split(" ", -1);
        int lastSpace = remaining.lastIndexOf(' ');
        SuggestionsBuilder offset = lastSpace>=0 ? builder.createOffset(builder.getStart()+lastSpace+1) : builder;
        for(String candidate : TreeFellerCommands.complete(audience(ctx.getSource()), parts)){
            offset.suggest(candidate);
        }
        return offset.buildFuture();
    }
    private ControlAudience audience(class_2168 source){
        return new ControlAudience(){
            @Override public boolean hasPermission(String permission){
                class_3222 player = IntermediaryVersions.player.commandPlayer(source);
                if(player==null)return true;
                boolean op = IntermediaryVersions.player.isOperator(backend.server, player);
                return FabricPermissions.hasPermission(player.method_5667(), op, permission);
            }
            @Override public void sendMessage(String message){
                IntermediaryVersions.player.sendSystemFeedback(source, message);
            }
            @Override public IPlayerConnector player(){
                class_3222 player = IntermediaryVersions.player.commandPlayer(source);
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                class_3222 player = IntermediaryVersions.player.commandPlayer(source);
                if(player==null)return;
                screens.put(player.method_5667(), screen);
                class_1277 container = new class_1277(screen.size);
                for(Screen.Entry entry : screen.entries){
                    class_1799 icon;
                    try{icon = FabricMaterialsV1_14.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = FabricMaterialsV1_14.item("paper");}
                    icon.method_7939(entry.count);
                    container.method_5447(entry.slot, IntermediaryVersions.nbt.withDisplay(backend.server, icon, entry));
                }
                class_1277 previous = inventories.put(player.method_5667(), container);
                IntermediaryVersions.player.openControlMenu(player, screen, container, previous,
                        (slot, click) -> queueClick(player, screen, container, slot, click),
                        () -> {
                            UUID id = player.method_5667();
                            if(!inventories.remove(id, container))return;
                            screens.remove(id);
                            if(screen.onClose!=null){
                                backend.connector.schedule(1, () -> {
                                    if(backend.server.method_3760().method_14602(id)==player
                                            &&!IntermediaryVersions.player.isViewingInventory(player)&&!inputs.containsKey(id)){
                                        screen.onClose.run();
                                    }
                                });
                            }
                        });
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                class_3222 player = IntermediaryVersions.player.commandPlayer(source);
                if(player==null)return;
                forget(player.method_5667());
                IntermediaryVersions.player.closeScreen(player);
                inputs.put(player.method_5667(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                IntermediaryVersions.player.sendMessage(player, title+" (current: "+initialValue+"; type cancel to cancel)", false);
            }
        };
    }
    boolean isAwaitingChat(class_3222 player){
        return inputs.containsKey(player.method_5667());
    }
    boolean onChat(class_3222 player, String message){
        Consumer<String> input = inputs.get(player.method_5667());
        if(input==null)return true;
        queueInput(player, input, message);
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<ControlSlot> slots(class_3222 player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(player.method_5667());
        class_1277 container = inventories.get(player.method_5667());
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            class_1799 item = container.method_5438(slot);
            if(item.method_7960()){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            List<String> lore = new ArrayList<>();
            for(String line : IntermediaryVersions.nbt.lore(backend.server, item))lore.add(plain(line));
            slots.add(new ControlSlot(slot, FabricMaterialsV1_14.name(item.method_7909()), item.method_7947(), plain(IntermediaryVersions.player.textString(item.method_7964())), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void click(class_3222 player, int slot, Screen.Click click){
        Screen screen = screens.get(player.method_5667());
        Screen.Entry entry = screen==null ? null : screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void submit(class_3222 player, String text){
        Consumer<String> input = inputs.remove(player.method_5667());
        if(input!=null)input.accept(text);
    }
    private void queueClick(class_3222 player, Screen screen, class_1277 container, int slot, Screen.Click click){
        backend.connector.schedule(1, () -> {
            if(backend.server.method_3760().method_14602(player.method_5667())==player
                    && screens.get(player.method_5667())==screen
                    && inventories.get(player.method_5667())==container){
                click(player, slot, click);
            }
        });
    }
    private void queueInput(class_3222 player, Consumer<String> input, String text){
        UUID id = player.method_5667();
        backend.connector.schedule(1, () -> {
            if(backend.server.method_3760().method_14602(id)==player && inputs.remove(id, input)){
                input.accept(text);
            }
        });
    }
}
