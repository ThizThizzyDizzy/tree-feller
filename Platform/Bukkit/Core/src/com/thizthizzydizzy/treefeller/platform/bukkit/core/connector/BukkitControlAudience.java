package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.ControlAudience;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.TreeFellerBukkit;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
/** Bukkit rendering and event translation only. */
public final class BukkitControlAudience implements ControlAudience{
    private final TreeFellerBukkit plugin;
    private final CommandSender sender;
    private final Renderer renderer;
    public BukkitControlAudience(TreeFellerBukkit plugin, CommandSender sender, Renderer renderer){
        this.plugin = plugin;
        this.sender = sender;
        this.renderer = renderer;
    }
    @Override public boolean hasPermission(String permission){return sender.hasPermission(permission);}
    @Override public void sendMessage(String message){sender.sendMessage(message);}
    @Override public IPlayerConnector player(){return sender instanceof Player?plugin.getPlayerConnector((Player)sender):null;}
    @Override public void show(Screen screen){if(sender instanceof Player)renderer.show((Player)sender, screen);}
    @Override public void requestText(String title, String initialValue, Consumer<String> submit, Runnable cancel){
        if(!(sender instanceof Player))return;
        Player player = (Player)sender;
        renderer.input.put(player.getUniqueId(), new Input(submit, cancel));
        player.closeInventory();
        String suffix = initialValue==null||initialValue.isEmpty()?"":" | Current: "+initialValue;
        player.sendMessage("§e"+title+suffix);
        player.sendMessage("§7Enter the new value in chat, or type cancel.");
    }
    private static final class Input{
        final Consumer<String> submit;
        final Runnable cancel;
        Input(Consumer<String> submit, Runnable cancel){this.submit = submit; this.cancel = cancel;}
    }
    static boolean isControlInventory(Inventory inventory){return inventory.getHolder() instanceof View;}
    private static final class View implements InventoryHolder{
        final Screen screen;
        Inventory inventory;
        View(Screen screen){this.screen = screen;}
        @Override public Inventory getInventory(){return inventory;}
    }
    public static final class Renderer implements Listener{
        private final TreeFellerBukkit plugin;
        private final Map<UUID, Input> input = new ConcurrentHashMap<>();
        private static final ItemFlag EXTRA_TOOLTIP_FLAG = resolveTooltipFlag();
        private static final Enchantment GLINT_ENCHANT = resolveGlintEnchant();
        public Renderer(TreeFellerBukkit plugin){this.plugin = plugin;}
        private static Enchantment resolveGlintEnchant(){
            for(String name : new String[]{"UNBREAKING", "DURABILITY"}){
                Enchantment e = Enchantment.getByName(name);
                if(e!=null)return e;
            }
            Enchantment[] all = Enchantment.values();
            return all.length>0?all[0]:null;
        }
        private static ItemFlag resolveTooltipFlag(){
            for(String name : new String[]{"HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS"}){
                try{return ItemFlag.valueOf(name);}catch(IllegalArgumentException ignored){}
            }
            return null;
        }
        private static ItemStack resolveItem(String icon, int count){
            int amount = Math.max(1, Math.min(64, count));
            if(icon!=null&&!icon.isEmpty()){
                try{
                    Object nativeMat = Identifiers.nativeValue(IdentifierType.ITEM, icon);
                    if(nativeMat instanceof Material&&nativeMat!=Material.AIR){
                        return new ItemStack((Material)nativeMat, amount);
                    }
                }catch(IllegalArgumentException ignored){}
                String clean = icon.toLowerCase(Locale.ROOT);
                if(clean.startsWith("minecraft:"))clean = clean.substring("minecraft:".length());
                Material direct = Material.matchMaterial(clean);
                if(direct!=null&&direct!=Material.AIR){
                    return new ItemStack(direct, amount);
                }
                ItemStack legacy = legacyItem(clean, amount);
                if(legacy!=null)return legacy;
            }
            return new ItemStack(Material.PAPER, amount);
        }
        @SuppressWarnings("deprecation")
        private static ItemStack legacyItem(String name, int amount){
            switch(name){
                case "red_stained_glass_pane":return typed("STAINED_GLASS_PANE", amount, (short)14);
                case "green_concrete":return coloredBlock(amount, (short)13);
                case "lime_concrete":return coloredBlock(amount, (short)5);
                case "red_concrete":return coloredBlock(amount, (short)14);
                case "black_concrete":return coloredBlock(amount, (short)15);
                case "orange_concrete":return coloredBlock(amount, (short)1);
                case "green_terracotta":return typed("STAINED_CLAY", amount, (short)13);
                case "red_terracotta":return typed("STAINED_CLAY", amount, (short)14);
                case "grass_block":return typed("GRASS", amount, (short)0);
                case "oak_sapling":return typed("SAPLING", amount, (short)0);
                case "spruce_sapling":return typed("SAPLING", amount, (short)1);
                case "birch_sapling":return typed("SAPLING", amount, (short)2);
                case "jungle_sapling":return typed("SAPLING", amount, (short)3);
                case "acacia_sapling":return typed("SAPLING", amount, (short)4);
                case "dark_oak_sapling":return typed("SAPLING", amount, (short)5);
                case "oak_log":return typed("LOG", amount, (short)0);
                case "spruce_log":return typed("LOG", amount, (short)1);
                case "birch_log":return typed("LOG", amount, (short)2);
                case "jungle_log":return typed("LOG", amount, (short)3);
                case "acacia_log":return typed("LOG_2", amount, (short)0);
                case "dark_oak_log":return typed("LOG_2", amount, (short)1);
                case "oak_leaves":return typed("LEAVES", amount, (short)0);
                case "spruce_leaves":return typed("LEAVES", amount, (short)1);
                case "birch_leaves":return typed("LEAVES", amount, (short)2);
                case "jungle_leaves":return typed("LEAVES", amount, (short)3);
                case "acacia_leaves":return typed("LEAVES_2", amount, (short)0);
                case "dark_oak_leaves":return typed("LEAVES_2", amount, (short)1);
                case "comparator":return typed("REDSTONE_COMPARATOR", amount, (short)0);
                case "repeater":return typed("DIODE", amount, (short)0);
                case "clock":return typed("WATCH", amount, (short)0);
                case "writable_book":return typed("BOOK_AND_QUILL", amount, (short)0);
                case "golden_axe":return typed("GOLD_AXE", amount, (short)0);
                case "wooden_axe":return typed("WOOD_AXE", amount, (short)0);
                case "oak_planks":return typed("WOOD", amount, (short)0);
                case "podzol":return typed("DIRT", amount, (short)2);
                case "ender_eye":return typed("EYE_OF_ENDER", amount, (short)0);
                case "melon_slice":return typed("MELON", amount, (short)0);
                case "crafting_table":return typed("WORKBENCH", amount, (short)0);
                case "piston":return typed("PISTON_BASE", amount, (short)0);
                case "command_block":return typed("COMMAND", amount, (short)0);
                case "experience_bottle":return typed("EXP_BOTTLE", amount, (short)0);
                case "iron_bars":return typed("IRON_FENCE", amount, (short)0);
                default:return null;
            }
        }
        @SuppressWarnings("deprecation")
        private static ItemStack coloredBlock(int amount, short data){
            ItemStack concrete = typed("CONCRETE", amount, data);
            return concrete!=null?concrete:typed("WOOL", amount, data);
        }
        @SuppressWarnings("deprecation")
        private static ItemStack typed(String materialName, int amount, short data){
            Material mat = Material.matchMaterial(materialName);
            if(mat==null||mat==Material.AIR)return null;
            return new ItemStack(mat, amount, data);
        }
        private static ItemStack render(Screen.Entry entry){
            ItemStack item = resolveItem(entry.icon, entry.count);
            ItemMeta meta = item.getItemMeta();
            if(meta!=null){
                meta.setDisplayName(entry.title);
                if(!entry.lore.isEmpty())meta.setLore(entry.lore);
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                if(EXTRA_TOOLTIP_FLAG!=null)meta.addItemFlags(EXTRA_TOOLTIP_FLAG);
                if(entry.glint&&GLINT_ENCHANT!=null){
                    meta.addEnchant(GLINT_ENCHANT, 1, true);
                    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                }
                item.setItemMeta(meta);
            }
            return item;
        }
        void show(Player player, Screen screen){
            input.remove(player.getUniqueId());
            View view = new View(screen);
            String title = screen.title.length()<=32?screen.title:screen.title.substring(0, 32);
            view.inventory = Bukkit.createInventory(view, screen.size, title);
            for(Screen.Entry entry : screen.entries){
                if(entry.slot>=0&&entry.slot<screen.size){
                    view.inventory.setItem(entry.slot, render(entry));
                }
            }
            player.openInventory(view.inventory);
        }
        private static Screen.Click translateClick(ClickType click){
            if(click==null)return Screen.Click.LEFT;
            switch(click){
                case LEFT:return Screen.Click.LEFT;
                case RIGHT:return Screen.Click.RIGHT;
                case SHIFT_LEFT:return Screen.Click.SHIFT_LEFT;
                case SHIFT_RIGHT:return Screen.Click.SHIFT_RIGHT;
                default:return null;
            }
        }
        @EventHandler public void click(InventoryClickEvent event){
            Inventory top = event.getView().getTopInventory();
            if(top==null||!(top.getHolder() instanceof View))return;
            event.setCancelled(true);
            if(!(event.getWhoClicked() instanceof Player))return;
            View view = (View)top.getHolder();
            int slot = event.getRawSlot();
            if(slot<0||slot>=view.screen.size)return;
            Screen.Entry entry = view.screen.entryAt(slot);
            if(entry==null||entry.onClick==null)return;
            Screen.Click click = translateClick(event.getClick());
            if(click==null)return;
            Player player = (Player)event.getWhoClicked();
            plugin.scheduling.entity(player, 1, () -> {
                if(!player.isOnline())return;
                Inventory open = player.getOpenInventory().getTopInventory();
                if(open==null||open.getHolder()!=view)return;
                entry.onClick.accept(click);
            });
        }
        @EventHandler public void close(InventoryCloseEvent event){
            Inventory top = event.getView().getTopInventory();
            if(!(top.getHolder() instanceof View)||!(event.getPlayer() instanceof Player))return;
            Player player = (Player)event.getPlayer();
            Runnable onClose = ((View)top.getHolder()).screen.onClose;
            if(onClose==null||input.containsKey(player.getUniqueId()))return;
            plugin.scheduling.entity(player, 1, () -> {
                if(!player.isOnline()||player.isDead()||input.containsKey(player.getUniqueId()))return;
                InventoryType type = player.getOpenInventory().getTopInventory().getType();
                if(type==InventoryType.CRAFTING||type==InventoryType.CREATIVE)onClose.run();
            });
        }
        @EventHandler public void drag(InventoryDragEvent event){
            Inventory top = event.getView().getTopInventory();
            if(top!=null&&top.getHolder() instanceof View)event.setCancelled(true);
        }
        @EventHandler public void chat(AsyncPlayerChatEvent event){
            // The asynchronous event only schedules delivery; callbacks run on the server thread.
            Input pending = input.remove(event.getPlayer().getUniqueId());
            if(pending==null)return;
            event.setCancelled(true);
            String text = event.getMessage();
            plugin.scheduling.entity(event.getPlayer(), 1, () -> {
                if(!event.getPlayer().isOnline())return;
                if(text.equalsIgnoreCase("cancel"))pending.cancel.run();
                else pending.submit.accept(text);
            });
        }
        @EventHandler public void quit(PlayerQuitEvent event){input.remove(event.getPlayer().getUniqueId());}
    }
}
