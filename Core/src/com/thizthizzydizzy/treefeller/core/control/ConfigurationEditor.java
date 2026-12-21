package com.thizthizzydizzy.treefeller.core.control;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.ConfigComment;
import com.thizthizzydizzy.treefeller.core.config.ConfigReader;
import com.thizthizzydizzy.treefeller.core.config.ConfigWriter;
import com.thizthizzydizzy.treefeller.core.config.ISpecialConfigObject;
import com.thizthizzydizzy.treefeller.core.config.structure.BukkitConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.ToolConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.general.DualList;
import com.thizthizzydizzy.treefeller.core.config.structure.general.IntegerRange;
import com.thizthizzydizzy.treefeller.core.config.structure.general.Range;
import com.thizthizzydizzy.treefeller.core.config.structure.message.SingleMessageConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.detection.DecorationConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.section.result.EffectConfiguration;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IBlockDefinition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.Config;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigFactory;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigList;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigObject;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigRenderOptions;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValue;
import com.thizthizzydizzy.treefeller.lib.com.typesafe.config.ConfigValueFactory;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
/** Platform-independent in-game configuration menu with v1-style layout and readability. */
public final class ConfigurationEditor{
    private static final int PAGE_SIZE = 45;
    private static final int WRAP_WIDTH = 42;
    private final ControlAudience source;
    private ConfigurationEditor(ControlAudience source){this.source = source;}
    public static void open(ControlAudience source){
        if(TreeFellerControls.permitted(source, "config")&&TreeFellerControls.requirePlayer(source)){
            new ConfigurationEditor(source).showMain();
        }
    }
    private static final class PathInfo{
        final Field field;
        final Class<?> rawType;
        final Type genericType;
        final boolean nullable;
        PathInfo(Field field, Class<?> rawType, Type genericType, boolean nullable){
            this.field = field;
            this.rawType = rawType;
            this.genericType = genericType;
            this.nullable = nullable;
        }
    }
    private void showMain(){
        if(!TreeFellerControls.permitted(source, "config"))return;
        TreeFellerConfiguration config = TreeFellerCore.config;
        List<Screen.Entry> entries = new ArrayList<>();
        int size = 54;
        for(int i = 0; i<size; i++){
            String additional = "";
            if(i<size-18)additional = " below";
            if(i>=size-9)additional = " above";
            entries.add(Screen.Entry.label(i, "red_stained_glass_pane", "§4WARNING", Arrays.asList(
                "§fAll changes made are applied immediately!",
                "§fTo revert changes, run /treefeller reload",
                "§fTo save changes, click the save button"+additional
            )));
        }
        int toolCount = config.tools==null?0:config.tools.length;
        int treeCount = config.trees==null?0:config.trees.length;
        setSlot(entries, new Screen.Entry(11, "grass_block", 1, "§fGlobal",
            Arrays.asList("§7Default settings for all trees", "§7and tools"),
            () -> browse(Collections.singletonList("global"), 0)));
        setSlot(entries, new Screen.Entry(13, "iron_axe", Math.max(1, toolCount), "§fTools",
            Arrays.asList("§7"+toolCount+(toolCount==1?" tool":" tools")+" configured", "§8Click to configure tools"),
            () -> browse(Collections.singletonList("tools"), 0)));
        setSlot(entries, new Screen.Entry(15, "oak_sapling", Math.max(1, treeCount), "§fTrees",
            Arrays.asList("§7"+treeCount+(treeCount==1?" tree":" trees")+" configured", "§8Click to configure trees"),
            () -> browse(Collections.singletonList("trees"), 0)));
        setSlot(entries, new Screen.Entry(20, "paper", 1, "§fMessages",
            Arrays.asList("§7Customize chat and actionbar", "§7feedback messages"),
            () -> browse(Collections.singletonList("messages"), 0)));
        setSlot(entries, new Screen.Entry(22, "comparator", 1, "§fDebug",
            Arrays.asList("§7Debug logging, world overlay,", "§7and step-through settings"),
            () -> browse(Collections.singletonList("debug"), 0)));
        if(TreeFellerCore.connector.supportsBukkitConfiguration()){
            setSlot(entries, new Screen.Entry(24, "anvil", 1, "§fBukkit",
                Arrays.asList("§7Bukkit event and plugin", "§7compatibility settings"),
                () -> browse(Collections.singletonList("bukkit"), 0)));
        }else{
            setSlot(entries, new Screen.Entry(24, "anvil", 1, "§fCompatibility",
                Collections.singletonList("§70 compatibilities"), this::showEmptyCompatibility));
        }
        setSlot(entries, new Screen.Entry(size-14, "green_concrete", 1, "§aSave Configuration",
            Arrays.asList("§7Click to save changes.", "§7This will overwrite config.conf!"),
            click -> {
                if(click==Screen.Click.LEFT||click==Screen.Click.SHIFT_LEFT){
                    TreeFellerControls.save(source);
                    showMain();
                }
            }));
        present(new Screen("TreeFeller Configuration", size, entries));
    }
    private void showEmptyCompatibility(){
        Screen.Entry back = new Screen.Entry(53, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"), this::showMain);
        present(new Screen("Compatibility Configuration", 54, Collections.singletonList(back)));
    }
    private void browse(List<Object> path, int page){
        if(!TreeFellerControls.permitted(source, "config"))return;
        if(path.isEmpty()){
            showMain();
            return;
        }
        PathInfo info = resolveType(path);
        if(info==null){
            showMain();
            return;
        }
        Class<?> type = info.rawType;
        if(isBoolean(type)){
            showBooleanEditor(path, info);
            return;
        }
        if(isInteger(type)){
            showIntegerEditor(path, info);
            return;
        }
        if(isFloat(type)){
            showFloatEditor(path, info);
            return;
        }
        if(type.isEnum()){
            showEnumEditor(path, info);
            return;
        }
        if(type==String.class||ISpecialConfigObject.class.isAssignableFrom(type)
                ||IBlockDefinition.class.isAssignableFrom(type)||IItemDefinition.class.isAssignableFrom(type)){
            showTextEditor(path, info);
            return;
        }
        if(type.isArray()||List.class.isAssignableFrom(type)){
            showListBrowser(path, info, page);
            return;
        }
        if(Map.class.isAssignableFrom(type)){
            showMapBrowser(path, info, page);
            return;
        }
        showObjectBrowser(path, info, page);
    }
    private void showObjectBrowser(List<Object> path, PathInfo info, int page){
        Object model = modelAt(path);
        List<Field> fields = instanceFields(info.rawType);
        int totalPages = Math.max(1, (fields.size()+PAGE_SIZE-1)/PAGE_SIZE);
        int currentPage = Math.max(0, Math.min(page, totalPages-1));
        int start = currentPage*PAGE_SIZE;
        int end = Math.min(fields.size(), start+PAGE_SIZE);
        List<Screen.Entry> entries = new ArrayList<>();
        for(int i = start; i<end; i++){
            Field field = fields.get(i);
            Object fieldVal = readField(model, field);
            List<Object> next = child(path, field.getName());
            PathInfo childInfo = resolveFieldInfo(info, field);
            String icon = iconForField(field, childInfo.rawType, fieldVal);
            int count = countForField(field, childInfo.rawType, fieldVal);
            boolean glint = isBoolean(childInfo.rawType)&&Boolean.TRUE.equals(fieldVal);
            String displayName = "§f"+friendlyName(field.getName());
            List<String> lore = new ArrayList<>();
            lore.add(valueSummary(fieldVal, childInfo));
            addCommentLore(lore, field);
            entries.add(new Screen.Entry(i-start, icon, count, glint, displayName, lore, () -> browse(next, 0)));
        }
        addPaginationAndBack(entries, path, currentPage, totalPages, p -> browse(path, p));
        if(path.size()>1&&path.get(path.size()-1) instanceof Integer){
            int index = (Integer)path.get(path.size()-1);
            List<Object> parent = parent(path);
            int siblingCount = listLength(modelAt(parent));
            if(index>0){
                entries.add(new Screen.Entry(48, "arrow", 1, "§fMove Earlier",
                    Collections.singletonList("§7Move before previous entry"),
                    () -> move(path, -1)));
            }
            entries.add(new Screen.Entry(49, "red_concrete", 1, "§cDelete Entry",
                Collections.singletonList("§7Remove this entry from the list"),
                () -> reset(path)));
            if(index+1<siblingCount){
                entries.add(new Screen.Entry(50, "arrow", 1, "§fMove Later",
                    Collections.singletonList("§7Move after next entry"),
                    () -> move(path, 1)));
            }
        }else if(path.size()>1&&info.nullable&&model!=null){
            entries.add(new Screen.Entry(49, "red_concrete", 1, "§cReset / Inherit",
                Collections.singletonList("§7Clear overrides and inherit defaults"),
                () -> reset(path)));
        }
        present(new Screen(screenTitle(path), 54, entries));
    }
    private void showListBrowser(List<Object> path, PathInfo info, int page){
        Object model = modelAt(path);
        int length = listLength(model);
        int totalPages = Math.max(1, (length+PAGE_SIZE-1)/PAGE_SIZE);
        int currentPage = Math.max(0, Math.min(page, totalPages-1));
        int start = currentPage*PAGE_SIZE;
        int end = Math.min(length, start+PAGE_SIZE);
        String listName = String.valueOf(path.get(path.size()-1));
        List<Screen.Entry> entries = new ArrayList<>();
        for(int i = start; i<end; i++){
            final int index = i;
            Object elem = listElement(model, i);
            List<Object> next = child(path, index);
            String icon = iconForElement(elem, listName);
            String name = elementTitle(elem, listName, index);
            List<String> lore = elementLore(elem, listName);
            entries.add(new Screen.Entry(i-start, icon, 1, "§f"+name, lore, click -> {
                if(click==Screen.Click.LEFT){
                    browse(next, 0);
                }else if(click==Screen.Click.SHIFT_LEFT){
                    if(index>0)move(next, -1);
                }else if(click==Screen.Click.SHIFT_RIGHT){
                    if(isSimpleElement(elem)){
                        reset(next);
                    }else if(index+1<length){
                        move(next, 1);
                    }
                }
            }));
        }
        String addLabel = "Add Entry";
        String addHint = "Enter a new value in chat";
        if(listName.equals("trees")){addLabel = "Add Tree"; addHint = "Example: {trunk=[oak_log], leaves=[oak_leaves]}";}
        else if(listName.equals("tools")){addLabel = "Add Tool"; addHint = "Example: {item=diamond_axe}";}
        else if(listName.equals("effects")){addLabel = "Add Effect"; addHint = "Example: {type=SOUND, location=TOOL, sound=block.note_block.bell}";}
        entries.add(new Screen.Entry(48, "green_concrete", 1, "§a"+addLabel,
            wrap(addHint, "§7"),
            () -> promptInput(path, info, true)));
        if(path.size()>1&&info.nullable&&model!=null){
            entries.add(new Screen.Entry(50, "red_concrete", 1, "§cReset / Inherit",
                Collections.singletonList("§7Clear list and inherit default"),
                () -> reset(path)));
        }
        addPaginationAndBack(entries, path, currentPage, totalPages, p -> browse(path, p));
        present(new Screen(screenTitle(path), 54, entries));
    }
    private void showMapBrowser(List<Object> path, PathInfo info, int page){
        Object model = modelAt(path);
        List<Map.Entry<?, ?>> mapEntries = new ArrayList<>();
        if(model instanceof Map)mapEntries.addAll(((Map<?, ?>)model).entrySet());
        int totalPages = Math.max(1, (mapEntries.size()+PAGE_SIZE-1)/PAGE_SIZE);
        int currentPage = Math.max(0, Math.min(page, totalPages-1));
        int start = currentPage*PAGE_SIZE;
        int end = Math.min(mapEntries.size(), start+PAGE_SIZE);
        List<Screen.Entry> entries = new ArrayList<>();
        for(int i = start; i<end; i++){
            Map.Entry<?, ?> entry = mapEntries.get(i);
            String keyStr = simplifyObject(entry.getKey());
            String valStr = simplifyObject(entry.getValue());
            String icon = materialIcon(keyStr, "paper");
            List<String> lore = new ArrayList<>();
            lore.add("§7-> "+shorten(valStr, 38));
            lore.add("§8Left click to edit");
            lore.add("§8Shift-right click to remove");
            List<Object> next = child(path, keyStr);
            entries.add(new Screen.Entry(i-start, icon, 1, "§f"+shorten(keyStr, 36), lore, click -> {
                if(click==Screen.Click.LEFT)promptInput(next, resolveType(next), false);
                else if(click==Screen.Click.SHIFT_RIGHT)reset(next);
            }));
        }
        entries.add(new Screen.Entry(48, "green_concrete", 1, "§aAdd Entry",
            wrap("Enter key = value in chat", "§7"),
            () -> promptMapAdd(path)));
        if(path.size()>1&&info.nullable&&model!=null){
            entries.add(new Screen.Entry(50, "red_concrete", 1, "§cReset / Inherit",
                Collections.singletonList("§7Clear map and inherit default"),
                () -> reset(path)));
        }
        addPaginationAndBack(entries, path, currentPage, totalPages, p -> browse(path, p));
        present(new Screen(screenTitle(path), 54, entries));
    }
    private void showBooleanEditor(List<Object> path, PathInfo info){
        Boolean current = (Boolean)modelAt(path);
        List<String> lore = new ArrayList<>();
        addCommentLore(lore, info.field);
        List<Screen.Entry> entries = new ArrayList<>();
        entries.add(Screen.Entry.label(0, "paper", current==null?"§8Inherited (null)":current?"§aTrue":"§cFalse", lore));
        entries.add(new Screen.Entry(2, "red_concrete", 1, "§cSet to FALSE",
            Collections.singletonList("§7Disable this option"),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(false), false); browse(path, 0);}));
        if(info.nullable){
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§7Set to Inherited (null)",
                Collections.singletonList("§7Inherit from default/global"),
                () -> {resetValueOnly(path); browse(path, 0);}));
        }
        entries.add(new Screen.Entry(6, "green_concrete", 1, "§aSet to TRUE",
            Collections.singletonList("§7Enable this option"),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(true), false); browse(path, 0);}));
        entries.add(new Screen.Entry(8, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
        present(new Screen(modifyTitle(path), 9, entries));
    }
    private void showIntegerEditor(List<Object> path, PathInfo info){
        Number current = (Number)modelAt(path);
        int base = current==null?0:current.intValue();
        List<String> lore = new ArrayList<>();
        lore.add("§7Click to type a value");
        addCommentLore(lore, info.field);
        List<Screen.Entry> entries = new ArrayList<>();
        entries.add(new Screen.Entry(0, "paper", 1, current==null?"§8Inherited (null)":"§f"+base, lore,
            () -> promptInput(path, info, false)));
        entries.add(new Screen.Entry(2, "red_concrete", 1, "§c-10",
            Collections.singletonList("§7Set to "+(base-10)),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(base-10), false); browse(path, 0);}));
        entries.add(new Screen.Entry(3, "red_terracotta", 1, "§c-1",
            Collections.singletonList("§7Set to "+(base-1)),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(base-1), false); browse(path, 0);}));
        if(info.nullable){
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§7Set to Inherited (null)",
                Collections.singletonList("§7Inherit from default/global"),
                () -> {resetValueOnly(path); browse(path, 0);}));
        }else{
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§fSet to 0",
                Collections.singletonList("§7Reset value to 0"),
                () -> {applyValue(path, ConfigValueFactory.fromAnyRef(0), false); browse(path, 0);}));
        }
        entries.add(new Screen.Entry(5, "green_terracotta", 1, "§a+1",
            Collections.singletonList("§7Set to "+(base+1)),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(base+1), false); browse(path, 0);}));
        entries.add(new Screen.Entry(6, "green_concrete", 1, "§a+10",
            Collections.singletonList("§7Set to "+(base+10)),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(base+10), false); browse(path, 0);}));
        entries.add(new Screen.Entry(8, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
        present(new Screen(modifyTitle(path), 9, entries));
    }
    private void showFloatEditor(List<Object> path, PathInfo info){
        Number current = (Number)modelAt(path);
        float base = current==null?0f:current.floatValue();
        List<String> lore = new ArrayList<>();
        lore.add("§7Click to type a value");
        addCommentLore(lore, info.field);
        List<Screen.Entry> entries = new ArrayList<>();
        entries.add(new Screen.Entry(0, "paper", 1, current==null?"§8Inherited (null)":"§f"+formatFloat(base), lore,
            () -> promptInput(path, info, false)));
        entries.add(new Screen.Entry(2, "red_concrete", 1, "§c-1.0",
            Collections.singletonList("§7Set to "+formatFloat(roundFloat(base-1f))),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(roundFloat(base-1f)), false); browse(path, 0);}));
        entries.add(new Screen.Entry(3, "red_terracotta", 1, "§c-0.1",
            Collections.singletonList("§7Set to "+formatFloat(roundFloat(base-0.1f))),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(roundFloat(base-0.1f)), false); browse(path, 0);}));
        if(info.nullable){
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§7Set to Inherited (null)",
                Collections.singletonList("§7Inherit from default/global"),
                () -> {resetValueOnly(path); browse(path, 0);}));
        }else{
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§fSet to 0",
                Collections.singletonList("§7Reset value to 0"),
                () -> {applyValue(path, ConfigValueFactory.fromAnyRef(0f), false); browse(path, 0);}));
        }
        entries.add(new Screen.Entry(5, "green_terracotta", 1, "§a+0.1",
            Collections.singletonList("§7Set to "+formatFloat(roundFloat(base+0.1f))),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(roundFloat(base+0.1f)), false); browse(path, 0);}));
        entries.add(new Screen.Entry(6, "green_concrete", 1, "§a+1.0",
            Collections.singletonList("§7Set to "+formatFloat(roundFloat(base+1f))),
            () -> {applyValue(path, ConfigValueFactory.fromAnyRef(roundFloat(base+1f)), false); browse(path, 0);}));
        entries.add(new Screen.Entry(8, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
        present(new Screen(modifyTitle(path), 9, entries));
    }
    private void showEnumEditor(List<Object> path, PathInfo info){
        Object current = modelAt(path);
        Object[] constants = info.rawType.getEnumConstants();
        int count = constants.length+2+(info.nullable?1:0);
        int size = Math.min(54, ((count+8)/9)*9);
        List<String> lore = new ArrayList<>();
        addCommentLore(lore, info.field);
        List<Screen.Entry> entries = new ArrayList<>();
        entries.add(Screen.Entry.label(0, "paper", current==null?"§8Inherited (null)":"§f"+current, lore));
        for(int i = 0; i<constants.length&&i+1<size-1; i++){
            final Object constant = constants[i];
            boolean selected = constant.equals(current);
            entries.add(new Screen.Entry(i+1, selected?"lime_concrete":"paper", 1, selected,
                (selected?"§a":"§f")+"Set to "+constant,
                Collections.singletonList(selected?"§aCurrently selected":"§7Click to select"),
                () -> {applyValue(path, ConfigValueFactory.fromAnyRef(constant.toString()), false); browse(path, 0);}));
        }
        if(info.nullable&&constants.length+1<size-1){
            entries.add(new Screen.Entry(constants.length+1, "black_concrete", 1, "§7Set to Inherited (null)",
                Collections.singletonList("§7Inherit from default/global"),
                () -> {resetValueOnly(path); browse(path, 0);}));
        }
        entries.add(new Screen.Entry(size-1, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
        present(new Screen(modifyTitle(path), size, entries));
    }
    private void showTextEditor(List<Object> path, PathInfo info){
        Object current = modelAt(path);
        String summary = current==null?"§8Not set":"§f"+shorten(simplifyObject(current), 38);
        List<String> lore = new ArrayList<>();
        addCommentLore(lore, info.field);
        List<Screen.Entry> entries = new ArrayList<>();
        entries.add(Screen.Entry.label(0, "paper", summary, lore));
        entries.add(new Screen.Entry(2, "writable_book", 1, "§aEdit Value",
            Collections.singletonList("§7Click to type a new value in chat"),
            () -> promptInput(path, info, false)));
        if(info.nullable){
            entries.add(new Screen.Entry(4, "black_concrete", 1, "§cClear / Reset",
                Collections.singletonList("§7Remove value (set to null)"),
                () -> {resetValueOnly(path); browse(path, 0);}));
        }
        entries.add(new Screen.Entry(8, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
        present(new Screen(modifyTitle(path), 9, entries));
    }
    private void addPaginationAndBack(List<Screen.Entry> entries, List<Object> path, int page, int totalPages, java.util.function.IntConsumer openPage){
        if(page>0){
            entries.add(new Screen.Entry(45, "paper", 1, "§fPrevious Page",
                Collections.singletonList("§7Page "+page+" / "+totalPages),
                () -> openPage.accept(page-1)));
        }
        if(page+1<totalPages){
            entries.add(new Screen.Entry(52, "paper", 1, "§fNext Page",
                Collections.singletonList("§7Page "+(page+2)+" / "+totalPages),
                () -> openPage.accept(page+1)));
        }
        entries.add(new Screen.Entry(53, "barrier", 1, "§fBack",
            Collections.singletonList("§7Return to previous menu"),
            () -> browse(parent(path), 0)));
    }
    private void promptInput(List<Object> path, PathInfo info, boolean append){
        Object current = modelAt(path);
        String initial = append?"":current==null?"":simplifyObject(current);
        TreeFellerConfiguration editing = TreeFellerCore.config;
        String promptTitle = (append?"Add to ":"Edit ")+friendlyName(String.valueOf(path.get(path.size()-1)));
        source.requestText(promptTitle, initial, text -> {
            if(!TreeFellerControls.permitted(source, "config"))return;
            if(TreeFellerCore.config!=editing){
                source.sendMessage("Configuration changed; reopen the value before editing it.");
                showMain();
                return;
            }
            try{
                ConfigValue parsed = parseInput(text, info, append);
                applyValue(path, parsed, append);
            }catch(RuntimeException ex){
                source.sendMessage("Invalid configuration value: "+ex.getMessage());
            }
            browse(path, 0);
        }, () -> browse(path, 0));
    }
    private void promptMapAdd(List<Object> path){
        TreeFellerConfiguration editing = TreeFellerCore.config;
        source.requestText("Add entry (key = value)", "", text -> {
            if(!TreeFellerControls.permitted(source, "config"))return;
            if(TreeFellerCore.config!=editing){
                source.sendMessage("Configuration changed; reopen the value before editing it.");
                showMain();
                return;
            }
            try{
                Config parsed = ConfigFactory.parseString(text).resolve();
                if(parsed.root().size()!=1)throw new IllegalArgumentException("Enter exactly one key = value pair");
                Map.Entry<String, ConfigValue> entry = parsed.root().entrySet().iterator().next();
                applyValue(child(path, entry.getKey()), entry.getValue(), false);
            }catch(RuntimeException ex){
                source.sendMessage("Invalid entry: "+ex.getMessage());
            }
            browse(path, 0);
        }, () -> browse(path, 0));
    }
    private ConfigValue parseInput(String text, PathInfo info, boolean append){
        Class<?> targetType = info==null?null:append?elementType(info):info.rawType;
        if(targetType==String.class){
            String trimmed = text.trim();
            if(trimmed.startsWith("\"")&&trimmed.endsWith("\"")&&trimmed.length()>=2){
                Config parsed = ConfigFactory.parseString("value = "+trimmed).resolve();
                if(parsed.root().containsKey("value")&&parsed.root().size()==1)return parsed.root().get("value");
            }
            return ConfigValueFactory.fromAnyRef(text);
        }
        Config parsed = ConfigFactory.parseString("value = "+text).resolve();
        if(!parsed.root().containsKey("value")||parsed.root().size()!=1)throw new IllegalArgumentException("Enter exactly one value");
        return parsed.root().get("value");
    }
    private void present(Screen screen){
        TreeFellerConfiguration shown = TreeFellerCore.config;
        List<Screen.Entry> guarded = new ArrayList<>(screen.entries.size());
        for(Screen.Entry entry : screen.entries){
            if(entry.onClick==null){
                guarded.add(entry);
            }else{
                guarded.add(entry.withOnClick(click -> {
                    if(!TreeFellerControls.permitted(source, "config"))return;
                    if(TreeFellerCore.config!=shown){
                        source.sendMessage("Configuration changed; the editor has been refreshed. Choose the action again.");
                        showMain();
                        return;
                    }
                    entry.onClick.accept(click);
                }));
            }
        }
        source.show(new Screen(screen.title, screen.size, guarded));
    }
    private ConfigObject root(){
        return ConfigFactory.parseString(ConfigWriter.writeToString(TreeFellerCore.config)).resolve().root();
    }
    private Object at(Object value, List<Object> path){
        for(Object part : path){
            if(value==null)return null;
            if(value instanceof ConfigObject)value = ((ConfigObject)value).get((String)part);
            else if(value instanceof ConfigList)value = ((ConfigList)value).get((Integer)part);
            else return null;
        }
        return value;
    }
    private ConfigValue replace(ConfigValue node, List<Object> path, int depth, ConfigValue replacement, boolean append, boolean remove){
        if(depth==path.size()){
            if(append){
                List<ConfigValue> list = node instanceof ConfigList?new ArrayList<>((ConfigList)node):new ArrayList<>();
                list.add(replacement);
                return ConfigValueFactory.fromIterable(list);
            }
            return replacement;
        }
        Object key = path.get(depth);
        if(key instanceof String){
            ConfigObject object = node instanceof ConfigObject?(ConfigObject)node:ConfigValueFactory.fromMap(Collections.emptyMap());
            if(remove&&depth==path.size()-1)return object.withoutKey((String)key);
            return object.withValue((String)key, replace(object.get(key), path, depth+1, replacement, append, remove));
        }
        List<ConfigValue> list = node instanceof ConfigList?new ArrayList<>((ConfigList)node):new ArrayList<>();
        int index = (Integer)key;
        if(remove&&depth==path.size()-1)list.remove(index);
        else list.set(index, replace(list.get(index), path, depth+1, replacement, append, remove));
        return ConfigValueFactory.fromIterable(list);
    }
    private void move(List<Object> path, int direction){
        if(!TreeFellerControls.permitted(source, "config"))return;
        List<Object> parent = parent(path);
        ConfigValue parentNode = (ConfigValue)at(root(), parent);
        if(!(parentNode instanceof ConfigList))return;
        List<ConfigValue> entries = new ArrayList<>((ConfigList)parentNode);
        int index = (Integer)path.get(path.size()-1);
        int target = index+direction;
        if(target<0||target>=entries.size())return;
        Collections.swap(entries, index, target);
        commit(replace(root(), parent, 0, ConfigValueFactory.fromIterable(entries), false, false));
        browse(parent, 0);
    }
    private void reset(List<Object> path){
        if(!TreeFellerControls.permitted(source, "config"))return;
        resetValueOnly(path);
        browse(parent(path), 0);
    }
    private void resetValueOnly(List<Object> path){
        if(!TreeFellerControls.permitted(source, "config"))return;
        try{
            commit(replace(root(), path, 0, null, false, true));
        }catch(RuntimeException ex){
            source.sendMessage("Could not reset: "+ex.getMessage());
        }
    }
    private void applyValue(List<Object> path, ConfigValue value, boolean append){
        if(!TreeFellerControls.permitted(source, "config"))return;
        commit(replace(root(), path, 0, value, append, false));
    }
    private void commit(ConfigValue candidate){
        TreeFellerCore.config = ConfigReader.readFromString(candidate.render());
        source.sendMessage("Configuration updated. Save to keep changes; reload to discard them.");
    }
    private Object modelAt(List<Object> path){
        Object value = TreeFellerCore.config;
        try{
            for(Object part : path){
                if(value==null)return null;
                if(part instanceof Integer){
                    if(value.getClass().isArray())value = Array.get(value, (Integer)part);
                    else if(value instanceof List)value = ((List<?>)value).get((Integer)part);
                    else return null;
                }else if(value instanceof Map){
                    value = ((Map<?, ?>)value).get(part);
                }else{
                    value = value.getClass().getField((String)part).get(value);
                }
            }
            return value;
        }catch(ReflectiveOperationException|RuntimeException ex){
            return null;
        }
    }
    private PathInfo resolveType(List<Object> path){
        Class<?> currentClass = TreeFellerConfiguration.class;
        Type currentType = TreeFellerConfiguration.class;
        Field currentField = null;
        boolean nullable = false;
        for(Object part : path){
            if(part instanceof Integer){
                currentField = null;
                if(currentClass.isArray()){
                    currentClass = currentClass.getComponentType();
                    currentType = currentClass;
                }else if(List.class.isAssignableFrom(currentClass)&&currentType instanceof ParameterizedType){
                    Type arg = ((ParameterizedType)currentType).getActualTypeArguments()[0];
                    currentClass = rawClass(arg);
                    currentType = arg;
                }else{
                    return null;
                }
                nullable = true;
            }else{
                String key = (String)part;
                if(Map.class.isAssignableFrom(currentClass)){
                    currentField = null;
                    if(currentType instanceof ParameterizedType){
                        Type arg = ((ParameterizedType)currentType).getActualTypeArguments()[1];
                        currentClass = rawClass(arg);
                        currentType = arg;
                    }else{
                        currentClass = Object.class;
                        currentType = Object.class;
                    }
                    nullable = true;
                }else{
                    try{
                        Field field = currentClass.getField(key);
                        PathInfo next = resolveFieldInfo(new PathInfo(currentField, currentClass, currentType, nullable), field);
                        currentField = next.field;
                        currentClass = next.rawType;
                        currentType = next.genericType;
                        nullable = next.nullable;
                    }catch(NoSuchFieldException ex){
                        return null;
                    }
                }
            }
        }
        return new PathInfo(currentField, currentClass, currentType, nullable);
    }
    private PathInfo resolveFieldInfo(PathInfo owner, Field field){
        Type generic = field.getGenericType();
        Class<?> raw = field.getType();
        if(owner!=null&&owner.genericType instanceof ParameterizedType){
            Type resolved = resolveTypeVariable(generic, owner.rawType, (ParameterizedType)owner.genericType);
            if(resolved!=null){
                generic = resolved;
                raw = rawClass(resolved);
            }
        }
        boolean nullable = !raw.isPrimitive();
        return new PathInfo(field, raw, generic, nullable);
    }
    private static Type resolveTypeVariable(Type type, Class<?> ownerClass, ParameterizedType ownerType){
        if(type instanceof java.lang.reflect.GenericArrayType){
            Type comp = resolveTypeVariable(((java.lang.reflect.GenericArrayType)type).getGenericComponentType(), ownerClass, ownerType);
            if(comp instanceof Class<?>)return Array.newInstance((Class<?>)comp, 0).getClass();
            return null;
        }
        if(type instanceof java.lang.reflect.TypeVariable<?>){
            java.lang.reflect.TypeVariable<?>[] vars = ownerClass.getTypeParameters();
            Type[] args = ownerType.getActualTypeArguments();
            for(int i = 0; i<vars.length&&i<args.length; i++){
                if(vars[i].equals(type))return args[i];
            }
        }
        return null;
    }
    private static Class<?> rawClass(Type type){
        if(type instanceof Class<?>)return (Class<?>)type;
        if(type instanceof ParameterizedType)return (Class<?>)((ParameterizedType)type).getRawType();
        return Object.class;
    }
    private static Class<?> elementType(PathInfo info){
        if(info.rawType.isArray())return info.rawType.getComponentType();
        if(List.class.isAssignableFrom(info.rawType)&&info.genericType instanceof ParameterizedType){
            return rawClass(((ParameterizedType)info.genericType).getActualTypeArguments()[0]);
        }
        return Object.class;
    }
    private static List<Field> instanceFields(Class<?> type){
        List<Field> result = new ArrayList<>();
        for(Field field : type.getFields()){
            if(Modifier.isStatic(field.getModifiers()))continue;
            if(field.getType()==BukkitConfiguration.class&&!TreeFellerCore.connector.supportsBukkitConfiguration())continue;
            result.add(field);
        }
        return result;
    }
    private static Object readField(Object model, Field field){
        if(model==null)return null;
        try{return field.get(model);}catch(IllegalAccessException ex){return null;}
    }
    private static int listLength(Object model){
        if(model==null)return 0;
        if(model.getClass().isArray())return Array.getLength(model);
        if(model instanceof List)return ((List<?>)model).size();
        return 0;
    }
    private static Object listElement(Object model, int index){
        if(model.getClass().isArray())return Array.get(model, index);
        return ((List<?>)model).get(index);
    }
    private static boolean isBoolean(Class<?> type){return type==Boolean.class||type==boolean.class;}
    private static boolean isInteger(Class<?> type){return type==Integer.class||type==int.class||type==Short.class||type==short.class||type==Long.class||type==long.class;}
    private static boolean isFloat(Class<?> type){return type==Float.class||type==float.class||type==Double.class||type==double.class;}
    private static boolean isSimpleElement(Object elem){
        return elem==null||elem instanceof String||elem instanceof Number||elem instanceof Boolean
            ||elem instanceof Enum||elem instanceof ISpecialConfigObject
            ||elem instanceof IBlockDefinition||elem instanceof IItemDefinition;
    }
    private static List<Object> child(List<Object> path, Object key){
        List<Object> next = new ArrayList<>(path);
        next.add(key);
        return next;
    }
    private static List<Object> parent(List<Object> path){
        return path.size()<=1?Collections.emptyList():path.subList(0, path.size()-1);
    }
    private static void setSlot(List<Screen.Entry> entries, Screen.Entry replacement){
        for(int i = 0; i<entries.size(); i++){
            if(entries.get(i).slot==replacement.slot){
                entries.set(i, replacement);
                return;
            }
        }
        entries.add(replacement);
    }
    private static String friendlyName(String raw){
        if(raw==null||raw.isEmpty())return "";
        String[] parts = raw.split("_");
        StringBuilder out = new StringBuilder();
        for(String part : parts){
            if(part.isEmpty())continue;
            if(out.length()>0)out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0)));
            if(part.length()>1)out.append(part.substring(1));
        }
        return out.toString();
    }
    private static String screenTitle(List<Object> path){
        Object last = path.get(path.size()-1);
        if(last instanceof Integer){
            String parentName = path.size()>=2?String.valueOf(path.get(path.size()-2)):"Entry";
            String singular = singularName(parentName);
            return truncateTitle(singular+" #"+last+" Configuration");
        }
        String name = friendlyName(String.valueOf(last));
        if(path.size()>=2&&path.get(path.size()-2) instanceof Integer){
            String grand = path.size()>=3?singularName(String.valueOf(path.get(path.size()-3))):"Entry";
            return truncateTitle(grand+" #"+path.get(path.size()-2)+" > "+name);
        }
        return truncateTitle(name+" Configuration");
    }
    private static String modifyTitle(List<Object> path){
        Object last = path.get(path.size()-1);
        String name = last instanceof Integer?"#"+last:friendlyName(String.valueOf(last));
        return truncateTitle("Modify "+name);
    }
    private static String truncateTitle(String title){
        return title.length()<=32?title:title.substring(0, 29)+"...";
    }
    private static String singularName(String plural){
        switch(plural){
            case "trees":return "Tree";
            case "tools":return "Tool";
            case "effects":return "Effect";
            case "decorations":return "Decoration";
            case "saplings":return "Sapling";
            case "roots":return "Root";
            default:return friendlyName(plural);
        }
    }
    private static int countForField(Field field, Class<?> type, Object value){
        if(field.getName().equals("stacked_tools"))return Boolean.TRUE.equals(value)?64:1;
        if(isInteger(type)&&value instanceof Number){
            int v = ((Number)value).intValue();
            return v>0?Math.min(64, v):1;
        }
        if(value!=null&&value.getClass().isArray())return Math.max(1, Math.min(64, Array.getLength(value)));
        if(value instanceof List)return Math.max(1, Math.min(64, ((List<?>)value).size()));
        if(value instanceof Map)return Math.max(1, Math.min(64, ((Map<?, ?>)value).size()));
        return 1;
    }
    private static String iconForField(Field field, Class<?> type, Object value){
        String name = field.getName();
        switch(name){
            // Top-level & sections
            case "global":return "grass_block";
            case "tools":return "iron_axe";
            case "trees":return "oak_sapling";
            case "messages":case "chat":case "actionbar":return "paper";
            case "debug":return "comparator";
            case "bukkit":case "compatibility":return "anvil";
            case "trigger":return "lever";
            case "detection":return "compass";
            case "criteria":return "hopper";
            case "cutting":return "iron_axe";
            case "breaking":return "iron_pickaxe";
            case "result":return "chest";
            case "effects":return "potion";
            case "sapling_replant":case "saplings":return "oak_sapling";
            case "cascade":return "dark_oak_sapling";
            case "cascade_trees":return "oak_log";
            case "block_data_rules":return "detector_rail";
            // Trigger
            case "default_enabled":return Boolean.TRUE.equals(value)?"green_concrete":Boolean.FALSE.equals(value)?"red_concrete":"black_concrete";
            case "cooldown":return "clock";
            case "permissions":return "name_tag";
            case "food":return "bread";
            case "saturation":return "cooked_beef";
            case "health":return "golden_apple";
            case "adventure_mode":return "map";
            case "survival_mode":return "iron_sword";
            case "creative_mode":return "grass_block";
            case "with_sneaking":return "leather_boots";
            case "without_sneaking":return "iron_boots";
            case "day_time":return "daylight_detector";
            case "moon_phase":return "ender_eye";
            case "dimensions":return "obsidian";
            case "biomes":return "podzol";
            // Detection
            case "root_distance":return "dirt";
            case "disconnected_trunk_distance":return "rail";
            case "separate_trunks":return "shears";
            case "max_leaf_distance_from_top":return "ladder";
            case "leaf_detect_range":return "oak_leaves";
            case "diagonal_leaves":return "birch_leaves";
            case "secondary_tree_verification":return "compass";
            case "decorations":return "vine";
            case "ignore_parallel_trunk_pillars":return "iron_bars";
            case "use_leaf_distance":return "spruce_leaves";
            // Criteria
            case "required_trunk":return "oak_log";
            case "required_leaves":return "oak_leaves";
            case "max_height":return "ladder";
            case "require_cross_section":return "dark_oak_log";
            case "trunk_filter":return "oak_planks";
            case "leaf_filter":return "spruce_leaves";
            case "decoration_filter":return "snow";
            case "trunk_max_horizontal_line":return "stick";
            case "height_ratio":return "blaze_rod";
            case "trunk_vertical_ratio":return "acacia_log";
            // Cutting
            case "leave_stump":return "oak_log";
            case "leaf_break_range":return "oak_leaves";
            case "partial_trunk_limit":return "spruce_log";
            case "trunk_damage_mult":return "wooden_axe";
            case "leaves_damage_mult":return "shears";
            case "decorations_damage_mult":return "flint";
            case "respect_unbreaking":return "iron_axe";
            case "respect_unbreakable":return "diamond_axe";
            case "stacked_tools":return "stone_axe";
            case "prevent_breakage":return "anvil";
            case "allow_partial":return "stick";
            case "allow_partial_tool":return "golden_axe";
            case "cutting_animation":return "feather";
            case "animation_delay":return "clock";
            // Breaking & FellBehavior
            case "trunk_behavior":return "oak_log";
            case "leaves_behavior":return "oak_leaves";
            case "decoration_behavior":return "vine";
            case "fall_direction":return "compass";
            case "fall_direction_yaw":return "arrow";
            case "fall_cardinal":return "item_frame";
            case "directional_fall_velocity":return "piston";
            case "vertical_fall_velocity":return "slime_block";
            case "explosive_fall_velocity":return "tnt";
            case "random_fall_velocity":return "dispenser";
            case "fall_delay":return "clock";
            case "block_conversions":return "crafting_table";
            case "landing":return "sand";
            case "natural":return "grass_block";
            case "fall_as_entities":return "anvil";
            case "fall_damage_amount":return "iron_sword";
            case "fall_damage_maximum":return "diamond_sword";
            // Result
            case "overrideable_blocks":return "dead_bush";
            case "trunk_fortune":return "oak_log";
            case "leaves_fortune":return "oak_leaves";
            case "decoration_fortune":return "vine";
            case "trunk_silk_touch":return "birch_log";
            case "leaves_silk_touch":return "birch_leaves";
            case "decoration_silk_touch":return "snow";
            case "rotate_logs":return "piston";
            case "drop_conversions":return "crafting_table";
            case "drop_to_inventory":return "ender_chest";
            case "trunk_drop_chance":return "spruce_log";
            case "leaves_drop_chance":return "spruce_leaves";
            case "decorations_drop_chance":return "string";
            case "consumed_food_base":return "cooked_chicken";
            case "consumed_food_trunk":return "bread";
            case "consumed_food_leaves":return "apple";
            case "consumed_food_decoration":return "cookie";
            case "consumed_health_base":return "golden_apple";
            case "consumed_health_trunk":return "golden_carrot";
            case "consumed_health_leaves":return "melon_slice";
            case "consumed_health_decoration":return "spider_eye";
            // SaplingReplant & Cascade
            case "enable":return "lever";
            case "use_tree_saplings":return "oak_leaves";
            case "use_inventory_saplings":return "chest";
            case "spawn_saplings":return "birch_sapling";
            case "always_spawn_saplings":return "spruce_sapling";
            case "sapling_timeout":return "clock";
            case "grasses":return "grass_block";
            case "parallel_cascade_limit":return "repeater";
            case "cascade_check_limit":return "comparator";
            // Tree & Tool & Effect fields
            case "trunk":return firstBlockIcon(value, "oak_log");
            case "leaves":return firstBlockIcon(value, "oak_leaves");
            case "roots":return firstBlockIcon(value, "dirt");
            case "max_saplings":return "oak_sapling";
            case "item":return itemDefinitionIcon(value, "iron_axe");
            // Debug & Bukkit
            case "console":return "command_block";
            case "block_changes":return "glass";
            case "text_level":return "book";
            case "overlay_level":return "beacon";
            case "phases":case "overlay_duration":return "clock";
            case "overlay_refresh":return "repeater";
            case "overlay_limit":return "hopper";
            case "overlay_palette":return "painting";
            case "step_through":return "lever";
            case "step_limit":return "rail";
            case "startup_logs":return "oak_log";
            case "send_block_break_events":return "iron_pickaxe";
            default:break;
        }
        if(name.endsWith("_xp"))return "experience_bottle";
        if(isBoolean(type))return "lever";
        if(type.isEnum())return "book";
        if(isInteger(type)||isFloat(type))return "paper";
        if(type==Range.class||type==IntegerRange.class)return "repeater";
        if(type==DualList.class)return "bookshelf";
        if(type.isArray()||List.class.isAssignableFrom(type))return "chest";
        if(Map.class.isAssignableFrom(type))return "bookshelf";
        if(type==String.class)return "name_tag";
        if(SingleMessageConfiguration.class.isAssignableFrom(type))return "paper";
        return "chest";
    }
    private static String iconForElement(Object elem, String listName){
        if(elem instanceof TreeConfiguration){
            return firstBlockIcon(((TreeConfiguration)elem).trunk, "oak_log");
        }
        if(elem instanceof ToolConfiguration){
            return itemDefinitionIcon(((ToolConfiguration)elem).item, "iron_axe");
        }
        if(elem instanceof DecorationConfiguration){
            return decorationIcon(((DecorationConfiguration)elem).blocks);
        }
        if(elem instanceof EffectConfiguration){
            EffectConfiguration fx = (EffectConfiguration)elem;
            if(fx.type!=null){
                switch(fx.type){
                    case SOUND:return "note_block";
                    case EXPLOSION:return "tnt";
                    case MARKER:return "compass";
                    default:return "potion";
                }
            }
            return "potion";
        }
        if(elem instanceof IBlockDefinition||elem instanceof IItemDefinition){
            return materialIcon(simplifyObject(elem), "paper");
        }
        if(listName.equals("trees"))return "oak_log";
        if(listName.equals("tools"))return "iron_axe";
        if(listName.equals("effects"))return "potion";
        return "paper";
    }
    private static String decorationIcon(IBlockDefinition[] blocks){
        if(blocks!=null){
            for(IBlockDefinition block : blocks){
                if(!(block instanceof BlockDefinition))continue;
                String id = Identifiers.resolve(IdentifierType.BLOCK, ((BlockDefinition)block).material);
                if(!"minecraft:air".equals(id)&&Identifiers.nativeValue(IdentifierType.ITEM, id)!=null)return id;
            }
        }
        return "paper";
    }
    private static String firstBlockIcon(Object array, String fallback){
        if(array!=null&&array.getClass().isArray()&&Array.getLength(array)>0){
            return materialIcon(simplifyObject(Array.get(array, 0)), fallback);
        }
        return fallback;
    }
    private static String itemDefinitionIcon(Object def, String fallback){
        if(def instanceof IItemDefinition){
            String simplified = simplifyObject(def);
            if(simplified!=null&&!simplified.isEmpty()&&!simplified.startsWith("{"))return materialIcon(simplified, fallback);
        }
        return fallback;
    }
    private static String materialIcon(String candidate, String fallback){
        if(candidate==null)return fallback;
        String clean = candidate.trim().toLowerCase(Locale.ROOT);
        if(clean.startsWith("minecraft:"))clean = clean.substring("minecraft:".length());
        int bracket = clean.indexOf('[');
        if(bracket>=0)clean = clean.substring(0, bracket);
        if(clean.isEmpty()||!clean.matches("[a-z0-9_]+"))return fallback;
        return clean;
    }
    private static String elementTitle(Object elem, String listName, int index){
        if(elem instanceof TreeConfiguration)return "Tree #"+index;
        if(elem instanceof ToolConfiguration)return "Tool #"+index;
        if(elem instanceof EffectConfiguration)return "Effect #"+index;
        if(isSimpleElement(elem))return shorten(simplifyObject(elem), 36);
        return singularName(listName)+" #"+index;
    }
    private static List<String> elementLore(Object elem, String listName){
        List<String> lore = new ArrayList<>();
        if(elem instanceof TreeConfiguration){
            TreeConfiguration tree = (TreeConfiguration)elem;
            lore.add("§7Trunk: "+shorten(summarizeArray(tree.trunk), 34));
            lore.add("§7Leaves: "+shorten(summarizeArray(tree.leaves), 33));
            lore.add("§8Left click to edit");
            lore.add("§8Shift-left / Shift-right to reorder");
            return lore;
        }
        if(elem instanceof ToolConfiguration){
            ToolConfiguration tool = (ToolConfiguration)elem;
            String item = tool.item==null?"Any":shorten(simplifyObject(tool.item), 34);
            lore.add("§7Item: "+item);
            lore.add("§8Left click to edit");
            lore.add("§8Shift-left / Shift-right to reorder");
            return lore;
        }
        if(elem instanceof EffectConfiguration){
            EffectConfiguration fx = (EffectConfiguration)elem;
            lore.add("§7Type: "+(fx.type==null?"Unset":fx.type));
            lore.add("§7Location: "+(fx.location==null?"Unset":fx.location));
            lore.add("§8Left click to edit");
            return lore;
        }
        if(isSimpleElement(elem)){
            lore.add("§8Left click to edit");
            lore.add("§8Shift-right click to remove");
            return lore;
        }
        lore.add("§7"+countSetFields(elem)+" options set");
        lore.add("§8Left click to edit");
        lore.add("§8Shift-left / Shift-right to reorder");
        return lore;
    }
    private static String valueSummary(Object value, PathInfo info){
        if(value==null)return "§8Inherited (not set)";
        if(value instanceof Boolean)return ((Boolean)value)?"§aTrue":"§cFalse";
        if(value instanceof Float||value instanceof Double)return "§7"+formatFloat(((Number)value).floatValue());
        if(value instanceof Number||value instanceof Enum)return "§7"+value;
        if(value instanceof String)return "§7\""+shorten((String)value, 38)+"\"";
        if(value instanceof Range){
            Range r = (Range)value;
            return "§7"+formatRange(r.min==null?null:formatFloat(r.min), r.max==null?null:formatFloat(r.max));
        }
        if(value instanceof IntegerRange){
            IntegerRange r = (IntegerRange)value;
            return "§7"+formatRange(r.min==null?null:r.min.toString(), r.max==null?null:r.max.toString());
        }
        if(value instanceof DualList){
            DualList<?> dl = (DualList<?>)value;
            int w = dl.whitelist==null?0:dl.whitelist.length;
            int b = dl.blacklist==null?0:dl.blacklist.length;
            if(w==0&&b==0)return "§7Empty";
            return "§7"+w+" allowed, "+b+" blocked";
        }
        if(value instanceof SingleMessageConfiguration){
            SingleMessageConfiguration msg = (SingleMessageConfiguration)value;
            if(msg.chat!=null)return "§7Chat: \""+shorten(msg.chat, 30)+"\"";
            if(msg.actionbar!=null)return "§7Actionbar: \""+shorten(msg.actionbar, 31)+"\"";
            return "§8Not set";
        }
        if(value instanceof ISpecialConfigObject||value instanceof IBlockDefinition||value instanceof IItemDefinition){
            return "§7"+shorten(simplifyObject(value), 40);
        }
        if(value.getClass().isArray()){
            int len = Array.getLength(value);
            if(len==0)return "§7Empty";
            if(len>0&&isSimpleElement(Array.get(value, 0))){
                return "§7"+shorten(summarizeArray(value), 40);
            }
            return "§7"+len+(len==1?" entry":" entries");
        }
        if(value instanceof List){
            int len = ((List<?>)value).size();
            return len==0?"§7Empty":"§7"+len+(len==1?" entry":" entries");
        }
        if(value instanceof Map){
            int len = ((Map<?, ?>)value).size();
            return len==0?"§7Empty":"§7"+len+(len==1?" entry":" entries");
        }
        int total = instanceFields(info.rawType).size();
        int set = countSetFields(value);
        return "§7"+set+" / "+total+" options set";
    }
    private static int countSetFields(Object value){
        if(value==null)return 0;
        int set = 0;
        for(Field field : instanceFields(value.getClass())){
            if(readField(value, field)!=null)set++;
        }
        return set;
    }
    private static String summarizeArray(Object array){
        if(array==null)return "None";
        int len = Array.getLength(array);
        if(len==0)return "None";
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i<len; i++){
            if(i>0)sb.append(", ");
            sb.append(simplifyObject(Array.get(array, i)));
            if(sb.length()>38)break;
        }
        return sb.toString();
    }
    private static String simplifyObject(Object value){
        if(value==null)return "null";
        if(value instanceof ISpecialConfigObject){
            Object simple = ((ISpecialConfigObject)value).asSimplified();
            if(simple!=null)return String.valueOf(simple);
        }
        if(value instanceof IBlockDefinition||value instanceof IItemDefinition){
            try{
                Object mat = value.getClass().getField("material").get(value);
                if(mat!=null)return String.valueOf(mat);
            }catch(ReflectiveOperationException ignored){}
        }
        return String.valueOf(value);
    }
    private static String formatRange(String min, String max){
        if(min==null&&max==null)return "Any";
        if(min!=null&&max!=null)return min.equals(max)?min:min+" - "+max;
        if(min!=null)return min+"+";
        return "<= "+max;
    }
    private static float roundFloat(float value){return Math.round(value*1000f)/1000f;}
    private static String formatFloat(float value){
        if(value==(int)value)return Integer.toString((int)value);
        return Float.toString(value);
    }
    private static void addCommentLore(List<String> lore, Field field){
        if(field==null)return;
        ConfigComment comment = field.getAnnotation(ConfigComment.class);
        if(comment==null||comment.value().isEmpty())return;
        lore.addAll(wrap(comment.value(), "§f"));
    }
    private static List<String> wrap(String text, String color){
        List<String> lines = new ArrayList<>();
        if(text==null||text.isEmpty())return lines;
        for(String paragraph : text.split("\n")){
            StringBuilder line = new StringBuilder();
            for(String word : paragraph.split(" ")){
                if(word.isEmpty())continue;
                if(line.length()>0&&line.length()+1+word.length()>WRAP_WIDTH){
                    lines.add(color+line);
                    line.setLength(0);
                }
                if(line.length()>0)line.append(' ');
                line.append(word);
            }
            if(line.length()>0)lines.add(color+line);
        }
        return lines;
    }
    private static String shorten(String text, int max){
        if(text==null)return "";
        if(text.length()<=max)return text;
        return text.substring(0, Math.max(0, max-3))+"...";
    }
}
