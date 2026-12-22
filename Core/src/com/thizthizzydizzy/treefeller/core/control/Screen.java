package com.thizthizzydizzy.treefeller.core.control;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
/** Platform-independent inventory menu model. Renderers translate slots, icons, text, and clicks. */
public final class Screen{
    public final String title;
    public final int size;
    public final List<Entry> entries;
    /** Invoked after the player dismisses a submenu. Null for the root screen. */
    public final Runnable onClose;
    public Screen(String title, int size, List<Entry> entries, Runnable onClose){
        if(size<9||size>54||size%9!=0)throw new IllegalArgumentException("Invalid screen size: "+size);
        this.title = title;
        this.onClose = onClose;
        this.size = size;
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
    }
    public Entry entryAt(int slot){
        for(Entry entry : entries)if(entry.slot==slot)return entry;
        return null;
    }
    public enum Click{
        LEFT, RIGHT, SHIFT_LEFT, SHIFT_RIGHT;
        public static Click of(boolean right, boolean shift){
            if(shift)return right ? SHIFT_RIGHT : SHIFT_LEFT;
            return right ? RIGHT : LEFT;
        }
    }
    public static final class Entry{
        public final int slot;
        public final String icon;
        public final int count;
        public final boolean glint;
        public final String title;
        public final List<String> lore;
        public final Consumer<Click> onClick;
        public Entry(int slot, String icon, int count, boolean glint, String title, List<String> lore, Consumer<Click> onClick){
            this.slot = slot;
            this.icon = icon==null||icon.isEmpty()?"paper":icon;
            this.count = Math.max(1, Math.min(64, count));
            this.glint = glint;
            this.title = title==null?"":title;
            this.lore = lore==null?Collections.emptyList():Collections.unmodifiableList(new ArrayList<>(lore));
            this.onClick = onClick;
        }
        public Entry(int slot, String icon, int count, boolean glint, String title, List<String> lore, Runnable onLeftClick){
            this(slot, icon, count, glint, title, lore, onLeftClick==null?null:(Consumer<Click>)(click -> {
                if(click==Click.LEFT)onLeftClick.run();
            }));
        }
        public Entry(int slot, String icon, int count, String title, List<String> lore, Consumer<Click> onClick){
            this(slot, icon, count, false, title, lore, onClick);
        }
        public Entry(int slot, String icon, int count, String title, List<String> lore, Runnable onLeftClick){
            this(slot, icon, count, false, title, lore, onLeftClick);
        }
        public Entry(int slot, String icon, String title, List<String> lore, Consumer<Click> onClick){
            this(slot, icon, 1, false, title, lore, onClick);
        }
        public Entry(int slot, String icon, String title, List<String> lore, Runnable onLeftClick){
            this(slot, icon, 1, false, title, lore, onLeftClick);
        }
        public static Entry label(int slot, String icon, String title, List<String> lore){
            return new Entry(slot, icon, 1, false, title, lore, (Consumer<Click>)null);
        }
        public Entry withOnClick(Consumer<Click> handler){
            return new Entry(slot, icon, count, glint, title, lore, handler);
        }
    }
}
