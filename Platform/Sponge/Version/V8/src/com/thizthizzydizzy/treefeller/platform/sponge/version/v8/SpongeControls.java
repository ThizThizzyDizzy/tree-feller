package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.control.TreeFellerCommands;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.command.CommandCause;
import org.spongepowered.api.command.CommandCompletion;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.parameter.ArgumentReader;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.event.Cancellable;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.message.PlayerChatEvent;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.enchantment.EnchantmentTypes;
import org.spongepowered.api.item.inventory.ContainerType;
import org.spongepowered.api.item.inventory.ContainerTypes;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.Slot;
import org.spongepowered.api.item.inventory.menu.ClickType;
import org.spongepowered.api.item.inventory.menu.ClickTypes;
import org.spongepowered.api.item.inventory.menu.InventoryMenu;
import org.spongepowered.api.item.inventory.type.ViewableInventory;
import org.spongepowered.api.registry.DefaultedRegistryReference;
public final class SpongeControls implements Command.Raw{
    final TreeFellerSponge plugin;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, ViewableInventory> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    SpongeControls(TreeFellerSponge plugin){this.plugin = plugin;}
    private static Component legacy(String text){
        if(text==null||text.isEmpty())return Component.empty().decoration(TextDecoration.ITALIC, false);
        TextComponent.Builder out = Component.text().style(Style.style().decoration(TextDecoration.ITALIC, false).build());
        Style current = Style.style(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false);
        StringBuilder segment = new StringBuilder();
        for(int i = 0; i<text.length(); i++){
            char c = text.charAt(i);
            if(c=='§'&&i+1<text.length()){
                if(segment.length()>0){
                    out.append(Component.text(segment.toString(), current));
                    segment.setLength(0);
                }
                current = applyCode(current, Character.toLowerCase(text.charAt(++i)));
            }else{
                segment.append(c);
            }
        }
        if(segment.length()>0)out.append(Component.text(segment.toString(), current));
        return out.build();
    }
    private static Style applyCode(Style style, char code){
        NamedTextColor color = colorFor(code);
        if(color!=null)return Style.style(color).decoration(TextDecoration.ITALIC, false);
        switch(code){
            case 'l':return style.decorate(TextDecoration.BOLD);
            case 'o':return style.decorate(TextDecoration.ITALIC);
            case 'n':return style.decorate(TextDecoration.UNDERLINED);
            case 'm':return style.decorate(TextDecoration.STRIKETHROUGH);
            case 'k':return style.decorate(TextDecoration.OBFUSCATED);
            case 'r':return Style.style(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false);
            default:return style;
        }
    }
    private static NamedTextColor colorFor(char code){
        switch(code){
            case '0':return NamedTextColor.BLACK;
            case '1':return NamedTextColor.DARK_BLUE;
            case '2':return NamedTextColor.DARK_GREEN;
            case '3':return NamedTextColor.DARK_AQUA;
            case '4':return NamedTextColor.DARK_RED;
            case '5':return NamedTextColor.DARK_PURPLE;
            case '6':return NamedTextColor.GOLD;
            case '7':return NamedTextColor.GRAY;
            case '8':return NamedTextColor.DARK_GRAY;
            case '9':return NamedTextColor.BLUE;
            case 'a':return NamedTextColor.GREEN;
            case 'b':return NamedTextColor.AQUA;
            case 'c':return NamedTextColor.RED;
            case 'd':return NamedTextColor.LIGHT_PURPLE;
            case 'e':return NamedTextColor.YELLOW;
            case 'f':return NamedTextColor.WHITE;
            default:return null;
        }
    }
    private static DefaultedRegistryReference<ContainerType> containerType(int size){
        switch(size/9){
            case 1:return ContainerTypes.GENERIC_9X1;
            case 2:return ContainerTypes.GENERIC_9X2;
            case 3:return ContainerTypes.GENERIC_9X3;
            case 4:return ContainerTypes.GENERIC_9X4;
            case 5:return ContainerTypes.GENERIC_9X5;
            default:return ContainerTypes.GENERIC_9X6;
        }
    }
    private static ItemStack render(Screen.Entry entry){
        ItemStack icon = resolveIcon(entry.icon);
        icon.setQuantity(Math.max(1, Math.min(64, entry.count)));
        icon.offer(Keys.CUSTOM_NAME, legacy(entry.title));
        if(!entry.lore.isEmpty()){
            List<Component> lore = new ArrayList<>(entry.lore.size());
            for(String line : entry.lore)lore.add(legacy(line));
            icon.offer(Keys.LORE, lore);
        }
        icon.offer(Keys.HIDE_ATTRIBUTES, true);
        icon.offer(Keys.HIDE_MISCELLANEOUS, true);
        if(entry.glint){
            icon.offer(Keys.APPLIED_ENCHANTMENTS, Collections.singletonList(Enchantment.of(EnchantmentTypes.UNBREAKING.get(), 1)));
            icon.offer(Keys.HIDE_ENCHANTMENTS, true);
        }
        return icon;
    }
    private static ItemStack resolveIcon(String name){
        if(name!=null&&!name.isEmpty()){
            try{return SpongeMaterials.item(name);}catch(IllegalArgumentException ignored){}
        }
        return SpongeMaterials.item("paper");
    }
    private static Screen.Click translateClick(ClickType<?> type){
        if(type==null)return Screen.Click.LEFT;
        if(type.equals(ClickTypes.CLICK_LEFT.get()))return Screen.Click.LEFT;
        if(type.equals(ClickTypes.CLICK_RIGHT.get()))return Screen.Click.RIGHT;
        if(type.equals(ClickTypes.SHIFT_CLICK_LEFT.get()))return Screen.Click.SHIFT_LEFT;
        if(type.equals(ClickTypes.SHIFT_CLICK_RIGHT.get()))return Screen.Click.SHIFT_RIGHT;
        return null;
    }
    ControlAudience audience(CommandCause source){
        return new ControlAudience(){
            public boolean hasPermission(String permission){return source.hasPermission(permission);}
            public void sendMessage(String message){source.audience().sendMessage(legacy(message));}
            public IPlayerConnector player(){return source.first(ServerPlayer.class).map(plugin::player).orElse(null);}
            public void show(Screen screen){
                ServerPlayer player = source.first(ServerPlayer.class).orElse(null);
                if(player==null)return;
                screens.put(player.uniqueId(), screen);
                Inventory backing = Inventory.builder().slots(screen.size).completeStructure().plugin(plugin.container).build();
                ViewableInventory.Builder viewBuilder = ViewableInventory.builder()
                    .type(containerType(screen.size))
                    .slots(backing.slots(), 0)
                    .completeStructure()
                    .plugin(plugin.container);
                ViewableInventory inventory = (ViewableInventory)viewBuilder.build();
                for(Screen.Entry entry : screen.entries){
                    if(entry.slot>=0&&entry.slot<screen.size){
                        SpongeVersions.inventory.set(inventory, entry.slot, render(entry));
                    }
                }
                InventoryMenu menu = inventory.asMenu();
                menu.setTitle(Component.text(screen.title));
                menu.setReadOnly(true);
                inventories.put(player.uniqueId(), inventory);
                menu.registerClose((cause, container) -> {
                    UUID id = player.uniqueId();
                    if(!inventories.remove(id, inventory))return;
                    screens.remove(id);
                    if(screen.onClose!=null){
                        plugin.connector.schedule(1, () -> {
                            if(Sponge.server().player(id).orElse(null)==player
                                    &&!SpongeNativeInventory.isViewingInventory(player)&&!inputs.containsKey(id)){
                                screen.onClose.run();
                            }
                        });
                    }
                });
                menu.registerSlotClick((cause, container, slot, index, type) -> {
                    Screen.Click click = translateClick(type);
                    if(click!=null&&index>=0&&index<screen.size){
                        queueClick(player, screen, inventory, index, click);
                    }
                    return false;
                });
                menu.open(player);
            }
            public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                ServerPlayer player = source.first(ServerPlayer.class).orElse(null);
                if(player==null)return;
                forget(player.uniqueId());
                SpongeNativeInventory.close(player);
                inputs.put(player.uniqueId(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                String suffix = initialValue==null||initialValue.isEmpty()?"":" | Current: "+initialValue;
                player.sendMessage(legacy("§e"+title+suffix));
                player.sendMessage(legacy("§7Enter the new value in chat, or type cancel."));
            }
        };
    }
    void forget(UUID player){screens.remove(player); inventories.remove(player); inputs.remove(player);}
    ViewableInventory inventory(ServerPlayer player){return inventories.get(player.uniqueId());}
    List<String> entries(ServerPlayer player){
        List<String> result = new ArrayList<>();
        ViewableInventory inv = inventories.get(player.uniqueId());
        if(inv==null)return result;
        for(Slot slot : inv.slots()){
            ItemStack item = slot.peek();
            if(item.isEmpty())result.add("");
            else result.add(item.get(Keys.CUSTOM_NAME).map(PlainTextComponentSerializer.plainText()::serialize).orElse(""));
        }
        return result;
    }
    void click(ServerPlayer player, int slot){click(player, slot, Screen.Click.LEFT);}
    void click(ServerPlayer player, int slot, Screen.Click click){
        Screen screen = screens.get(player.uniqueId());
        if(screen==null)return;
        Screen.Entry entry = screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void queueClick(ServerPlayer player, Screen screen, ViewableInventory inventory, int slot, Screen.Click click){
        plugin.connector.schedule(1, () -> {
            if(Sponge.server().player(player.uniqueId()).orElse(null)==player
                    &&screens.get(player.uniqueId())==screen
                    &&inventories.get(player.uniqueId())==inventory){
                click(player, slot, click);
            }
        });
    }
    void queueInput(ServerPlayer player, Consumer<String> input, String text){
        UUID id = player.uniqueId();
        plugin.connector.schedule(1, () -> {
            if(Sponge.server().player(id).orElse(null)==player&&inputs.remove(id, input))input.accept(text);
        });
    }
    void submit(ServerPlayer player, String text){
        Consumer<String> input = inputs.remove(player.uniqueId());
        if(input!=null)input.accept(text);
    }
    @Listener public void onChat(PlayerChatEvent event){
        ServerPlayer player = event.cause().first(ServerPlayer.class).orElse(null);
        if(player==null||!(event instanceof Cancellable))return;
        Consumer<String> input = inputs.get(player.uniqueId());
        if(input==null)return;
        ((Cancellable)event).setCancelled(true);
        queueInput(player, input, PlainTextComponentSerializer.plainText().serialize(event.originalMessage()));
    }
    @Override public CommandResult process(CommandCause source, ArgumentReader.Mutable arguments){
        String text = arguments.remaining();
        TreeFellerCommands.execute(audience(source), text.isEmpty()?new String[0]:text.split(" "));
        return CommandResult.success();
    }
    @Override public List<CommandCompletion> complete(CommandCause source, ArgumentReader.Mutable arguments){
        List<CommandCompletion> result = new ArrayList<>();
        TreeFellerCommands.complete(audience(source), arguments.remaining().split(" ", -1))
            .forEach(value -> result.add(CommandCompletion.of(value)));
        return result;
    }
    @Override public boolean canExecute(CommandCause source){return true;}
    @Override public Optional<Component> shortDescription(CommandCause source){return Optional.of(Component.text("Configure Tree Feller"));}
    @Override public Optional<Component> extendedDescription(CommandCause source){return shortDescription(source);}
    @Override public Component usage(CommandCause source){return Component.text("/treefeller");}
}
