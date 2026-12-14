package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.breaking.FallVector;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1540;
import net.minecraft.class_1542;
import net.minecraft.class_1646;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2741;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
final class FabricTestPlatformV1_14 implements ITestPlatform{
    private final FabricBackendV1_14 backend;
    FabricTestPlatformV1_14(FabricBackendV1_14 backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private class_3222 player(String name){
        class_3222 player = backend.server.method_3760().method_14566(name);
        if(player==null)throw new IllegalArgumentException("Offline test player: "+name);
        return player;
    }
    private FabricPlayerConnectorV1_14 state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return player(name).method_5667();}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return FabricPermissions.apply(player(name).method_5667(), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        FabricBackendV1_14.BreakHook hook = (world, p, pos) -> {
            if(!IntermediaryVersions.player.textString(p.method_5477()).equals(name))return true;
            long packed = BlockPos.toPos(pos.method_10263(), pos.method_10264(), pos.method_10260());
            positions.add(packed);
            return !cancelled.test(packed);
        };
        backend.breakHooks.add(hook);
        return new BreakCapture(){
            @Override public List<Long> positions(){return new ArrayList<>(positions);}
            @Override public void close(){backend.breakHooks.remove(hook);}
        };
    }
    @Override public Runnable freezeRandomTicks(){
        Map<class_3218, Integer> previous = new LinkedHashMap<>();
        for(class_3218 world : backend.server.method_3738()){
            previous.put(world, IntermediaryVersions.world.getRandomTickSpeed(world));
            IntermediaryVersions.world.setRandomTickSpeed(backend.server, world, 0);
        }
        return () -> previous.forEach((world, value) -> IntermediaryVersions.world.setRandomTickSpeed(backend.server, world, value));
    }
    @Override public ItemCapture captureItems(String name){
        class_3218 world = IntermediaryVersions.player.playerWorld(player(name));
        List<ItemObservation> captured = new ArrayList<>();
        FabricBackendV1_14.ItemSpawnHook hook = (spawnWorld, entity) -> {
            if(spawnWorld!=world)return;
            class_1799 stack = entity.method_6983();
            if(stack.method_7960())return;
            FallVector p = IntermediaryVersions.player.entityPos(entity);
            captured.add(new ItemObservation(p.x, p.y, p.z,
                    FabricMaterialsV1_14.name(stack.method_7909()).replace("minecraft:", ""), stack.method_7947()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new FabricTestOutputRecorderV1_14(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){IntermediaryVersions.player.closeScreen(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(IntermediaryVersions.player.playerWorld(player(name)));}
    @Override public void preparePlayer(String name, boolean survival){
        class_3222 p = player(name);
        IntermediaryVersions.player.setGameMode(p, survival ? class_1934.field_9215 : class_1934.field_9220);
        IntermediaryVersions.player.inventory(p).method_5448();
        state(name).setTool(new FabricItemConnectorV1_14(FabricMaterialsV1_14.item("iron_axe")));
        p.method_6033(p.method_6063());
        p.method_7344().method_7580(20);
        IntermediaryVersions.player.setSaturation(p, 5.0f);
        IntermediaryVersions.player.setExhaustion(p, 0.0f);
        IntermediaryVersions.player.setFallDistance(p, 0.0);
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        class_1934 target = class_1934.method_8378(mode.name().toLowerCase(Locale.ROOT), class_1934.field_9215);
        IntermediaryVersions.player.setGameMode(player(name), target);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).method_5660(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = FabricMaterialsV1_14.name(material);
        return FabricMaterialsV1_14.items.containsKey(id) || FabricMaterialsV1_14.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return IntermediaryVersions.nbt.supportsExtendedReach();}
    @Override public boolean usesItemComponents(){return IntermediaryVersions.nbt.usesComponents();}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        class_1799 base = FabricMaterialsV1_14.item(fixture.material);
        class_1799 built = IntermediaryVersions.nbt.equipTestItem(backend.server, fixture, base);
        state(name).setTool(new FabricItemConnectorV1_14(built));
    }
    @Override public void setCustomModelData(String name, Integer value){
        class_1799 current = ((FabricItemConnectorV1_14)tool(name)).stack;
        state(name).setTool(new FabricItemConnectorV1_14(IntermediaryVersions.nbt.setCustomModelData(backend.server, current, value)));
    }
    @Override public Runnable preventItemPickup(String name){
        UUID id = player(name).method_5667();
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        FabricPlayerConnectorV1_14 p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        class_1792 target = FabricMaterialsV1_14.itemType(material);
        class_3222 p = player(name);
        int size = IntermediaryVersions.player.inventory(p).method_5439();
        int count = 0;
        for(int i = 0; i<size; i++){
            class_1799 s = IntermediaryVersions.player.inventory(p).method_5438(i);
            if(!s.method_7960() && s.method_7909()==target)count += s.method_7947();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        class_1799 stack = FabricMaterialsV1_14.item(material);
        stack.method_7939(count);
        state(name).setInventoryItem(slot, new FabricItemConnectorV1_14(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        IntermediaryVersions.player.setMayFly(player(name), true, true);
    }
    @Override public void showTestStatus(String name, String message){
        IntermediaryVersions.player.sendMessage(player(name), "[TreeFeller test] "+message, false);
    }
    private final class TestWorld implements ITestWorld{
        final class_3218 world;
        final FabricWorldConnectorV1_14 state;
        TestWorld(class_3218 world){
            this.world = world;
            this.state = backend.world(world);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return FabricMaterialsV1_14.blocks.containsKey(FabricMaterialsV1_14.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            class_2680 s = FabricMaterialsV1_14.block(material);
            if(leafDistance>=0)s = FabricSnapshotV1_14.setLeafDistance(s, leafDistance);
            if(axis!=null)s = ((FabricSnapshotV1_14)new FabricSnapshotV1_14(s).withAxis(axis)).state;
            class_2338 pos = new class_2338(x, y, z);
            if(!IntermediaryVersions.flatItemModifiers && IntermediaryVersions.world.blockOf(s) instanceof class_2346){
                class_2680 placeholder = class_2246.field_10340.method_9564();
                world.method_8652(pos, placeholder, 18);
                class_2818 chunk = world.method_8497(x>>4, z>>4);
                int idx = (y>>4)-(IntermediaryVersions.world.minHeight(world)>>4);
                class_2826[] sections = chunk.method_12006();
                if(idx>=0 && idx<sections.length && sections[idx]!=null){
                    sections[idx].method_16675(x & 15, y & 15, z & 15, s);
                    world.method_8413(pos, placeholder, s, 2);
                    return;
                }
            }
            world.method_8652(pos, s, 530);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            class_2338 p = new class_2338(x, y, z);
            class_2680 s = world.method_8320(p);
            world.method_8652(p, FabricSnapshotV1_14.setPersistent(s, persistent), 530);
        }
        @Override public String blockState(int x, int y, int z){return world.method_8320(new class_2338(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return FabricMaterialsV1_14.name(world.method_8320(new class_2338(x, y, z))).equals(FabricMaterialsV1_14.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(class_1297 e : IntermediaryVersions.world.allEntities(world)){
                if(!IntermediaryVersions.player.isEntityRemoved(e) && e instanceof class_1540){
                    class_1540 fb = (class_1540)e;
                    FallVector p = IntermediaryVersions.player.entityPos(fb);
                    FallVector v = IntermediaryVersions.player.entityVelocity(fb);
                    result.add(new FallingObservation(p.x, p.y, p.z, v.x, v.y, v.z,
                            FabricMaterialsV1_14.name(fb.method_6962()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            for(class_1297 e : IntermediaryVersions.world.allEntities(world)){
                if(!IntermediaryVersions.player.isEntityRemoved(e) && e instanceof class_1540){
                    FabricFallingBlockV1_14 handle = backend.falling.get(e.method_5667());
                    if(handle!=null)handle.remove();
                    else IntermediaryVersions.player.removeEntity(e);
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
        @SuppressWarnings("unchecked")
        @Override public TestTarget spawnTarget(double x, double y, double z){
            class_1299<class_1646> type = (class_1299<class_1646>)IntermediaryVersions.registries.entityType("minecraft:villager");
            class_1646 target = new class_1646(type, world);
            IntermediaryVersions.player.setEntityPos(target, x, y, z);
            IntermediaryVersions.player.setVillagerNoAi(target);
            target.method_6033(20.0f);
            world.method_8649(target);
            return new TestTarget(){
                @Override public float health(){return target.method_6032();}
                @Override public void remove(){if(!IntermediaryVersions.player.isEntityRemoved(target))IntermediaryVersions.player.removeEntity(target);}
            };
        }
        private boolean inside(class_1297 e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            FallVector p = IntermediaryVersions.player.entityPos(e);
            return p.x>=minX && p.y>=minY && p.z>=minZ && p.x<=maxX && p.y<=maxY && p.z<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(class_1297 e : IntermediaryVersions.world.allEntities(world)){
                if(!IntermediaryVersions.player.isEntityRemoved(e) && e instanceof class_1542 && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    FabricItemConnectorV1_14 item = new FabricItemConnectorV1_14(((class_1542)e).method_6983());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new FabricItemDefinitionV1_14(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            for(class_1297 e : IntermediaryVersions.world.allEntities(world)){
                if(!IntermediaryVersions.player.isEntityRemoved(e) && e instanceof class_1542 && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    IntermediaryVersions.player.removeEntity(e);
                }
            }
        }
        @Override public void loadChunk(int x, int z){world.method_8497(x, z);}
        @Override public long fullTime(){return IntermediaryVersions.world.getTimeOfDay(world);}
        @Override public void setFullTime(long ticks){IntermediaryVersions.world.setTimeOfDay(world, ticks);}
        @Override public boolean daylightCycle(){return IntermediaryVersions.world.getDaylightCycle(world);}
        @Override public void setDaylightCycle(boolean enabled){IntermediaryVersions.world.setDaylightCycle(backend.server, world, enabled);}
        @Override public boolean mobSpawning(){return IntermediaryVersions.world.getMobSpawning(world);}
        @Override public void setMobSpawning(boolean enabled){IntermediaryVersions.world.setMobSpawning(backend.server, world, enabled);}
        @Override public String dimension(){return IntermediaryVersions.registries.dimensionId(world);}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){IntermediaryVersions.world.setBiome(world, x, y, z, biome);}
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            int minY = state.minHeight();
            int maxY = state.maxHeight();
            for(class_1297 e : IntermediaryVersions.world.allEntities(world)){
                if(!IntermediaryVersions.player.isEntityRemoved(e) && e instanceof class_1309 && !(e instanceof class_3222) && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    IntermediaryVersions.player.removeEntity(e);
                }
            }
        }
        @Override public void daylight(){
            setFullTime(6000L);
            IntermediaryVersions.world.clearWeather(world);
        }
    }
}
