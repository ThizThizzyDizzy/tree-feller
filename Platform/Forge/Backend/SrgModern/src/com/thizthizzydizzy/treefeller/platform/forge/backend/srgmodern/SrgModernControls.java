package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
final class SrgModernControls{
    private final SrgModernBackend backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, SimpleContainer> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    SrgModernControls(SrgModernBackend backend){this.backend = backend;}
    void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher){
        for(String root : new String[]{"treefeller", "tf"}){
            dispatcher.register(Commands.m_82127_(root)
                    .executes(ctx -> run(ctx.getSource(), new String[0]))
                    .then(Commands.m_82129_("args", StringArgumentType.greedyString())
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
                ServerPlayer player = SrgModernVersions.player.commandPlayer(source);
                if(player==null)return true;
                boolean op = SrgModernVersions.player.isOperator(backend.server, player);
                return ForgePermissions.hasPermission(SrgModernVersions.player.entityUuid(player), op, permission);
            }
            @Override public void sendMessage(String message){
                SrgModernVersions.player.sendSystemFeedback(source, message);
            }
            @Override public IPlayerConnector player(){
                ServerPlayer player = SrgModernVersions.player.commandPlayer(source);
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                ServerPlayer player = SrgModernVersions.player.commandPlayer(source);
                if(player==null)return;
                screens.put(SrgModernVersions.player.entityUuid(player), screen);
                SimpleContainer container = new SimpleContainer(screen.size);
                for(Screen.Entry entry : screen.entries){
                    ItemStack icon;
                    try{icon = SrgModernMaterials.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = SrgModernMaterials.item("paper");}
                    icon.m_41764_(entry.count);
                    icon = SrgModernVersions.nbt.withDisplay(backend.server, icon, entry);
                    container.m_6836_(entry.slot, icon);
                }
                inventories.put(SrgModernVersions.player.entityUuid(player), container);
                SrgModernVersions.player.openControlMenu(player, screen, container,
                        (slot, click) -> queueClick(player, screen, container, slot, click),
                        () -> {
                            if(inventories.remove(SrgModernVersions.player.entityUuid(player), container))screens.remove(SrgModernVersions.player.entityUuid(player));
                        });
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                ServerPlayer player = SrgModernVersions.player.commandPlayer(source);
                if(player==null)return;
                SrgModernVersions.player.closeScreen(player);
                inputs.put(SrgModernVersions.player.entityUuid(player), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                SrgModernVersions.player.sendMessage(player, title+" (current: "+initialValue+"; type cancel to cancel)", false);
            }
        };
    }
    boolean onChat(ServerPlayer player, String message){
        Consumer<String> input = inputs.get(SrgModernVersions.player.entityUuid(player));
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
        Screen screen = screens.get(SrgModernVersions.player.entityUuid(player));
        SimpleContainer container = inventories.get(SrgModernVersions.player.entityUuid(player));
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            ItemStack item = container.m_8020_(slot);
            if(item.m_41619_()){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            List<String> lore = new ArrayList<>();
            for(String line : SrgModernVersions.nbt.lore(backend.server, item))lore.add(plain(line));
            String title = SrgModernVersions.nbt.customName(backend.server, item);
            if(title==null)title = item.m_41786_().getString();
            slots.add(new ControlSlot(slot, SrgModernMaterials.name(item.m_41720_()), item.m_41613_(), plain(title), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void click(ServerPlayer player, int slot, Screen.Click click){
        Screen screen = screens.get(SrgModernVersions.player.entityUuid(player));
        Screen.Entry entry = screen==null ? null : screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void submit(ServerPlayer player, String text){
        Consumer<String> input = inputs.remove(SrgModernVersions.player.entityUuid(player));
        if(input!=null)input.accept(text);
    }
    private void queueClick(ServerPlayer player, Screen screen, SimpleContainer container, int slot, Screen.Click click){
        backend.connector.schedule(1, () -> {
            if(backend.server.m_6846_().m_11259_(SrgModernVersions.player.entityUuid(player))==player
                    && screens.get(SrgModernVersions.player.entityUuid(player))==screen
                    && inventories.get(SrgModernVersions.player.entityUuid(player))==container){
                click(player, slot, click);
            }
        });
    }
    private void queueInput(ServerPlayer player, Consumer<String> input, String text){
        UUID id = SrgModernVersions.player.entityUuid(player);
        backend.connector.schedule(1, () -> {
            if(backend.server.m_6846_().m_11259_(id)==player && inputs.remove(id, input)){
                input.accept(text);
            }
        });
    }
}
