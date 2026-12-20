package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.control.TreeFellerCommands;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ControlSlot;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
final class MojangControls{
    private final MojangBackend backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, SimpleContainer> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    MojangControls(MojangBackend backend){this.backend = backend;}
    void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher){
        for(String root : new String[]{"treefeller", "tf"}){
            dispatcher.register(Commands.literal(root)
                    .executes(ctx -> run(ctx.getSource(), new String[0]))
                    .then(Commands.argument("args", StringArgumentType.greedyString())
                            .suggests(this::suggest)
                            .executes(ctx -> {
                                String raw = StringArgumentType.getString(ctx, "args").trim();
                                return run(ctx.getSource(), raw.isEmpty() ? new String[0] : raw.split(" "));
                            })));
        }
    }
    private int run(CommandSourceStack source, String[] args){
        TreeFellerCommands.execute(audience(source), args);
        return 1;
    }
    private CompletableFuture<Suggestions> suggest(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder){
        String remaining = builder.getRemaining();
        String[] parts = remaining.split(" ", -1);
        int lastSpace = remaining.lastIndexOf(' ');
        SuggestionsBuilder offset = lastSpace>=0 ? builder.createOffset(builder.getStart()+lastSpace+1) : builder;
        for(String candidate : TreeFellerCommands.complete(audience(ctx.getSource()), parts)){
            offset.suggest(candidate);
        }
        return offset.buildFuture();
    }
    private ControlAudience audience(CommandSourceStack source){
        return new ControlAudience(){
            @Override public boolean hasPermission(String permission){
                ServerPlayer player = MojangVersions.player.commandPlayer(source);
                if(player==null)return true;
                boolean op = MojangVersions.player.isOperator(backend.server, player);
                return ForgePermissions.hasPermission(player.getUUID(), op, permission);
            }
            @Override public void sendMessage(String message){
                MojangVersions.player.sendSystemFeedback(source, message);
            }
            @Override public IPlayerConnector player(){
                ServerPlayer player = MojangVersions.player.commandPlayer(source);
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                ServerPlayer player = MojangVersions.player.commandPlayer(source);
                if(player==null)return;
                screens.put(player.getUUID(), screen);
                SimpleContainer container = new SimpleContainer(screen.size);
                for(Screen.Entry entry : screen.entries){
                    ItemStack icon;
                    try{icon = MojangMaterials.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = MojangMaterials.item("paper");}
                    icon.setCount(entry.count);
                    icon = MojangVersions.nbt.withDisplay(backend.server, icon, entry);
                    container.setItem(entry.slot, icon);
                }
                inventories.put(player.getUUID(), container);
                MojangVersions.player.openControlMenu(player, screen, container,
                        (slot, click) -> queueClick(player, screen, container, slot, click),
                        () -> {
                            if(inventories.remove(player.getUUID(), container))screens.remove(player.getUUID());
                        });
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                ServerPlayer player = MojangVersions.player.commandPlayer(source);
                if(player==null)return;
                MojangVersions.player.closeScreen(player);
                inputs.put(player.getUUID(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                MojangVersions.player.sendMessage(player, title+" (current: "+initialValue+"; type cancel to cancel)", false);
            }
        };
    }
    boolean onChat(ServerPlayer player, String message){
        Consumer<String> input = inputs.get(player.getUUID());
        if(input==null)return true;
        queueInput(player, input, message);
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<ControlSlot> slots(ServerPlayer player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(player.getUUID());
        SimpleContainer container = inventories.get(player.getUUID());
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            ItemStack item = container.getItem(slot);
            if(item.isEmpty()){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            List<String> lore = new ArrayList<>();
            for(String line : MojangVersions.nbt.lore(backend.server, item))lore.add(plain(line));
            String title = MojangVersions.nbt.customName(backend.server, item);
            if(title==null)title = item.getHoverName().getString();
            slots.add(new ControlSlot(slot, MojangMaterials.name(item.getItem()), item.getCount(), plain(title), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void click(ServerPlayer player, int slot, Screen.Click click){
        Screen screen = screens.get(player.getUUID());
        Screen.Entry entry = screen==null ? null : screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void submit(ServerPlayer player, String text){
        Consumer<String> input = inputs.remove(player.getUUID());
        if(input!=null)input.accept(text);
    }
    private void queueClick(ServerPlayer player, Screen screen, SimpleContainer container, int slot, Screen.Click click){
        backend.connector.schedule(1, () -> {
            if(backend.server.getPlayerList().getPlayer(player.getUUID())==player
                    && screens.get(player.getUUID())==screen
                    && inventories.get(player.getUUID())==container){
                click(player, slot, click);
            }
        });
    }
    private void queueInput(ServerPlayer player, Consumer<String> input, String text){
        UUID id = player.getUUID();
        backend.connector.schedule(1, () -> {
            if(backend.server.getPlayerList().getPlayer(id)==player && inputs.remove(id, input)){
                input.accept(text);
            }
        });
    }
}
