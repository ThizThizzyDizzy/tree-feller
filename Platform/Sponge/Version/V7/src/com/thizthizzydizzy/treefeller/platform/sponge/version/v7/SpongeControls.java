package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.event.item.inventory.InteractInventoryEvent;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.control.TreeFellerCommands;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.spongepowered.api.command.CommandCallable;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.CommandSource;
import org.spongepowered.api.data.key.Keys;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.item.inventory.ClickInventoryEvent;
import org.spongepowered.api.event.message.MessageChannelEvent;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.item.inventory.InventoryArchetypes;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.property.InventoryTitle;
import org.spongepowered.api.item.inventory.property.SlotIndex;
import org.spongepowered.api.text.Text;
import org.spongepowered.api.world.Location;
import org.spongepowered.api.world.World;
public final class SpongeControls implements CommandCallable{
    final TreeFellerSponge plugin;
    final Map<UUID,Screen> screens=new HashMap<>();
    final Map<UUID,Inventory> inventories=new HashMap<>();
    final Map<UUID,Consumer<String>> inputs=new ConcurrentHashMap<>();
    SpongeControls(TreeFellerSponge plugin){this.plugin=plugin;}
    ControlAudience audience(CommandSource source){return new ControlAudience(){
        public boolean hasPermission(String permission){return source.hasPermission(permission);}
        public void sendMessage(String message){source.sendMessage(Text.of(message));}
        public IPlayerConnector player(){return source instanceof Player?plugin.player((Player)source):null;}
        public void show(Screen screen){
            if(!(source instanceof Player))return;Player p=(Player)source;screens.put(p.getUniqueId(),screen);
            Inventory inventory=Inventory.builder().of(InventoryArchetypes.DOUBLE_CHEST).property(InventoryTitle.of(Text.of(screen.title))).build(plugin);
            int i=0;for(Inventory slot:inventory.slots()){if(i>=screen.entries.size())break;Screen.Entry entry=screen.entries.get(i++);ItemStack icon=SpongeMaterials.item("paper");icon.offer(Keys.DISPLAY_NAME,Text.of(entry.title));icon.offer(Keys.ITEM_LORE,Collections.singletonList(Text.of(entry.description)));slot.set(icon);}
            inventories.put(p.getUniqueId(),inventory);p.openInventory(inventory);
        }
        public void requestText(String title,String initialValue,Consumer<String> submit,Runnable cancel){
            if(!(source instanceof Player))return;Player p=(Player)source;p.closeInventory();inputs.put(p.getUniqueId(),text -> {if(text.equalsIgnoreCase("cancel"))cancel.run();else submit.accept(text);});p.sendMessage(Text.of(title+" (current: "+initialValue+"; type cancel to cancel)"));
        }
    };}
    void forget(UUID player){screens.remove(player);inventories.remove(player);inputs.remove(player);}
    List<String> entries(Player player){List<String> entries=new ArrayList<>();Screen screen=screens.get(player.getUniqueId());if(screen!=null)screen.entries.forEach(e -> entries.add(e.title));return entries;}
    void click(Player player,int slot){Screen screen=screens.get(player.getUniqueId());if(screen!=null&&slot>=0&&slot<screen.entries.size())screen.entries.get(slot).activate.run();}
    void queueClick(Player player,Screen screen,Inventory inventory,int slot){
        plugin.connector.schedule(1,() -> {if(Sponge.getServer().getPlayer(player.getUniqueId()).orElse(null)==player&&screens.get(player.getUniqueId())==screen&&inventories.get(player.getUniqueId())==inventory)click(player,slot);});
    }
    void queueInput(Player player,Consumer<String> input,String text){
        UUID id=player.getUniqueId();
        plugin.connector.schedule(1,() -> {if(Sponge.getServer().getPlayer(id).orElse(null)==player&&inputs.remove(id,input))input.accept(text);});
    }
    void submit(Player player,String text){Consumer<String> input=inputs.remove(player.getUniqueId());if(input!=null)input.accept(text);}
    @Listener public void onClick(ClickInventoryEvent event){Player player=event.getCause().first(Player.class).orElse(null);if(player==null||!screens.containsKey(player.getUniqueId())||!event.getTargetInventory().containsInventory(inventories.get(player.getUniqueId())))return;event.setCancelled(true);Screen screen=screens.get(player.getUniqueId());Inventory inventory=inventories.get(player.getUniqueId());event.getSlot().flatMap(slot -> slot.getInventoryProperty(SlotIndex.class)).ifPresent(index -> queueClick(player,screen,inventory,index.getValue()));}
    @Listener public void onClose(InteractInventoryEvent.Close event){
        Player player=event.getCause().first(Player.class).orElse(null);if(player==null)return;
        Inventory inventory=inventories.get(player.getUniqueId());
        if(inventory!=null&&event.getTargetInventory().containsInventory(inventory)){inventories.remove(player.getUniqueId());screens.remove(player.getUniqueId());}
    }
    @Listener public void onChat(MessageChannelEvent.Chat event){
        Player player=event.getCause().first(Player.class).orElse(null);if(player==null)return;
        Consumer<String> input=inputs.get(player.getUniqueId());if(input==null)return;
        event.setCancelled(true);queueInput(player,input,event.getRawMessage().toPlain());
    }
    @Override public CommandResult process(CommandSource source,String arguments){TreeFellerCommands.execute(audience(source),arguments.isEmpty()?new String[0]:arguments.split(" "));return CommandResult.success();}
    @Override public List<String> getSuggestions(CommandSource source,String arguments,Location<World> location){return TreeFellerCommands.complete(audience(source),arguments.split(" ",-1));}
    @Override public boolean testPermission(CommandSource source){return true;}
    @Override public Optional<Text> getShortDescription(CommandSource source){return Optional.of(Text.of("Configure Tree Feller"));}
    @Override public Optional<Text> getHelp(CommandSource source){return getShortDescription(source);}
    @Override public Text getUsage(CommandSource source){return Text.of("/treefeller");}
}
