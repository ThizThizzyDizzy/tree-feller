package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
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
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
final class Forge113Controls{
    private final Forge113Backend backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, InventoryBasic> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    Forge113Controls(Forge113Backend backend){this.backend = backend;}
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
                EntityPlayerMP player = Forge113Ops.commandPlayer(source);
                if(player==null)return true;
                boolean op = Forge113Ops.isOperator(backend.server, player);
                return ForgePermissions.hasPermission(Forge113Ops.entityUuid(player), op, permission);
            }
            @Override public void sendMessage(String message){
                Forge113Ops.sendSystemFeedback(source, message);
            }
            @Override public IPlayerConnector player(){
                EntityPlayerMP player = Forge113Ops.commandPlayer(source);
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                EntityPlayerMP player = Forge113Ops.commandPlayer(source);
                if(player==null)return;
                screens.put(Forge113Ops.entityUuid(player), screen);
                InventoryBasic container = new InventoryBasic(new net.minecraft.util.text.TextComponentString(screen.title), screen.size);
                for(Screen.Entry entry : screen.entries){
                    ItemStack icon;
                    try{icon = Forge113Materials.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = Forge113Materials.item("paper");}
                    icon.func_190920_e(entry.count);
                    icon = Forge113Nbt.INSTANCE.withDisplay(backend.server, icon, entry);
                    container.func_70299_a(entry.slot, icon);
                }
                inventories.put(Forge113Ops.entityUuid(player), container);
                Forge113Ops.openControlMenu(player, screen, container,
                        (slot, click) -> queueClick(player, screen, container, slot, click),
                        () -> {
                            if(inventories.remove(Forge113Ops.entityUuid(player), container))screens.remove(Forge113Ops.entityUuid(player));
                        });
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                EntityPlayerMP player = Forge113Ops.commandPlayer(source);
                if(player==null)return;
                Forge113Ops.closeScreen(player);
                inputs.put(Forge113Ops.entityUuid(player), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                Forge113Ops.sendMessage(player, title+" (current: "+initialValue+"; type cancel to cancel)", false);
            }
        };
    }
    boolean onChat(EntityPlayerMP player, String message){
        Consumer<String> input = inputs.get(Forge113Ops.entityUuid(player));
        if(input==null)return true;
        queueInput(player, input, message);
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<ControlSlot> slots(EntityPlayerMP player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(Forge113Ops.entityUuid(player));
        InventoryBasic container = inventories.get(Forge113Ops.entityUuid(player));
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            ItemStack item = container.func_70301_a(slot);
            if(item.func_190926_b()){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            List<String> lore = new ArrayList<>();
            for(String line : Forge113Nbt.INSTANCE.lore(backend.server, item))lore.add(plain(line));
            String title = Forge113Nbt.INSTANCE.customName(backend.server, item);
            if(title==null)title = item.func_200301_q().getString();
            slots.add(new ControlSlot(slot, Forge113Materials.name(item.func_77973_b()), item.func_190916_E(), plain(title), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void click(EntityPlayerMP player, int slot, Screen.Click click){
        Screen screen = screens.get(Forge113Ops.entityUuid(player));
        Screen.Entry entry = screen==null ? null : screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void submit(EntityPlayerMP player, String text){
        Consumer<String> input = inputs.remove(Forge113Ops.entityUuid(player));
        if(input!=null)input.accept(text);
    }
    private void queueClick(EntityPlayerMP player, Screen screen, InventoryBasic container, int slot, Screen.Click click){
        backend.connector.schedule(1, () -> {
            if(backend.server.func_184103_al().func_177451_a(Forge113Ops.entityUuid(player))==player
                    && screens.get(Forge113Ops.entityUuid(player))==screen
                    && inventories.get(Forge113Ops.entityUuid(player))==container){
                click(player, slot, click);
            }
        });
    }
    private void queueInput(EntityPlayerMP player, Consumer<String> input, String text){
        UUID id = Forge113Ops.entityUuid(player);
        backend.connector.schedule(1, () -> {
            if(backend.server.func_184103_al().func_177451_a(id)==player && inputs.remove(id, input)){
                input.accept(text);
            }
        });
    }
}
