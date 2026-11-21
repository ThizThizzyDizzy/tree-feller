package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.Sponge;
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
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.command.CommandCause;
import org.spongepowered.api.command.CommandCompletion;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.parameter.ArgumentReader;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.Cancellable;
import org.spongepowered.api.event.message.PlayerChatEvent;
import org.spongepowered.api.item.inventory.ContainerTypes;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.item.inventory.type.ViewableInventory;
import org.spongepowered.api.item.inventory.menu.InventoryMenu;
public final class SpongeControls implements Command.Raw{
    final TreeFellerSponge plugin;
    final Map<UUID,Screen> screens=new HashMap<>();
    final Map<UUID,ViewableInventory> inventories=new HashMap<>();
    final Map<UUID,Consumer<String>> inputs=new ConcurrentHashMap<>();
    SpongeControls(TreeFellerSponge plugin){this.plugin=plugin;}
    ControlAudience audience(CommandCause source){return new ControlAudience(){
        public boolean hasPermission(String permission){return source.hasPermission(permission);}
        public void sendMessage(String message){source.audience().sendMessage(Component.text(message));}
        public IPlayerConnector player(){return source.first(ServerPlayer.class).map(plugin::player).orElse(null);}
        public void show(Screen screen){
            ServerPlayer player=source.first(ServerPlayer.class).orElse(null);if(player==null)return;screens.put(player.uniqueId(),screen);
            ViewableInventory.Builder builder=ViewableInventory.builder().type(ContainerTypes.GENERIC_9X6).fillDummy().completeStructure().plugin(plugin.container);
            ViewableInventory inventory=(ViewableInventory)builder.build();
            for(int i=0;i<Math.min(screen.entries.size(),inventory.capacity());i++){Screen.Entry entry=screen.entries.get(i);ItemStack icon=SpongeMaterials.item("paper");icon.offer(Keys.CUSTOM_NAME,Component.text(entry.title));icon.offer(Keys.LORE,Collections.singletonList(Component.text(entry.description)));SpongeVersions.inventory.set(inventory,i,icon);}
            InventoryMenu menu=inventory.asMenu();menu.setTitle(Component.text(screen.title));menu.setReadOnly(true);
            inventories.put(player.uniqueId(),inventory);
            menu.registerClose((cause,container) -> {if(inventories.remove(player.uniqueId(),inventory))screens.remove(player.uniqueId());});
            menu.registerSlotClick((cause,container,slot,index,type) -> {queueClick(player,screen,inventory,index);return false;});menu.open(player);
        }
        public void requestText(String title,String initialValue,Consumer<String> submit,Runnable cancel){
            ServerPlayer player=source.first(ServerPlayer.class).orElse(null);if(player==null)return;SpongeNativeInventory.close(player);inputs.put(player.uniqueId(),text -> {if(text.equalsIgnoreCase("cancel"))cancel.run();else submit.accept(text);});player.sendMessage(Component.text(title+" (current: "+initialValue+"; type cancel to cancel)"));
        }
    };}
    void forget(UUID player){screens.remove(player);inventories.remove(player);inputs.remove(player);}
    List<String> entries(ServerPlayer player){List<String> entries=new ArrayList<>();Screen screen=screens.get(player.uniqueId());if(screen!=null)screen.entries.forEach(e -> entries.add(e.title));return entries;}
    void click(ServerPlayer player,int slot){Screen screen=screens.get(player.uniqueId());if(screen!=null&&slot>=0&&slot<screen.entries.size())screen.entries.get(slot).activate.run();}
    void queueClick(ServerPlayer player,Screen screen,ViewableInventory inventory,int slot){
        plugin.connector.schedule(1,() -> {if(Sponge.server().player(player.uniqueId()).orElse(null)==player&&screens.get(player.uniqueId())==screen&&inventories.get(player.uniqueId())==inventory)click(player,slot);});
    }
    void queueInput(ServerPlayer player,Consumer<String> input,String text){
        UUID id=player.uniqueId();
        plugin.connector.schedule(1,() -> {if(Sponge.server().player(id).orElse(null)==player&&inputs.remove(id,input))input.accept(text);});
    }
    void submit(ServerPlayer player,String text){Consumer<String> input=inputs.remove(player.uniqueId());if(input!=null)input.accept(text);}
    @Listener public void onChat(PlayerChatEvent event){
        ServerPlayer player=event.cause().first(ServerPlayer.class).orElse(null);if(player==null||!(event instanceof Cancellable))return;
        Consumer<String> input=inputs.get(player.uniqueId());if(input==null)return;
        ((Cancellable)event).setCancelled(true);
        queueInput(player,input,PlainTextComponentSerializer.plainText().serialize(event.originalMessage()));
    }
    @Override public CommandResult process(CommandCause source,ArgumentReader.Mutable arguments){String text=arguments.remaining();TreeFellerCommands.execute(audience(source),text.isEmpty()?new String[0]:text.split(" "));return CommandResult.success();}
    @Override public List<CommandCompletion> complete(CommandCause source,ArgumentReader.Mutable arguments){List<CommandCompletion> result=new ArrayList<>();TreeFellerCommands.complete(audience(source),arguments.remaining().split(" ",-1)).forEach(value -> result.add(CommandCompletion.of(value)));return result;}
    @Override public boolean canExecute(CommandCause source){return true;}
    @Override public Optional<Component> shortDescription(CommandCause source){return Optional.of(Component.text("Configure Tree Feller"));}
    @Override public Optional<Component> extendedDescription(CommandCause source){return shortDescription(source);}
    @Override public Component usage(CommandCause source){return Component.text("/treefeller");}
}
