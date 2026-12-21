package com.thizthizzydizzy.treefeller.platform.forge.version.v1_7_10;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.command.ICommandSender;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.command.CommandBase;
import net.minecraft.entity.player.EntityPlayer;
final class Forge17Controls{
    private final Forge17Backend backend;
    final Map<UUID, Screen> screens = new HashMap<>();
    final Map<UUID, InventoryBasic> inventories = new HashMap<>();
    final Map<UUID, Consumer<String>> inputs = new ConcurrentHashMap<>();
    Forge17Controls(Forge17Backend backend){this.backend = backend;}
    CommandBase command(){
        return new CommandBase(){
            @Override public String func_71517_b(){return "treefeller";}
            @Override public List<String> func_71514_a(){return Collections.singletonList("tf");}
            @Override public String func_71518_a(ICommandSender sender){return "/treefeller";}
            @Override public boolean func_71519_b(ICommandSender sender){return true;}
            @Override public void func_71515_b(ICommandSender sender, String[] args){
                TreeFellerCommands.execute(audience(sender), args);
            }
            @Override public List<String> func_71516_a(ICommandSender sender, String[] args){
                return TreeFellerCommands.complete(audience(sender), args);
            }
            @Override public int compareTo(Object other){return func_71517_b().compareTo(((net.minecraft.command.ICommand)other).func_71517_b());}
        };
    }
    private ControlAudience audience(ICommandSender sender){
        return new ControlAudience(){
            @Override public boolean hasPermission(String permission){
                if(!(sender instanceof EntityPlayerMP))return true;
                EntityPlayerMP player = (EntityPlayerMP)sender;
                boolean op = backend.server.func_71203_ab().func_152596_g(player.func_146103_bH());
                return ForgePermissions.hasPermission(player.func_110124_au(), op, permission);
            }
            @Override public void sendMessage(String message){
                sender.func_145747_a(new ChatComponentText(message));
            }
            @Override public IPlayerConnector player(){
                return sender instanceof EntityPlayerMP ? backend.player((EntityPlayerMP)sender) : null;
            }
            @Override public void show(Screen screen){
                if(!(sender instanceof EntityPlayerMP))return;
                EntityPlayerMP player = (EntityPlayerMP)sender;
                screens.put(player.func_110124_au(), screen);
                String title = screen.title.length()>32 ? screen.title.substring(0, 32) : screen.title;
                InventoryBasic inv = new InventoryBasic(title, true, screen.size);
                for(Screen.Entry entry : screen.entries)inv.func_70299_a(entry.slot, icon(entry));
                inventories.put(player.func_110124_au(), inv);
                player.func_71007_a(inv);
                // Keep the window ID that vanilla just sent to the client.
                ControlContainer menu = new ControlContainer(player.field_71071_by, inv, player, screen);
                menu.field_75152_c = player.field_71070_bA.field_75152_c;
                player.field_71070_bA = menu;
                menu.func_75132_a(player);
            }
            @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
                if(!(sender instanceof EntityPlayerMP))return;
                EntityPlayerMP player = (EntityPlayerMP)sender;
                forget(player.func_110124_au());
                player.func_71053_j();
                inputs.put(player.func_110124_au(), text -> {
                    if(text.equalsIgnoreCase("cancel"))cancel.run();
                    else submit.accept(text);
                });
                player.func_145747_a(new ChatComponentText(title+" (current: "+initialValue+"; type cancel to cancel)"));
            }
        };
    }
    private static ItemStack icon(Screen.Entry entry){
        ItemStack stack;
        String material = entry.icon.equals("barrier") ? "redstone_block" : entry.icon.replace("_concrete", "_wool");
        try{stack = Forge17Materials.item(material);}
        catch(IllegalArgumentException unavailable){stack = Forge17Materials.item("paper");}
        stack.field_77994_a = entry.count;
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagCompound display = new NBTTagCompound();
        display.func_74778_a("Name", entry.title);
        if(!entry.lore.isEmpty()){
            NBTTagList lore = new NBTTagList();
            for(String line : entry.lore)lore.func_74742_a(new NBTTagString(line));
            display.func_74782_a("Lore", lore);
        }
        tag.func_74782_a("display", display);
        if(entry.glint)tag.func_74782_a("ench", new NBTTagList());
        stack.func_77982_d(tag);
        return stack;
    }
    boolean onChat(EntityPlayerMP player, String message){
        Consumer<String> input = inputs.get(player.func_110124_au());
        if(input==null)return true;
        UUID id = player.func_110124_au();
        backend.connector.schedule(1, () -> {
            if(inputs.remove(id, input))input.accept(message);
        });
        return false;
    }
    void forget(UUID playerId){
        screens.remove(playerId);
        inventories.remove(playerId);
        inputs.remove(playerId);
    }
    List<ControlSlot> slots(EntityPlayerMP player){
        List<ControlSlot> slots = new ArrayList<>();
        Screen screen = screens.get(player.func_110124_au());
        InventoryBasic container = inventories.get(player.func_110124_au());
        if(screen==null||container==null)return slots;
        for(int slot = 0; slot<screen.size; slot++){
            ItemStack item = container.func_70301_a(slot);
            if(item==null){
                slots.add(new ControlSlot(slot, "", 0, "", Collections.emptyList()));
                continue;
            }
            NBTTagList lines = item.func_77978_p().func_74775_l("display").func_150295_c("Lore", 8);
            List<String> lore = new ArrayList<>();
            for(int index = 0; index<lines.func_150303_d(); index++)lore.add(plain(lines.func_150307_f(index)));
            slots.add(new ControlSlot(slot, Forge17Materials.name(item), item.field_77994_a, plain(item.func_82833_r()), lore));
        }
        return slots;
    }
    private static String plain(String text){return text.replaceAll("§[0-9A-FK-ORa-fk-or]", "");}
    void submit(EntityPlayerMP player, String text){
        Consumer<String> input = inputs.remove(player.func_110124_au());
        if(input!=null)input.accept(text);
    }
    private final class ControlContainer extends ContainerChest{
        private final EntityPlayerMP owner;
        private final Screen screen;
        private final InventoryBasic container;
        ControlContainer(IInventory playerInv, InventoryBasic container, EntityPlayerMP owner, Screen screen){
            super(playerInv, container);
            this.owner = owner;
            this.screen = screen;
            this.container = container;
        }
        @Override public ItemStack func_75144_a(int slotId, int button, int mode, EntityPlayer player){
            backend.connector.schedule(1, () -> {
                if(owner.field_71070_bA!=this||inventories.get(owner.func_110124_au())!=container)return;
                if(slotId>=0 && slotId<screen.size && (mode==0||mode==1) && (button==0||button==1)){
                    Screen.Entry entry = screen.entryAt(slotId);
                    if(entry!=null&&entry.onClick!=null)entry.onClick.accept(Screen.Click.of(button==1, mode==1));
                }
                // Undo any inventory changes the client predicted for this click.
                if(owner.field_71070_bA==this)owner.func_71120_a(this);
            });
            return null;
        }
        @Override public void func_75134_a(EntityPlayer player){
            super.func_75134_a(player);
            UUID id = owner.func_110124_au();
            if(!inventories.remove(id, container))return;
            screens.remove(id);
            if(screen.onClose!=null){
                backend.connector.schedule(1, () -> {
                    if(backend.server.func_71203_ab().field_72404_b.contains(owner)
                            &&owner.field_71070_bA==owner.field_71069_bz&&!inputs.containsKey(id)){
                        screen.onClose.run();
                    }
                });
            }
        }
    }
}
