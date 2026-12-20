package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.GameType;
import net.minecraft.block.BlockState;
final class SrgFlattenedTestPlatform implements ITestPlatform{
    private final SrgFlattenedBackend backend;
    SrgFlattenedTestPlatform(SrgFlattenedBackend backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private ServerPlayerEntity player(String name){
        ServerPlayerEntity player = backend.server.func_184103_al().func_152612_a(name);
        if(player==null)throw new IllegalArgumentException("Offline test player: "+name);
        return player;
    }
    private SrgFlattenedPlayerConnector state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return SrgFlattenedVersions.player.entityUuid(player(name));}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return ForgePermissions.apply(SrgFlattenedVersions.player.entityUuid(player(name)), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        SrgFlattenedBackend.BreakHook hook = (level, p, pos) -> {
            if(!p.func_200200_C_().getString().equals(name))return true;
            long packed = BlockPos.toPos(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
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
        Map<ServerWorld, Integer> previous = new LinkedHashMap<>();
        for(ServerWorld level : backend.server.func_212370_w()){
            previous.put(level, SrgFlattenedVersions.world.getRandomTickSpeed(level));
            SrgFlattenedVersions.world.setRandomTickSpeed(backend.server, level, 0);
        }
        return () -> previous.forEach((level, value) -> SrgFlattenedVersions.world.setRandomTickSpeed(backend.server, level, value));
    }
    @Override public ItemCapture captureItems(String name){
        ServerWorld level = SrgFlattenedVersions.player.playerWorld(player(name));
        List<ItemObservation> captured = new ArrayList<>();
        SrgFlattenedBackend.ItemSpawnHook hook = (spawnLevel, entity) -> {
            if(spawnLevel!=level)return;
            ItemStack stack = entity.func_92059_d();
            if(stack.func_190926_b())return;
            captured.add(new ItemObservation(SrgFlattenedVersions.player.entityX(entity), SrgFlattenedVersions.player.entityY(entity), SrgFlattenedVersions.player.entityZ(entity),
                    SrgFlattenedMaterials.name(stack.func_77973_b()).replace("minecraft:", ""), stack.func_190916_E()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new SrgFlattenedTestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){SrgFlattenedVersions.player.closeScreen(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(SrgFlattenedVersions.player.playerWorld(player(name)));}
    @Override public void preparePlayer(String name, boolean survival){
        ServerPlayerEntity p = player(name);
        SrgFlattenedVersions.player.setGameMode(p, survival ? GameType.SURVIVAL : GameType.CREATIVE);
        p.field_71071_by.func_174888_l();
        state(name).setTool(new SrgFlattenedItemConnector(SrgFlattenedMaterials.item("iron_axe")));
        p.func_70606_j(p.func_110138_aP());
        p.func_71024_bL().func_75114_a(20);
        SrgFlattenedVersions.player.setSaturation(p, 5.0f);
        state(name).setExhaustion(0.0f);
        SrgFlattenedVersions.player.setFallDistance(p, 0.0);
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        GameType type = GameType.valueOf(mode.name());
        SrgFlattenedVersions.player.setGameMode(player(name), type);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){SrgFlattenedVersions.player.setSneaking(player(name), sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = SrgFlattenedMaterials.name(material);
        return SrgFlattenedMaterials.items.containsKey(id) || SrgFlattenedMaterials.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return SrgFlattenedVersions.nbt.supportsExtendedReach();}
    @Override public boolean usesItemComponents(){return SrgFlattenedVersions.nbt.usesComponents();}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack base = SrgFlattenedMaterials.item(fixture.material);
        ItemStack item = SrgFlattenedVersions.nbt.equipTestItem(backend.server, fixture, base);
        state(name).setTool(new SrgFlattenedItemConnector(item));
    }
    @Override public void setCustomModelData(String name, Integer value){
        ItemStack current = ((SrgFlattenedItemConnector)tool(name)).stack;
        state(name).setTool(new SrgFlattenedItemConnector(SrgFlattenedVersions.nbt.setCustomModelData(backend.server, current, value)));
    }
    @Override public Runnable preventItemPickup(String name){
        UUID id = SrgFlattenedVersions.player.entityUuid(player(name));
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        SrgFlattenedPlayerConnector p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Item target = SrgFlattenedMaterials.itemType(material);
        ServerPlayerEntity p = player(name);
        int count = 0;
        for(int i = 0; i<p.field_71071_by.func_70302_i_(); i++){
            ItemStack s = p.field_71071_by.func_70301_a(i);
            if(!s.func_190926_b() && s.func_77973_b()==target)count += s.func_190916_E();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = SrgFlattenedMaterials.item(material);
        stack.func_190920_e(count);
        state(name).setInventoryItem(slot, new SrgFlattenedItemConnector(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        SrgFlattenedVersions.player.setMayFly(player(name), true, true);
    }
    @Override public void showTestStatus(String name, String message){
        SrgFlattenedVersions.player.sendMessage(player(name), "[TreeFeller test] "+message, false);
    }
    private final class TestWorld implements ITestWorld{
        final ServerWorld level;
        final SrgFlattenedWorldConnector state;
        TestWorld(ServerWorld level){
            this.level = level;
            this.state = backend.world(level);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return SrgFlattenedMaterials.blocks.containsKey(SrgFlattenedMaterials.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            BlockState s = SrgFlattenedMaterials.block(material);
            if(leafDistance>=0 && SrgFlattenedVersions.world.hasProperty(s, "distance")){
                s = SrgFlattenedVersions.world.withIntProperty(s, "distance", Math.max(1, Math.min(7, leafDistance)));
            }
            if(axis!=null)s = ((SrgFlattenedSnapshot)new SrgFlattenedSnapshot(s).withAxis(axis)).state;
            SrgFlattenedVersions.world.setBlockNoPhysics(level, new net.minecraft.util.math.BlockPos(x, y, z), s);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
            BlockState s = level.func_180495_p(p);
            if(SrgFlattenedVersions.world.hasProperty(s, "persistent")){
                SrgFlattenedVersions.world.setBlockNoPhysics(level, p, SrgFlattenedVersions.world.withBooleanProperty(s, "persistent", persistent));
            }
        }
        @Override public String blockState(int x, int y, int z){return level.func_180495_p(new net.minecraft.util.math.BlockPos(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return SrgFlattenedMaterials.name(level.func_180495_p(new net.minecraft.util.math.BlockPos(x, y, z))).equals(SrgFlattenedMaterials.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Entity e : SrgFlattenedVersions.world.allEntities(level)){
                if(!SrgFlattenedVersions.player.isEntityRemoved(e) && e instanceof FallingBlockEntity){
                    FallingBlockEntity fb = (FallingBlockEntity)e;
                    double[] v = SrgFlattenedVersions.player.getVelocity(fb);
                    result.add(new FallingObservation(SrgFlattenedVersions.player.entityX(fb), SrgFlattenedVersions.player.entityY(fb), SrgFlattenedVersions.player.entityZ(fb), v[0], v[1], v[2],
                            SrgFlattenedMaterials.name(fb.func_195054_l()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : SrgFlattenedVersions.world.allEntities(level)){
                if(!SrgFlattenedVersions.player.isEntityRemoved(e) && e instanceof FallingBlockEntity)toRemove.add(e);
            }
            for(Entity e : toRemove){
                SrgFlattenedFallingBlock handle = backend.falling.get(SrgFlattenedVersions.player.entityUuid(e));
                if(handle!=null)handle.remove();
                else e.func_70106_y();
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
            LivingEntity target = (LivingEntity)SrgFlattenedVersions.player.spawnVillager(level, x, y, z);
            return new TestTarget(){
                @Override public float health(){return target.func_110143_aJ();}
                @Override public void remove(){if(!SrgFlattenedVersions.player.isEntityRemoved(target))target.func_70106_y();}
            };
        }
        private boolean inside(Entity e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return SrgFlattenedVersions.player.entityX(e)>=minX && SrgFlattenedVersions.player.entityY(e)>=minY && SrgFlattenedVersions.player.entityZ(e)>=minZ && SrgFlattenedVersions.player.entityX(e)<=maxX && SrgFlattenedVersions.player.entityY(e)<=maxY && SrgFlattenedVersions.player.entityZ(e)<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Entity e : SrgFlattenedVersions.world.allEntities(level)){
                if(!SrgFlattenedVersions.player.isEntityRemoved(e) && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    SrgFlattenedItemConnector item = new SrgFlattenedItemConnector(((ItemEntity)e).func_92059_d());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new SrgFlattenedItemDefinition(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : SrgFlattenedVersions.world.allEntities(level)){
                if(!SrgFlattenedVersions.player.isEntityRemoved(e) && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ))toRemove.add(e);
            }
            for(Entity e : toRemove)e.func_70106_y();
        }
        @Override public void loadChunk(int x, int z){level.func_212866_a_(x, z);}
        @Override public long fullTime(){return SrgFlattenedVersions.world.getTimeOfDay(level);}
        @Override public void setFullTime(long ticks){SrgFlattenedVersions.world.setTimeOfDay(level, ticks);}
        @Override public boolean daylightCycle(){return SrgFlattenedVersions.world.getDaylightCycle(level);}
        @Override public void setDaylightCycle(boolean enabled){SrgFlattenedVersions.world.setDaylightCycle(backend.server, level, enabled);}
        @Override public boolean mobSpawning(){return SrgFlattenedVersions.world.getMobSpawning(level);}
        @Override public void setMobSpawning(boolean enabled){SrgFlattenedVersions.world.setMobSpawning(backend.server, level, enabled);}
        @Override public String dimension(){return SrgFlattenedVersions.registries.dimensionId(level);}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            SrgFlattenedVersions.world.setBiome(level, x, y, z, SrgFlattenedMaterials.name(biome));
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            int minY = state.minHeight();
            int maxY = state.maxHeight();
            for(Entity e : SrgFlattenedVersions.world.allEntities(level)){
                if(!SrgFlattenedVersions.player.isEntityRemoved(e) && e instanceof LivingEntity && !(e instanceof ServerPlayerEntity) && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    toRemove.add(e);
                }
            }
            for(Entity e : toRemove)e.func_70106_y();
        }
        @Override public void daylight(){
            setFullTime(6000L);
            SrgFlattenedVersions.world.clearWeather(level);
        }
    }
}
