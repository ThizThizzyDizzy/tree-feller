package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.identifier.LegacyIdentifiers;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import net.minecraft.class_1071;
import net.minecraft.class_1157;
import net.minecraft.class_1170;
import net.minecraft.class_1196;
import net.minecraft.class_1197;
import net.minecraft.class_1699;
import net.minecraft.class_197;
import net.minecraft.class_1989;
import net.minecraft.class_322;
import net.minecraft.class_474;
import net.minecraft.class_579;
import net.minecraft.class_795;
import net.minecraft.class_798;
import net.minecraft.class_864;
import net.minecraft.class_963;
import net.minecraft.class_964;
import net.minecraft.class_985;
final class FabricTestPlatformV1_7_10 implements ITestPlatform{
    private final FabricBackendV1_7_10 backend;
    FabricTestPlatformV1_7_10(FabricBackendV1_7_10 backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:
            case CUSTOM_MODEL_DATA:
            case LEAF_DISTANCE:
            case DUST_PARTICLE_SIZE:
            case ACTIONBAR:
            case MARKER_ENTITIES:return false;
            default:return true;
        }
    }
    private class_798 player(String name){
        for(Object obj : backend.server.method_3004().field_2708){
            if(obj instanceof class_798 && ((class_798)obj).method_2518().equals(name))return (class_798)obj;
        }
        throw new IllegalArgumentException("Offline test player: "+name);
    }
    private FabricPlayerConnectorV1_7_10 state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return player(name).method_6099();}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return FabricPermissions.apply(player(name).method_6099(), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        FabricBackendV1_7_10.BreakHook hook = (world, p, x, y, z) -> {
            if(!p.method_2518().equals(name))return true;
            long packed = BlockPos.toPos(x, y, z);
            positions.add(packed);
            return !cancelled.test(packed);
        };
        backend.breakHooks.add(hook);
        return new BreakCapture(){
            @Override public List<Long> positions(){return new ArrayList<>(positions);}
            @Override public void close(){backend.breakHooks.remove(hook);}
        };
    }
    @Override public ItemCapture captureItems(String name){
        class_795 world = (class_795)player(name).field_3248;
        List<ItemObservation> captured = new ArrayList<>();
        FabricBackendV1_7_10.ItemSpawnHook hook = (spawnWorld, entity) -> {
            if(spawnWorld!=world)return;
            class_1071 stack = entity.method_8399();
            if(stack==null || stack.field_4376<=0)return;
            captured.add(new ItemObservation(entity.field_3252, entity.field_3253, entity.field_3254,
                    FabricMaterialsV1_7_10.name(stack).replace("minecraft:", ""), stack.field_4376));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new FabricTestOutputRecorderV1_7_10(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public OptionalInt controlWindowId(String name){return OptionalInt.of(player(name).field_3972.field_4088);}
    @Override public void clickControl(String name, int slot){
        class_798 player = player(name);
        player.field_3972.method_3252(slot, 0, 0, player);
    }
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){player(name).method_3208();}
    @Override public ITestWorld world(String name){return new TestWorld((class_795)player(name).field_3248);}
    @Override public void preparePlayer(String name, boolean survival){
        class_798 p = player(name);
        p.method_3170(survival ? class_1157.field_4573 : class_1157.field_4574);
        for(int i = 0; i<p.field_3999.method_2388(); i++)p.field_3999.method_2383(i, null);
        state(name).setTool(new FabricItemConnectorV1_7_10(FabricMaterialsV1_7_10.item("iron_axe")));
        p.method_6142(p.method_6125());
        state(name).setFoodLevel(20);
        state(name).setSaturationLevel(5.0f);
        state(name).setExhaustion(0.0f);
        p.field_3210 = 0.0f;
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        class_1157 target = class_1157.field_4573;
        for(class_1157 gm : class_1157.values()){
            if(gm.method_3767().equalsIgnoreCase(mode.name())){
                target = gm;
                break;
            }
        }
        player(name).method_3170(target);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).method_2505(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = FabricMaterialsV1_7_10.qualify(material);
        return FabricMaterialsV1_7_10.items.containsKey(id) || FabricMaterialsV1_7_10.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public boolean usesItemComponents(){return false;}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        class_1071 stack = FabricMaterialsV1_7_10.item(fixture.material);
        class_322 tag = stack.field_4379==null ? new class_322() : stack.field_4379;
        if(fixture.components.hasPath("custom_name")){
            class_322 display = tag.method_831("display");
            display.method_815("Name", fixture.components.getString("custom_name"));
            tag.method_814("display", display);
        }
        if(fixture.components.hasPath("lore")){
            class_322 display = tag.method_831("display");
            class_474 list = new class_474();
            for(String line : fixture.components.getStringList("lore"))list.method_7351(new class_579(line));
            display.method_814("Lore", list);
            tag.method_814("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.method_817("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.method_3422(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            class_474 list = new class_474();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                int id = enchantmentId(key);
                if(id>=0){
                    class_322 entry = new class_322();
                    entry.method_816("id", (short)id);
                    entry.method_816("lvl", ((Number)value.unwrapped()).shortValue());
                    list.method_7351(entry);
                }
            });
            tag.method_814("ench", list);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.method_824("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
            }
            tag.method_811("HideFlags", flags);
        }
        if(!tag.method_4386())stack.field_4379 = tag;
        byte[] bytes = FabricNbtV1_7_10.item(stack);
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(bytes);
            NbtCompound data = NbtCompound.read(FabricNbtV1_7_10.INSTANCE.parse(fixture.customData));
            bytes = serialized.withChild("tag", serialized.child("tag").merge(data)).bytes();
            stack = FabricNbtV1_7_10.item(bytes);
        }
        state(name).setTool(new FabricItemConnectorV1_7_10(stack));
    }
    private static int enchantmentId(String name){
        String target = name.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        if(target.equals("durability"))target = "unbreaking";
        if(target.equals("loot_bonus_blocks"))target = "fortune";
        for(int id = 0; id<128; id++){
            String resolved = LegacyIdentifiers.enchantment(id);
            if(resolved!=null && resolved.replace("minecraft:", "").equals(target))return id;
        }
        return -1;
    }
    @Override public void setCustomModelData(String name, Integer value){}
    @Override public Runnable preventItemPickup(String name){
        UUID id = player(name).method_6099();
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        FabricPlayerConnectorV1_7_10 p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        FabricMaterialsV1_7_10.ItemEntry target = FabricMaterialsV1_7_10.itemEntry(material);
        class_798 p = player(name);
        int count = 0;
        for(int i = 0; i<p.field_3999.method_2388(); i++){
            class_1071 s = p.field_3999.method_2381(i);
            if(s!=null && s.method_3421()==target.item && (!target.matchMeta || s.method_3439()==target.meta)){
                count += s.field_4376;
            }
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        class_1071 stack = FabricMaterialsV1_7_10.item(material);
        stack.field_4376 = count;
        state(name).setInventoryItem(slot, new FabricItemConnectorV1_7_10(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        class_798 p = player(name);
        p.field_3998.field_3959 = true;
        p.field_3998.field_3958 = true;
        p.method_3196();
    }
    @Override public void showTestStatus(String name, String message){
        player(name).method_5505(new class_1989("[TreeFeller test] "+message));
    }
    private final class TestWorld implements ITestWorld{
        final class_795 world;
        final FabricWorldConnectorV1_7_10 state;
        TestWorld(class_795 world){
            this.world = world;
            this.state = backend.world(world);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return 256;}
        @Override public boolean supports(String material){return FabricMaterialsV1_7_10.blocks.containsKey(FabricMaterialsV1_7_10.qualify(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            FabricMaterialsV1_7_10.BlockEntry entry = FabricMaterialsV1_7_10.block(material);
            int meta = entry.meta;
            if(axis!=null)meta = ((FabricSnapshotV1_7_10)new FabricSnapshotV1_7_10(entry.block, meta).withAxis(axis)).meta;
            if(y>=0 && y<256){
                class_1196 chunk = world.method_3688(x>>4, z>>4);
                class_1197 section = chunk.method_3918()[y>>4];
                if(section==null){
                    if(entry.block==FabricMaterialsV1_7_10.airBlock)return;
                }else{
                    int lx = x & 15, ly = y & 15, lz = z & 15;
                    if(section.method_6539(lx, ly, lz)==entry.block && (entry.block==FabricMaterialsV1_7_10.airBlock || section.method_3931(lx, ly, lz)==meta))return;
                    String id = FabricMaterialsV1_7_10.qualify(material);
                    if(id.equals("minecraft:grass_block") || id.equals("minecraft:gravel") || id.equals("minecraft:sand") || id.equals("minecraft:red_sand") || id.equals("minecraft:anvil")){
                        section.method_3927(lx, ly, lz, entry.block);
                        section.method_3932(lx, ly, lz, meta);
                        chunk.method_3910();
                        world.method_3709(x, y, z);
                        return;
                    }
                }
                String id = FabricMaterialsV1_7_10.qualify(material);
                if(id.equals("minecraft:gravel") || id.equals("minecraft:sand") || id.equals("minecraft:red_sand") || id.equals("minecraft:anvil")){
                    world.method_4721(x, y, z, FabricMaterialsV1_7_10.block("minecraft:stone").block, 0, 2);
                    section = chunk.method_3918()[y>>4];
                    if(section!=null){
                        section.method_3927(x & 15, y & 15, z & 15, entry.block);
                        section.method_3932(x & 15, y & 15, z & 15, meta);
                        chunk.method_3910();
                        world.method_3709(x, y, z);
                        return;
                    }
                }
            }
            world.method_4721(x, y, z, entry.block, meta, 2);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            int m = world.method_3777(x, y, z);
            world.method_4721(x, y, z, world.method_3774(x, y, z), persistent ? (m | 4) : (m & ~4), 2);
        }
        @Override public String blockState(int x, int y, int z){
            if(y<0 || y>=256)return "minecraft:air:0";
            class_1196 chunk = world.method_3688(x>>4, z>>4);
            class_1197 section = chunk.method_3918()[y>>4];
            if(section==null)return "minecraft:air:0";
            int lx = x & 15, ly = y & 15, lz = z & 15;
            class_197 block = section.method_6539(lx, ly, lz);
            if(block==FabricMaterialsV1_7_10.airBlock)return "minecraft:air:0";
            int meta = section.method_3931(lx, ly, lz);
            String name = FabricMaterialsV1_7_10.name(block, meta);
            if(FabricMaterialsV1_7_10.isLog(block)){
                int orientation = meta & 12;
                String axis = orientation==4 ? "x" : orientation==8 ? "z" : orientation==12 ? "none" : "y";
                return name+"[axis="+axis+"]";
            }
            return name+":"+meta;
        }
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return FabricMaterialsV1_7_10.name(world.method_3774(x, y, z), world.method_3777(x, y, z)).equals(FabricMaterialsV1_7_10.qualify(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Object obj : new ArrayList<>(world.field_4541)){
                if(obj instanceof FabricFallingBlockV1_7_10.TreeFellerFallingBlock){
                    FabricFallingBlockV1_7_10.TreeFellerFallingBlock fb = (FabricFallingBlockV1_7_10.TreeFellerFallingBlock)obj;
                    if(!fb.field_3204){
                        result.add(new FallingObservation(fb.field_3252, fb.field_3253, fb.field_3254, fb.field_3255, fb.field_3256, fb.field_3257,
                                FabricMaterialsV1_7_10.name(fb.customBlock, fb.customMeta).replace("minecraft:", "")));
                    }
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            for(Object obj : new ArrayList<>(world.field_4541)){
                if(obj instanceof class_963){
                    class_963 fb = (class_963)obj;
                    FabricFallingBlockV1_7_10 handle = backend.falling.get(fb.method_6099());
                    if(handle!=null)handle.remove();
                    else fb.method_2563();
                }
            }
        }
        @Override public int fireCount(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(int x = minX; x<=maxX; x++)
                for(int y = minY; y<=maxY; y++)
                    for(int z = minZ; z<=maxZ; z++)
                        if(isMaterial(x, y, z, "fire"))count++;
            return count;
        }
        @Override public TestTarget spawnTarget(double x, double y, double z){
            world.method_3688(((int)Math.floor(x))>>4, ((int)Math.floor(z))>>4);
            class_985 target = new class_985(world);
            target.method_2522(x, y, z);
            target.method_6142(20.0f);
            if(!world.method_3686(target))throw new IllegalStateException("Failed to spawn test target at "+x+","+y+","+z);
            return new TestTarget(){
                @Override public float health(){return target.method_6122();}
                @Override public void remove(){target.method_2563();}
            };
        }
        private boolean inside(class_864 e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return e.field_3252>=minX && e.field_3253>=minY && e.field_3254>=minZ && e.field_3252<=maxX && e.field_3253<=maxY && e.field_3254<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Object obj : new ArrayList<>(world.field_4541)){
                if(obj instanceof class_964 && !((class_964)obj).field_3204 && inside((class_864)obj, minX, minY, minZ, maxX, maxY, maxZ)){
                    FabricItemConnectorV1_7_10 item = new FabricItemConnectorV1_7_10(((class_964)obj).method_8399());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new FabricItemDefinitionV1_7_10(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            for(Object obj : new ArrayList<>(world.field_4541)){
                if(obj instanceof class_964 && inside((class_864)obj, minX, minY, minZ, maxX, maxY, maxZ)){
                    ((class_964)obj).method_2563();
                }
            }
        }
        @Override public void loadChunk(int x, int z){world.method_3688(x, z);}
        @Override public long fullTime(){return world.method_3583();}
        @Override public void setFullTime(long ticks){world.method_3657(ticks);}
        @Override public boolean daylightCycle(){return world.method_3588().method_4149().method_4671("doDaylightCycle");}
        @Override public void setDaylightCycle(boolean enabled){world.method_3588().method_4149().method_4672("doDaylightCycle", String.valueOf(enabled));}
        @Override public boolean mobSpawning(){return world.method_3588().method_4149().method_4671("doMobSpawning");}
        @Override public void setMobSpawning(boolean enabled){world.method_3588().method_4149().method_4672("doMobSpawning", String.valueOf(enabled));}
        @Override public String dimension(){return state.getDimension();}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            String target = FabricMaterialsV1_7_10.qualify(biome);
            class_1170 resolved = null;
            for(class_1170 b : class_1170.method_6433()){
                if(b!=null && FabricMaterialsV1_7_10.biomeId(b).equals(target)){
                    resolved = b;
                    break;
                }
            }
            if(resolved==null)throw new IllegalArgumentException("Unknown biome: "+biome);
            class_1196 chunk = world.method_3688(x>>4, z>>4);
            byte[] array = chunk.method_3921();
            array[((z & 15)<<4) | (x & 15)] = (byte)(resolved.field_4629 & 0xFF);
            chunk.method_3894(array);
            chunk.method_3910();
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            for(Object obj : new ArrayList<>(world.field_4541)){
                if(obj instanceof class_1699 && !(obj instanceof class_798) && inside((class_864)obj, minX, 0, minZ, maxX, 256, maxZ)){
                    ((class_864)obj).method_2563();
                }
            }
        }
        @Override public void daylight(){
            setFullTime(6000L);
            world.method_3588().method_209(false);
            world.method_3588().method_213(false);
            world.method_3588().method_221(0);
            world.method_3588().method_223(0);
        }
    }
}
