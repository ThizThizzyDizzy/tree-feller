package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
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
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
final class SrgFlattenedControls{
    private final SrgFlattenedBackend backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, Inventory> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    SrgFlattenedControls(SrgFlattenedBackend backend){this.backend = backend;}
    void registerCommands(CommandDispatcher<CommandSource> dispatcher){
        for(String root : new String[]{"treefeller", "tf"}){
            dispatcher.register(Commands.func_197057_a(root)
                    .executes(ctx -> run(ctx.getSource(), new String[0]))
                    .then(Commands.func_197056_a("args", StringArgumentType.greedyString())
                            .suggests(this::suggest)
                            .executes(ctx -> {
                                String raw = StringArgumentType.getString(ctx, "args").trim();
                                return run(ctx.getSource(), raw.isEmpty() ? new String[0] : raw.split(" "));
                            })));
        }
    }
    private int run(CommandSource source, String[] args){
        TreeFellerCommands.execute(audience(source), args);
        return 1;
    }
    private CompletableFuture<Suggestions> suggest(CommandContext<CommandSource> ctx, SuggestionsBuilder builder){
        String remaining = builder.getRemaining();
        String[] parts = remaining.split(" ", -1);
        int lastSpace = remaining.lastIndexOf(' ');
        SuggestionsBuilder offset = lastSpace>=0 ? builder.createOffset(builder.getStart()+lastSpace+1) : builder;
        for(String candidate : TreeFellerCommands.complete(audience(ctx.getSource()), parts)){
            offset.suggest(candidate);
        }
        return offset.buildFuture();
    }
    private ControlAudience audience(CommandSource source){
        return new ControlAudience(){
            @Override public boolean hasPermission(String permission){
                ServerPlayerEntity player = SrgFlattenedVersions.player.commandPlayer(source);
                if(player==null)return true;
                boolean op = SrgFlattenedVersions.player.isOperator(backend.server, player);
                return ForgePermissions.hasPermission(SrgFlattenedVersions.player.entityUuid(player), op, permission);
            }
            @Override public void sendMessage(String message){
                SrgFlattenedVersions.player.sendSystemFeedback(source, message);
            }
            @Override public IPlayerConnector player(){
                ServerPlayerEntity player = SrgFlattenedVersions.player.commandPlayer(source);
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                ServerPlayerEntity player = SrgFlattenedVersions.player.commandPlayer(source);
                if(player==null)return;
                screens.put(SrgFlattenedVersions.player.entityUuid(player), screen);
                Inventory container = new Inventory(screen.size);
                for(Screen.Entry entry : screen.entries){
                    ItemStack icon;
                    try{icon = SrgFlattenedMaterials.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = SrgFlattenedMaterials.item("paper");}
                    icon.func_190920_e(entry.count);
                    icon = SrgFlattenedVersions.nbt.withDisplay(backend.server, icon, entry);
                    container.func_70299_a(entry.slot, icon);
                }
                inventories.put(SrgFlattenedVersions.player.entityUuid(player), container);
                SrgFlattenedVersions.player.openControlMenu(player, screen, container,
                        (slot, click) -> queueClick(player, screen, container, slot, click),
                        () -> {
                            if(inventories.remove(SrgFlattenedVersions.player.entityUuid(player), container))screens.remove(SrgFlattenedVersions.player.entityUuid(player));
                        });
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                ServerPlayerEntity player = SrgFlattenedVersions.player.commandPlayer(source);
                if(player==null)return;
                SrgFlattenedVersions.player.closeScreen(player);
                inputs.put(SrgFlattenedVersions.player.entityUuid(player), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                SrgFlattenedVersions.player.sendMessage(player, title+" (current: "+initialValue+"; type cancel to cancel)", false);
            }
        };
    }
    boolean onChat(ServerPlayerEntity player, String message){
        Consumer<String> input = inputs.get(SrgFlattenedVersions.player.entityUuid(player));
        if(input==null)return true;
        queueInput(player, input, message);
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<ControlSlot> slots(ServerPlayerEntity player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(SrgFlattenedVersions.player.entityUuid(player));
        Inventory container = inventories.get(SrgFlattenedVersions.player.entityUuid(player));
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            ItemStack item = container.func_70301_a(slot);
            if(item.func_190926_b()){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            List<String> lore = new ArrayList<>();
            for(String line : SrgFlattenedVersions.nbt.lore(backend.server, item))lore.add(plain(line));
            String title = SrgFlattenedVersions.nbt.customName(backend.server, item);
            if(title==null)title = item.func_200301_q().getString();
            slots.add(new ControlSlot(slot, SrgFlattenedMaterials.name(item.func_77973_b()), item.func_190916_E(), plain(title), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void click(ServerPlayerEntity player, int slot, Screen.Click click){
        Screen screen = screens.get(SrgFlattenedVersions.player.entityUuid(player));
        Screen.Entry entry = screen==null ? null : screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void submit(ServerPlayerEntity player, String text){
        Consumer<String> input = inputs.remove(SrgFlattenedVersions.player.entityUuid(player));
        if(input!=null)input.accept(text);
    }
    private void queueClick(ServerPlayerEntity player, Screen screen, Inventory container, int slot, Screen.Click click){
        backend.connector.schedule(1, () -> {
            if(backend.server.func_184103_al().func_177451_a(SrgFlattenedVersions.player.entityUuid(player))==player
                    && screens.get(SrgFlattenedVersions.player.entityUuid(player))==screen
                    && inventories.get(SrgFlattenedVersions.player.entityUuid(player))==container){
                click(player, slot, click);
            }
        });
    }
    private void queueInput(ServerPlayerEntity player, Consumer<String> input, String text){
        UUID id = SrgFlattenedVersions.player.entityUuid(player);
        backend.connector.schedule(1, () -> {
            if(backend.server.func_184103_al().func_177451_a(id)==player && inputs.remove(id, input)){
                input.accept(text);
            }
        });
    }
}
