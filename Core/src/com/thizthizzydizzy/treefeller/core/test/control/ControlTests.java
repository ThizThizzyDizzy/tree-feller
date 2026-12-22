package com.thizthizzydizzy.treefeller.core.test.control;
import com.thizthizzydizzy.mcautotester.mod.core.TestContext;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.*;
import com.thizthizzydizzy.treefeller.core.config.structure.TreeFellerConfiguration;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.control.*;
import com.thizthizzydizzy.treefeller.core.debug.DebugLevel;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.player.PlayerSettings;
import com.thizthizzydizzy.treefeller.core.test.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class ControlTests{
    private static final String PLAYER=OptionTestSuite.PLAYER;
    private TestArena arena;
    private Boolean previousToggle;
    private final TestTrees.Tree tree=TestTrees.specimen(TestTrees.Kind.SPRUCE);
    private static final String BASE="debug.startup_logs=false\nglobal.trigger.cooldown=0\n";
    public static void register(ITestPlatform platform){new ControlTests().registerSuites(platform);}
    private void registerSuites(ITestPlatform hooks){
        OptionTestSuite commands=new OptionTestSuite("controls.commands").lifecycle(this::setup,this::finish,this::cleanup);
        commands.add("toggle",BASE,(c,h) -> {
            String[] actions={"off","on","toggle off","toggle on","toggle","toggle"};
            for(int i=0;i<actions.length;i++){
                final boolean expected=i%2==1;int x=i*8;
                command(c,h,actions[i],"toggle | "+actions[i]+" | expect "+(expected?"felling":"single log"));
                check(c,() -> equal(expected,PlayerSettings.get(h.playerState(PLAYER)).isToggledOn(),"Toggle state"));
                TestArena.onServer(c,() -> {h.preparePlayer(PLAYER,true);return null;});
                c.teleportPlayer(PLAYER,x+0.5,arena.floorY+1,-1.5,0.0,0.0);
                label(c,h,"toggle="+expected+" | cut spruce at x="+x);
                c.breakBlock(x,arena.floorY+1,2);
                if(expected)arena.assertLogsRemoved(tree,x,2);else arena.assertOnlyLogRemoved(tree,x,2,0,0,0);
            }
        });
        commands.add("permissions-and-help",BASE,(c,h) -> {
            ITestPlatform.TestOutputRecorder capture=TestArena.onServer(c,() -> h.recordOutput(PLAYER));
            Runnable remove=TestArena.onServer(c,() -> h.permissions(PLAYER,permissions(false)));
            try{
                check(c,() -> PlayerSettings.get(h.playerState(PLAYER)).setToggledOn(true));
                command(c,h,"off","treefeller.toggle=false | refuse toggle");
                check(c,() -> equal(true,PlayerSettings.get(h.playerState(PLAYER)).isToggledOn(),"Denied toggle unchanged"));
                command(c,h,"reload","treefeller.reload=false | refuse reload");
                command(c,h,"debug on","treefeller.debug=false | refuse debug");
                command(c,h,"config","treefeller.config=false | refuse editor");
                check(c,() -> equal(false,h.controlEntries(PLAYER).contains("Global"),"Denied editor stays closed"));
                command(c,h,"help","treefeller.help=true | list permitted help");
                check(c,() -> {
                    List<String> messages=new ArrayList<>();for(ITestPlatform.MessageObservation m:capture.messages())messages.add(m.text);
                    equal(4L,messages.stream().filter(m -> m.equals("You do not have permission.")).count(),"Each denied capability reports refusal");
                    equal(true,messages.contains("/treefeller help"),"Help response");
                    equal(false,messages.contains("/treefeller config"),"Help filters permissions");
                    equal(false,TreeFellerCore.config.debug.chat,"Denied debug unchanged");
                    equal(Collections.singletonList("help"),TreeFellerCommands.complete(audience(h),new String[]{""}),"Permission filtered completion");
                });
            }finally{check(c,() -> {remove.run();capture.close();});}
            command(c,h,"toggle nonsense","invalid toggle | unchanged");
            check(c,() -> equal(true,PlayerSettings.get(h.playerState(PLAYER)).isToggledOn(),"Invalid toggle unchanged"));
            command(c,h,"help","help | all permitted capabilities");
            command(c,h,"nonsense","unknown command | usage");
            check(c,() -> equal(Collections.singletonList("toggle"),TreeFellerCommands.complete(audience(h),new String[]{"toggle"}),"Full prefix completion"));
        });
        commands.add("debug",BASE+"debug.console=true\n",(c,h) -> {
            for(String action:new String[]{"debug on","debug off","debug","debug"}){
                boolean expected=action.equals("debug on")||!TreeFellerCore.config.debug.chat&&action.equals("debug");
                command(c,h,action,action+" | chat="+expected);
                check(c,() -> {equal(expected,TreeFellerCore.config.debug.chat,"Debug chat state");equal(true,TreeFellerCore.config.debug.console,"Console setting preserved");});
            }
            command(c,h,"debug status","debug status | trace controls remain available");
            command(c,h,"debug clear","debug clear | clear trace");
        });
        commands.add("feedback",BASE+"messages.toggle_on {chat=\"Custom enabled\",actionbar=\"Enabled bar\"}\nmessages.toggle_off {chat=null,actionbar=null}\n",(c,h) -> {
            ITestPlatform.TestOutputRecorder capture=TestArena.onServer(c,() -> h.recordOutput(PLAYER));
            try{
                command(c,h,"on","messages.toggle_on=custom | chat and actionbar feedback");
                command(c,h,"off","messages.toggle_off=null | silent feedback");
                check(c,() -> {
                    List<ITestPlatform.MessageObservation> output=capture.messages();
                    equal(1L,output.stream().filter(m -> !m.actionbar&&m.text.equals("Custom enabled")).count(),"Custom toggle chat");
                    if(h.supports(TestFeature.ACTIONBAR))equal(1L,output.stream().filter(m -> m.actionbar&&m.text.equals("Enabled bar")).count(),"Custom toggle actionbar");
                    equal(false,output.stream().anyMatch(m -> m.text.equals("TreeFeller disabled.")),"Null feedback stays disabled");
                });
            }finally{check(c,capture::close);}
        });
        commands.register(hooks);
        OptionTestSuite editor=new OptionTestSuite("controls.config").lifecycle(this::setup,this::finish,(c,h) -> {check(c,() -> h.closeControl(PLAYER));cleanup(c,h);});
        editor.add("edit-save-reload",BASE,(c,h) -> configuration(c,h));
        editor.add("message-option-counts",BASE,ControlTests::messageOptionCounts);
        editor.register(hooks);
        new OptionTestSuite("controls.config.decoration-icons")
                .lifecycle((c,h) -> {}, (c,h) -> {}, (c,h) -> check(c,() -> h.closeControl(PLAYER)))
                .add("first-item",() -> {
                    String snow=Identifiers.nativeValue(IdentifierType.BLOCK,"snow_layer")!=null?"snow_layer":"snow";
                    return BASE+"global.detection.decorations=[\n"
                            +"{blocks=["+snow+"],direction=UP},\n"
                            +"{blocks=[vine],direction=SIDE_AND_DOWN,column=true},\n"
                            +"{blocks=[cocoa],direction=SIDE},\n"
                            +"{blocks=[cocoa,{material=glowstone,persistent=false},glass],direction=SIDE}\n]";
                },ControlTests::decorationIcons)
                .register(hooks);
    }
    private static void decorationIcons(TestContext c,ITestPlatform h){
        command(c,h,"config","config | open main menu");
        waitForSlots(c,h,54);
        click(c,h,"Global");
        click(c,h,"Detection");
        click(c,h,"Decorations","decorations | expect snow, vine, paper, glowstone");
        check(c,() -> {
            List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
            assertSlot(slots,0,"Decoration #0","snow");
            assertSlot(slots,1,"Decoration #1","vine");
            assertSlot(slots,2,"Decoration #2","paper");
            assertSlot(slots,3,"Decoration #3","glowstone");
        });
        c.waitTicks(30);
    }
    private static Map<String,Boolean> permissions(boolean enabled){Map<String,Boolean> values=new HashMap<>();for(String key:new String[]{"toggle","reload","debug","config"})values.put("treefeller."+key,enabled);values.put("treefeller.help",true);return values;}
    private void setup(TestContext c,ITestPlatform h){
        previousToggle=TestArena.onServer(c,() -> PlayerSettings.get(h.playerState(PLAYER)).isToggledOn());
        arena=TestArena.setup(c,h,PLAYER,-4,-6,56,99);
        arena.spawnAll(tree,new int[][]{{0,2},{8,2},{16,2},{24,2},{32,2},{40,2}});
    }
    private void cleanup(TestContext c,ITestPlatform h){
        if(previousToggle!=null){
            check(c,() -> PlayerSettings.get(h.playerState(PLAYER)).setToggledOn(previousToggle));
            previousToggle=null;
        }
    }
    private void configuration(TestContext c,ITestPlatform h){
        Path path=TreeFellerCore.connector.configurationPath();byte[] original;
        try{original=Files.exists(path)?Files.readAllBytes(path):null;}catch(IOException ex){throw new IllegalStateException(ex);}
        boolean bukkit=h.supports(TestFeature.BUKKIT_INTEGRATION);
        String platformMenu=bukkit?"Bukkit":"Compatibility";
        ITestPlatform.TestOutputRecorder capture=TestArena.onServer(c,() -> h.recordOutput(PLAYER));
        try{
            command(c,h,"config","config | open main menu");
            waitForSlots(c,h,54);
            c.waitTicks(12);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                equal(54,slots.size(),"Main menu has 54 slots");
                assertReadable(slots,"Main menu");
                assertSlot(slots,0,"WARNING","glass_pane");
                assertUnsavedWarning(slots,false);
                assertSlot(slots,11,"Global","grass");
                assertSlot(slots,13,"Tools","iron_axe");
                assertSlot(slots,15,"Trees","sapling");
                assertSlot(slots,20,"Messages","paper");
                assertSlot(slots,22,"Debug","comparator");
                assertSlot(slots,24,platformMenu,"anvil");
                assertSlot(slots,40,"Save Configuration","concrete","wool");
                equal(new HashSet<>(Arrays.asList("WARNING","Global","Tools","Trees","Messages","Debug",platformMenu,"Save Configuration")),
                    slots.stream().map(s -> s.title).collect(Collectors.toSet()),"Main menu entries for this platform");
                if(!bukkit)equal(Collections.singletonList("0 compatibilities"),slots.get(24).lore,"Compatibility count");
                long distinctMaterials=slots.stream().map(s -> s.material).filter(m -> !m.isEmpty()).distinct().count();
                if(distinctMaterials<6)throw new AssertionError("Expected distinct category icons, got "+distinctMaterials+": "+slots.stream().map(s -> s.material).distinct().collect(Collectors.toList()));
            });
            OptionalInt mainWindow = TestArena.onServer(c,() -> h.controlWindowId(PLAYER));
            if(mainWindow.isPresent()&&mainWindow.getAsInt()<=0)throw new AssertionError("Main menu must have a nonzero window ID");
            clickSlot(c,h,0,"config | warning pane stays in its slot");
            check(c,() -> {
                equal(mainWindow,h.controlWindowId(PLAYER),"Warning click keeps the main window open");
                assertSlot(h.controlSlots(PLAYER),0,"WARNING","glass_pane");
                assertSlot(h.controlSlots(PLAYER),13,"Tools","iron_axe");
            });
            click(c,h,"Global");
            c.waitTicks(10);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                if(mainWindow.isPresent()){
                    int windowId = h.controlWindowId(PLAYER).getAsInt();
                    if(windowId<=0||windowId==mainWindow.getAsInt())throw new AssertionError("Global menu must have its own window ID");
                }
                assertReadable(slots,"Global menu");
                assertSlot(slots,0,"Trigger","lever");
                assertSlot(slots,1,"Detection","compass");
                assertSlot(slots,53,"Back",h.supportsMaterial("barrier")?"barrier":"redstone_block");
            });
            assertMenuCloses(c,capture,0,"Main menu to Global");
            click(c,h,"Trigger");
            c.waitTicks(10);
            check(c,() -> assertReadable(h.controlSlots(PLAYER),"Trigger menu"));
            click(c,h,"Default Enabled");
            c.waitTicks(10);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                equal(9,slots.size(),"Boolean editor has 9 slots");
                assertReadable(slots,"Boolean editor");
                assertSlot(slots,0,"True","paper");
            });
            assertMenuCloses(c,capture,0,"Trigger to boolean editor");
            click(c,h,"Set to FALSE");
            check(c,() -> {
                equal(false,TreeFellerCore.config.global.trigger.default_enabled,"Boolean editor applies immediately");
                assertSlot(h.controlSlots(PLAYER),0,"False","paper");
                equal(false,capture.messages().stream().anyMatch(m -> m.text.startsWith("Configuration updated.")),
                    "Editing does not send a configuration update message");
            });
            assertMenuCloses(c,capture,0,"Editing boolean value");
            close(c,h,"Default Enabled | return to Trigger");
            check(c,() -> equal(true,h.controlEntries(PLAYER).contains("Cooldown"),"Closing the value editor returns to Trigger"));
            int closesAfterEscape=TestArena.onServer(c,() -> capture.menuCloses().orElse(0));
            click(c,h,"Cooldown");
            c.waitTicks(10);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                equal(9,slots.size(),"Integer editor has 9 slots");
                assertReadable(slots,"Integer editor");
            });
            click(c,h,"+10");
            check(c,() -> equal(10,TreeFellerCore.config.global.trigger.cooldown,"Integer +10 button"));
            click(c,h,"-1");
            check(c,() -> equal(9,TreeFellerCore.config.global.trigger.cooldown,"Integer -1 button"));
            clickSlot(c,h,0,"Cooldown display | type 7");
            assertMenuCloses(c,capture,closesAfterEscape+1,"Cooldown editor to chat input");
            submit(c,h,"7");
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Numeric text edit"));
            clickSlot(c,h,0,"Cooldown display | reject invalid");
            submit(c,h,"\"invalid\"");
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Invalid edit leaves configuration intact"));
            click(c,h,"Back");
            close(c,h,"Trigger | return to Global");
            check(c,() -> assertSlot(h.controlSlots(PLAYER),0,"Trigger","lever"));
            close(c,h,"Global | return to main menu");
            check(c,() -> assertUnsavedWarning(h.controlSlots(PLAYER),true));
            close(c,h,"Main menu | exit configuration");
            check(c,() -> equal(0,h.controlSlots(PLAYER).size(),"Closing the main menu exits the editor"));
            command(c,h,"config","config | reopen with unsaved changes");
            waitForSlots(c,h,54);
            check(c,() -> assertUnsavedWarning(h.controlSlots(PLAYER),true));
            click(c,h,"Debug");
            c.waitTicks(6);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                assertReadable(slots,"Debug menu");
                ITestPlatform.ControlSlot overlay=slots.stream().filter(s -> s.title.equals("Block Changes")).findFirst()
                    .orElseThrow(() -> new AssertionError("Missing Block Changes setting"));
                equal(true,String.join(" ",overlay.lore).contains("using client-only block changes"),"Overlay tooltip describes client block changes");
            });
            click(c,h,"Text Level");
            c.waitTicks(8);
            check(c,() -> assertReadable(h.controlSlots(PLAYER),"Enum editor"));
            click(c,h,"Set to SUMMARY");
            check(c,() -> equal(DebugLevel.SUMMARY,TreeFellerCore.config.debug.text_level,"Enum editor applies immediately"));
            click(c,h,"Back");
            click(c,h,"Back");
            click(c,h,"Save Configuration");
            check(c,() -> {
                equal(7,ConfigReader.read(path).global.trigger.cooldown,"Saved numeric value");
                equal(false,ConfigReader.read(path).global.trigger.default_enabled,"Saved boolean");
                equal(DebugLevel.SUMMARY,ConfigReader.read(path).debug.text_level,"Saved enum");
                assertUnsavedWarning(h.controlSlots(PLAYER),false);
            });
            click(c,h,"Global");click(c,h,"Trigger");click(c,h,"Cooldown");click(c,h,"+10");
            check(c,() -> equal(17,TreeFellerCore.config.global.trigger.cooldown,"Unsaved edit applies immediately"));
            label(c,h,"reload from console | discard unsaved cooldown");
            c.executeConsole("treefeller reload");c.waitTicks(5);
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Console reload applied"));
            close(c,h,"Cooldown | return to Trigger after reload");
            click(c,h,"Back");click(c,h,"Back");
            check(c,() -> assertUnsavedWarning(h.controlSlots(PLAYER),false));
            close(c,h,"Main menu | exit configuration");
            label(c,h,"toggle from console | safe player requirement");
            c.executeConsole("treefeller off");c.waitTicks(2);
            check(c,() -> TreeFellerCore.config.global.trigger.cooldown=99);
            command(c,h,"reload","reload | restore saved value");
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Reload applied"));
            try{Files.write(path,"unknown_key = true".getBytes(StandardCharsets.UTF_8));}catch(IOException ex){throw new IllegalStateException(ex);}
            command(c,h,"reload","reload malformed config | retain live configuration");
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Failed reload preserved live value"));
            command(c,h,"config","config | tools, trees, effects, messages");
            waitForSlots(c,h,54);
            click(c,h,platformMenu);
            if(bukkit){
                check(c,() -> {
                    List<String> entries=h.controlEntries(PLAYER);
                    equal(true,entries.contains("Send Block Break Events"),"Bukkit block break setting");
                    equal(true,entries.contains("Compatibility"),"Bukkit compatibility settings");
                });
                click(c,h,"Compatibility");
                check(c,() -> equal(true,h.controlEntries(PLAYER).contains("Worldguard"),"Bukkit integration option"));
                click(c,h,"Back");
            }else{
                check(c,() -> equal(Collections.singletonList("Back"),
                    h.controlSlots(PLAYER).stream().filter(s -> !s.material.isEmpty()).map(s -> s.title).collect(Collectors.toList()),
                    "Compatibility menu contains only navigation"));
            }
            click(c,h,"Back");
            click(c,h,"Tools");
            c.waitTicks(8);
            check(c,() -> assertReadable(h.controlSlots(PLAYER),"Tools menu"));
            int toolsBefore=TestArena.onServer(c,() -> TreeFellerCore.config.tools.length);
            click(c,h,"Add Tool");submit(c,h,"{item=diamond_axe}");
            check(c,() -> {
                equal(toolsBefore+1,TreeFellerCore.config.tools.length,"Tool added");
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                assertReadable(slots,"Tools menu after add");
                assertSlot(slots,toolsBefore,"Tool #"+toolsBefore,"diamond_axe");
            });
            click(c,h,"Tool #"+toolsBefore);
            check(c,() -> equal(bukkit,h.controlEntries(PLAYER).contains("Bukkit"),"Bukkit options in tool editor"));
            click(c,h,"Back");
            click(c,h,"Back");
            click(c,h,"Messages");
            click(c,h,"Toggle On");
            click(c,h,"Chat");
            click(c,h,"Edit Value");submit(c,h,"Editor message");
            check(c,() -> equal("Editor message",TreeFellerCore.config.messages.toggle_on.chat,"Message edited"));
            click(c,h,"Back");click(c,h,"Back");click(c,h,"Back");
            click(c,h,"Global");click(c,h,"Result");
            c.waitTicks(10);
            check(c,() -> {
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                assertReadable(slots,"Result menu");
                long distinctMaterials=slots.stream().map(s -> s.material).filter(m -> !m.isEmpty()).distinct().count();
                if(distinctMaterials<12)throw new AssertionError("Expected distinct semantic icons in Result menu, got "+distinctMaterials+": "+slots.stream().map(s -> s.material).distinct().collect(Collectors.toList()));
            });
            click(c,h,"Effects");
            click(c,h,"Add Effect");submit(c,h,"{type=SOUND,location=TOOL,sound=block.note_block.bell}");
            check(c,() -> equal(1,TreeFellerCore.config.global.result.effects.length,"Effect added"));
            click(c,h,"Effect #0");click(c,h,"Volume");
            clickSlot(c,h,0,"Volume display | type 0.5");submit(c,h,"0.5");
            check(c,() -> equal(0.5f,TreeFellerCore.config.global.result.effects[0].volume,"Effect edited"));
            click(c,h,"Back");click(c,h,"Delete Entry");
            check(c,() -> equal(0,TreeFellerCore.config.global.result.effects.length,"Effect removed"));
            click(c,h,"Back");click(c,h,"Back");click(c,h,"Back");
            click(c,h,"Trees");
            c.waitTicks(10);
            int treesBefore=TestArena.onServer(c,() -> TreeFellerCore.config.trees.length);
            String treeEntry=TestArena.onServer(c,() -> "{trunk=["+(h.supportsMaterial("oak_log")?"oak_log":"log")+"],leaves=["+(h.supportsMaterial("oak_leaves")?"oak_leaves":"leaves")+"]}");
            click(c,h,"Add Tree");submit(c,h,treeEntry);
            check(c,() -> {
                equal(treesBefore+1,TreeFellerCore.config.trees.length,"Tree added");
                List<ITestPlatform.ControlSlot> slots=h.controlSlots(PLAYER);
                assertReadable(slots,"Trees menu after add");
                assertSlot(slots,treesBefore,"Tree #"+treesBefore,"log");
            });
            click(c,h,"Tree #"+treesBefore);
            check(c,() -> equal(bukkit,h.controlEntries(PLAYER).contains("Bukkit"),"Bukkit options in tree editor"));
            click(c,h,"Back");
            click(c,h,"Back");click(c,h,"Global");click(c,h,"Trigger");click(c,h,"Cooldown");
            clickSlot(c,h,0,"Cooldown display | pending stale edit");
            check(c,() -> {try{ConfigWriter.write(path,TreeFellerCore.config);}catch(IOException ex){throw new IllegalStateException(ex);}});
            command(c,h,"reload","reload while input pending | reject stale edit");
            submit(c,h,"23");
            check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Stale edit refused"));
            click(c,h,"Global");click(c,h,"Trigger");click(c,h,"Cooldown");
            clickSlot(c,h,0,"Cooldown display | pending revoked edit");
            Runnable revoke=TestArena.onServer(c,() -> h.permissions(PLAYER,Collections.singletonMap("treefeller.config",false)));
            try{submit(c,h,"99");check(c,() -> equal(7,TreeFellerCore.config.global.trigger.cooldown,"Revoked editor permission refused"));}
            finally{check(c,revoke);}
            check(c,() -> h.closeControl(PLAYER));
        }finally{
            check(c,capture::close);
            try{if(original==null)Files.deleteIfExists(path);else Files.write(path,original);}catch(IOException ex){throw new IllegalStateException(ex);}
        }
    }
    private static void messageOptionCounts(TestContext c,ITestPlatform h){
        command(c,h,"config","messages.trigger.day_time | all channels unset");
        waitForSlots(c,h,54);
        click(c,h,"Messages");
        assertSummary(c,h,"Trigger","0 / 16 options set");
        click(c,h,"Trigger");
        assertSummary(c,h,"Day Time","0 / 6 options set");
        click(c,h,"Day Time");
        assertSummary(c,h,"Global","Not set");
        click(c,h,"Min");
        click(c,h,"Global");
        click(c,h,"Actionbar");
        click(c,h,"Edit Value");
        submit(c,h,"Daytime minimum");
        click(c,h,"Back");
        click(c,h,"Back");
        assertSummary(c,h,"Global","Actionbar: \"Daytime minimum\"");
        click(c,h,"Back");
        assertSummary(c,h,"Min","1 / 4 options set");
        click(c,h,"Back");
        assertSummary(c,h,"Day Time","1 / 6 options set");
        assertSummary(c,h,"Moon Phase","0 / 6 options set");
        click(c,h,"Back");
        assertSummary(c,h,"Trigger","1 / 16 options set");
    }
    private static void assertSummary(TestContext c,ITestPlatform h,String title,String expected){
        check(c,() -> {
            ITestPlatform.ControlSlot slot=h.controlSlots(PLAYER).stream().filter(s -> s.title.equals(title)).findFirst()
                    .orElseThrow(() -> new AssertionError("Missing UI entry "+title));
            equal(expected,slot.lore.isEmpty()?null:slot.lore.get(0),title+" summary");
        });
    }
    private static void assertMenuCloses(TestContext c, ITestPlatform.TestOutputRecorder capture, int expected, String context){
        check(c,() -> capture.menuCloses().ifPresent(actual -> equal(expected,actual,context+" close packets")));
    }
    private static void assertReadable(List<ITestPlatform.ControlSlot> slots,String context){
        if(slots.isEmpty())throw new AssertionError(context+": no inventory open");
        for(ITestPlatform.ControlSlot slot : slots){
            if(slot.title.contains("\":")||slot.title.contains("{\""))
                throw new AssertionError(context+" slot "+slot.slot+" has raw JSON in title: "+slot.title);
            for(String line : slot.lore){
                if(line.contains("\":")||line.contains("{\""))
                    throw new AssertionError(context+" slot "+slot.slot+" ("+slot.title+") has raw JSON in lore: "+line);
                if(line.length()>55)
                    throw new AssertionError(context+" slot "+slot.slot+" ("+slot.title+") lore line too long ("+line.length()+"): "+line);
            }
        }
    }
    private static void assertSlot(List<ITestPlatform.ControlSlot> slots,int index,String expectedTitle,String... allowedMaterialSubstrings){
        if(index<0||index>=slots.size())throw new AssertionError("Missing slot "+index+" (size "+slots.size()+")");
        ITestPlatform.ControlSlot slot=slots.get(index);
        equal(expectedTitle,slot.title,"Slot "+index+" title");
        if(allowedMaterialSubstrings.length>0){
            for(String sub : allowedMaterialSubstrings){
                if(slot.material.contains(sub))return;
            }
            throw new AssertionError("Slot "+index+" ("+expectedTitle+") unexpected material: "+slot.material+", expected one of "+Arrays.toString(allowedMaterialSubstrings));
        }
    }
    private static void assertUnsavedWarning(List<ITestPlatform.ControlSlot> slots,boolean expected){
        assertSlot(slots,0,"WARNING","glass_pane");
        List<String> lore=slots.get(0).lore;
        equal(expected,lore.contains("You have unsaved changes."),"Unsaved changes warning");
        equal(expected,lore.contains("They will be lost on reload or server restart."),"Warning explains when changes are lost");
    }
    private static void close(TestContext c,ITestPlatform h,String description){
        label(c,h,"config close | "+description);
        check(c,() -> h.closeControl(PLAYER));
        c.waitTicks(3);
    }
    private static void waitForSlots(TestContext c,ITestPlatform h,int expectedSize){
        for(int i=0;i<30;i++){
            int size=TestArena.onServer(c,() -> h.controlSlots(PLAYER).size());
            if(size==expectedSize)return;
            c.waitTicks(2);
        }
    }
    private static void click(TestContext c,ITestPlatform h,String title){
        click(c,h,title,"config | "+title);
    }
    private static void click(TestContext c,ITestPlatform h,String title,String description){
        label(c,h,description);
        TestArena.onServer(c,() -> {List<String> entries=h.controlEntries(PLAYER);int slot=entries.indexOf(title);if(slot<0)throw new AssertionError("Missing UI entry "+title+": "+entries);h.clickControl(PLAYER,slot);return null;});c.waitTicks(3);
    }
    private static void clickSlot(TestContext c,ITestPlatform h,int slot,String description){
        label(c,h,description);
        check(c,() -> h.clickControl(PLAYER,slot));c.waitTicks(3);
    }
    private static void submit(TestContext c,ITestPlatform h,String text){label(c,h,"config value="+text);check(c,() -> h.submitControlText(PLAYER,text));c.waitTicks(2);}
    private static void command(TestContext c,ITestPlatform h,String args,String description){label(c,h,description);c.sendPlayerCommand("treefeller "+args);}
    private static void label(TestContext c,ITestPlatform h,String label){check(c,() -> h.showTestStatus(PLAYER,label));}
    private static void check(TestContext c,Runnable action){TestArena.onServer(c,() -> {action.run();return null;});}
    private static void equal(Object expected,Object actual,String label){if(!Objects.equals(expected,actual))throw new AssertionError(label+": expected "+expected+", got "+actual);}
    private static ControlAudience audience(ITestPlatform h){return new ControlAudience(){
        public boolean hasPermission(String permission){return h.playerState(PLAYER).hasPermission(permission);}
        public void sendMessage(String message){h.playerState(PLAYER).sendMessage(message);}
        public IPlayerConnector player(){return h.playerState(PLAYER);}
        public void show(Screen screen){throw new AssertionError("Unexpected screen");}
        public void requestText(String title,String initial,Consumer<String> submit,Runnable cancel){throw new AssertionError("Unexpected input");}
    };}
    private void finish(TestContext c,ITestPlatform h){check(c,() -> {h.closeControl(PLAYER);h.prepareCamera(PLAYER);});c.teleportPlayer(PLAYER,20.5,arena.floorY+20,-15.5,0.0,40.0);c.waitTicks(40);}
}
