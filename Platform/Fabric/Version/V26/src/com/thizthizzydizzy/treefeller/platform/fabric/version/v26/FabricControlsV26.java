package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
final class FabricControlsV26{
    private final FabricBackendV26 backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, SimpleContainer> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    FabricControlsV26(FabricBackendV26 backend){this.backend = backend;}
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
                ServerPlayer player = source.getPlayer();
                if(player==null)return true;
                boolean op = backend.server.getPlayerList().isOp(player.nameAndId());
                return FabricPermissions.hasPermission(player.getUUID(), op, permission);
            }
            @Override public void sendMessage(String message){
                source.sendSystemMessage(Component.literal(message));
            }
            @Override public IPlayerConnector player(){
                ServerPlayer player = source.getPlayer();
                return player==null ? null : backend.player(player);
            }
            @Override public void show(Screen screen){
                ServerPlayer player = source.getPlayer();
                if(player==null)return;
                screens.put(player.getUUID(), screen);
                SimpleContainer container = new SimpleContainer(screen.size);
                for(Screen.Entry entry : screen.entries){
                    ItemStack icon;
                    try{icon = FabricMaterialsV26.item(entry.icon);}
                    catch(IllegalArgumentException unavailable){icon = FabricMaterialsV26.item("paper");}
                    icon.setCount(entry.count);
                    icon.set(DataComponents.CUSTOM_NAME, Component.literal(entry.title));
                    List<Component> lore = new ArrayList<>();
                    for(String line : entry.lore)lore.add(Component.literal(line));
                    icon.set(DataComponents.LORE, new ItemLore(lore));
                    if(entry.glint)icon.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                    container.setItem(entry.slot, icon);
                }
                inventories.put(player.getUUID(), container);
                // Keep the client in its current screen until the open packet replaces it.
                if(player.containerMenu instanceof ControlMenu)player.doCloseContainer();
                player.openMenu(new SimpleMenuProvider((syncId, inv, p) -> new ControlMenu(syncId, inv, container, player, screen), Component.literal(screen.title)));
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                ServerPlayer player = source.getPlayer();
                if(player==null)return;
                forget(player.getUUID());
                player.closeContainer();
                inputs.put(player.getUUID(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                player.sendSystemMessage(Component.literal(title+" (current: "+initialValue+"; type cancel to cancel)"), false);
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
            for(Component line : item.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines())lore.add(plain(line.getString()));
            slots.add(new ControlSlot(slot, FabricMaterialsV26.name(item.getItem()), item.getCount(), plain(item.getHoverName().getString()), lore));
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
    private static MenuType<ChestMenu> menuType(int size){
        switch(size){
            case 9:return MenuType.GENERIC_9x1;
            case 18:return MenuType.GENERIC_9x2;
            case 27:return MenuType.GENERIC_9x3;
            case 36:return MenuType.GENERIC_9x4;
            case 45:return MenuType.GENERIC_9x5;
            default:return MenuType.GENERIC_9x6;
        }
    }
    private final class ControlMenu extends ChestMenu{
        private final ServerPlayer owner;
        private final Screen screen;
        private final SimpleContainer container;
        ControlMenu(int syncId, Inventory inv, SimpleContainer container, ServerPlayer owner, Screen screen){
            super(menuType(screen.size), syncId, inv, container, screen.size/9);
            this.owner = owner;
            this.screen = screen;
            this.container = container;
        }
        @Override public void clicked(int slotId, int button, ContainerInput inputType, Player player){
            if(slotId>=0 && slotId<screen.size && (inputType==ContainerInput.PICKUP||inputType==ContainerInput.QUICK_MOVE) && (button==0||button==1)){
                queueClick(owner, screen, container, slotId, Screen.Click.of(button==1, inputType==ContainerInput.QUICK_MOVE));
            }
        }
        @Override public ItemStack quickMoveStack(Player player, int index){return ItemStack.EMPTY;}
        @Override public void removed(Player player){
            super.removed(player);
            UUID id = owner.getUUID();
            if(!inventories.remove(id, container))return;
            screens.remove(id);
            if(screen.onClose!=null){
                backend.connector.schedule(1, () -> {
                    if(backend.server.getPlayerList().getPlayer(id)==owner
                            &&owner.containerMenu==owner.inventoryMenu&&!inputs.containsKey(id)){
                        screen.onClose.run();
                    }
                });
            }
        }
    }
}
