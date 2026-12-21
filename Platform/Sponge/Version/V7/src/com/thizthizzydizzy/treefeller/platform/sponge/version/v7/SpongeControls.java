package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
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
import org.spongepowered.api.Sponge;
import org.spongepowered.api.command.CommandCallable;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.CommandSource;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.item.inventory.ClickInventoryEvent;
import org.spongepowered.api.event.item.inventory.InteractInventoryEvent;
import org.spongepowered.api.event.message.MessageChannelEvent;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.enchantment.EnchantmentTypes;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.InventoryArchetypes;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.property.InventoryDimension;
import org.spongepowered.api.item.inventory.property.InventoryTitle;
import org.spongepowered.api.item.inventory.property.SlotIndex;
import org.spongepowered.api.text.Text;
import org.spongepowered.api.text.serializer.TextSerializers;
import org.spongepowered.api.world.Location;
import org.spongepowered.api.world.World;
public final class SpongeControls implements CommandCallable{
    final TreeFellerSponge plugin;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, Inventory> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    SpongeControls(TreeFellerSponge plugin){this.plugin = plugin;}
    private static Text legacy(String text){
        return TextSerializers.LEGACY_FORMATTING_CODE.deserialize(text==null?"":text);
    }
    private static ItemStack render(Screen.Entry entry){
        ItemStack icon = resolveIcon(entry.icon);
        icon.setQuantity(Math.max(1, Math.min(64, entry.count)));
        icon.offer(Keys.DISPLAY_NAME, legacy(entry.title));
        if(!entry.lore.isEmpty()){
            List<Text> lore = new ArrayList<>(entry.lore.size());
            for(String line : entry.lore)lore.add(legacy(line));
            icon.offer(Keys.ITEM_LORE, lore);
        }
        icon.offer(Keys.HIDE_ATTRIBUTES, true);
        icon.offer(Keys.HIDE_MISCELLANEOUS, true);
        if(entry.glint){
            icon.offer(Keys.ITEM_ENCHANTMENTS, Collections.singletonList(Enchantment.of(EnchantmentTypes.UNBREAKING, 1)));
            icon.offer(Keys.HIDE_ENCHANTMENTS, true);
        }
        return icon;
    }
    private static ItemStack resolveIcon(String name){
        if(name!=null&&!name.isEmpty()){
            try{return SpongeMaterials.item(name);}catch(IllegalArgumentException ignored){}
            String alias = null;
            switch(name){
                case "note_block":alias = "noteblock";break;
                case "oak_planks":alias = "planks";break;
                case "dead_bush":alias = "deadbush";break;
                default:break;
            }
            if(alias!=null){
                try{return SpongeMaterials.item(alias);}catch(IllegalArgumentException ignored){}
            }
        }
        return SpongeMaterials.item("paper");
    }
    ControlAudience audience(CommandSource source){
        return new ControlAudience(){
            public boolean hasPermission(String permission){return source.hasPermission(permission);}
            public void sendMessage(String message){source.sendMessage(legacy(message));}
            public IPlayerConnector player(){return source instanceof Player?plugin.player((Player)source):null;}
            public void show(Screen screen){
                if(!(source instanceof Player))return;
                Player p = (Player)source;
                screens.put(p.getUniqueId(), screen);
                Inventory inventory = Inventory.builder()
                    .of(InventoryArchetypes.CHEST)
                    .property(InventoryDimension.of(9, screen.size/9))
                    .property(InventoryTitle.of(legacy(screen.title)))
                    .build(plugin);
                int idx = 0;
                for(Inventory slot : inventory.slots()){
                    Screen.Entry entry = screen.entryAt(idx++);
                    if(entry!=null)slot.set(render(entry));
                }
                inventories.put(p.getUniqueId(), inventory);
                p.openInventory(inventory);
            }
            public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                if(!(source instanceof Player))return;
                Player p = (Player)source;
                forget(p.getUniqueId());
                p.closeInventory();
                inputs.put(p.getUniqueId(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                String suffix = initialValue==null||initialValue.isEmpty()?"":" | Current: "+initialValue;
                p.sendMessage(legacy("§e"+title+suffix));
                p.sendMessage(legacy("§7Enter the new value in chat, or type cancel."));
            }
        };
    }
    void forget(UUID player){screens.remove(player); inventories.remove(player); inputs.remove(player);}
    Inventory inventory(Player player){return inventories.get(player.getUniqueId());}
    List<String> entries(Player player){
        List<String> result = new ArrayList<>();
        Inventory inv = inventories.get(player.getUniqueId());
        if(inv==null)return result;
        for(Inventory slot : inv.slots()){
            ItemStack item = slot.peek().orElse(null);
            if(item==null||item.isEmpty())result.add("");
            else result.add(item.get(Keys.DISPLAY_NAME).map(Text::toPlain).orElse(""));
        }
        return result;
    }
    void click(Player player, int slot){click(player, slot, Screen.Click.LEFT);}
    void click(Player player, int slot, Screen.Click click){
        Screen screen = screens.get(player.getUniqueId());
        if(screen==null)return;
        Screen.Entry entry = screen.entryAt(slot);
        if(entry!=null&&entry.onClick!=null)entry.onClick.accept(click);
    }
    void queueClick(Player player, Screen screen, Inventory inventory, int slot, Screen.Click click){
        plugin.connector.schedule(1, () -> {
            if(Sponge.getServer().getPlayer(player.getUniqueId()).orElse(null)==player
                    &&screens.get(player.getUniqueId())==screen
                    &&inventories.get(player.getUniqueId())==inventory){
                click(player, slot, click);
            }
        });
    }
    void queueInput(Player player, Consumer<String> input, String text){
        UUID id = player.getUniqueId();
        plugin.connector.schedule(1, () -> {
            if(Sponge.getServer().getPlayer(id).orElse(null)==player&&inputs.remove(id, input))input.accept(text);
        });
    }
    void submit(Player player, String text){
        Consumer<String> input = inputs.remove(player.getUniqueId());
        if(input!=null)input.accept(text);
    }
    private static Screen.Click translateClick(ClickInventoryEvent event){
        if(event instanceof ClickInventoryEvent.Shift.Primary)return Screen.Click.SHIFT_LEFT;
        if(event instanceof ClickInventoryEvent.Shift.Secondary)return Screen.Click.SHIFT_RIGHT;
        if(event instanceof ClickInventoryEvent.Secondary)return Screen.Click.RIGHT;
        if(event instanceof ClickInventoryEvent.Primary)return Screen.Click.LEFT;
        return null;
    }
    @Listener public void onClick(ClickInventoryEvent event){
        Player player = event.getCause().first(Player.class).orElse(null);
        if(player==null||!screens.containsKey(player.getUniqueId()))return;
        Inventory inventory = inventories.get(player.getUniqueId());
        if(inventory==null||!event.getTargetInventory().containsInventory(inventory))return;
        event.setCancelled(true);
        Screen.Click click = translateClick(event);
        if(click==null)return;
        Screen screen = screens.get(player.getUniqueId());
        event.getSlot().flatMap(slot -> slot.getInventoryProperty(SlotIndex.class)).ifPresent(index -> {
            int raw = index.getValue();
            if(raw>=0&&raw<screen.size)queueClick(player, screen, inventory, raw, click);
        });
    }
    @Listener public void onClose(InteractInventoryEvent.Close event){
        Player player = event.getCause().first(Player.class).orElse(null);
        if(player==null)return;
        Inventory inventory = inventories.get(player.getUniqueId());
        if(inventory!=null&&event.getTargetInventory().containsInventory(inventory)){
            UUID id = player.getUniqueId();
            inventories.remove(id);
            Screen screen = screens.remove(id);
            if(screen!=null&&screen.onClose!=null){
                plugin.connector.schedule(1, () -> {
                    if(Sponge.getServer().getPlayer(id).orElse(null)==player
                            &&!SpongeNativeInventory.isViewingInventory(player)&&!inputs.containsKey(id)){
                        screen.onClose.run();
                    }
                });
            }
        }
    }
    @Listener public void onChat(MessageChannelEvent.Chat event){
        Player player = event.getCause().first(Player.class).orElse(null);
        if(player==null)return;
        Consumer<String> input = inputs.get(player.getUniqueId());
        if(input==null)return;
        event.setCancelled(true);
        queueInput(player, input, event.getRawMessage().toPlain());
    }
    @Override public CommandResult process(CommandSource source, String arguments){
        TreeFellerCommands.execute(audience(source), arguments.isEmpty()?new String[0]:arguments.split(" "));
        return CommandResult.success();
    }
    @Override public List<String> getSuggestions(CommandSource source, String arguments, Location<World> location){
        return TreeFellerCommands.complete(audience(source), arguments.split(" ", -1));
    }
    @Override public boolean testPermission(CommandSource source){return true;}
    @Override public Optional<Text> getShortDescription(CommandSource source){return Optional.of(Text.of("Configure Tree Feller"));}
    @Override public Optional<Text> getHelp(CommandSource source){return getShortDescription(source);}
    @Override public Text getUsage(CommandSource source){return Text.of("/treefeller");}
}
