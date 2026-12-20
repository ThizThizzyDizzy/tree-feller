package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
final class MojangTestPlatform implements ITestPlatform{
    private final MojangBackend backend;
    MojangTestPlatform(MojangBackend backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private ServerPlayer player(String name){
        ServerPlayer player = backend.server.getPlayerList().getPlayerByName(name);
        if(player==null)throw new IllegalArgumentException("Offline test player: "+name);
        return player;
    }
    private MojangPlayerConnector state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return player(name).getUUID();}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return ForgePermissions.apply(player(name).getUUID(), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        MojangBackend.BreakHook hook = (level, p, pos) -> {
            if(!p.getName().getString().equals(name))return true;
            long packed = BlockPos.toPos(pos.getX(), pos.getY(), pos.getZ());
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
        Map<ServerLevel, Integer> previous = new LinkedHashMap<>();
        for(ServerLevel level : backend.server.getAllLevels()){
            previous.put(level, MojangVersions.world.getRandomTickSpeed(level));
            MojangVersions.world.setRandomTickSpeed(backend.server, level, 0);
        }
        return () -> previous.forEach((level, value) -> MojangVersions.world.setRandomTickSpeed(backend.server, level, value));
    }
    @Override public ItemCapture captureItems(String name){
        ServerLevel level = MojangVersions.player.playerWorld(player(name));
        List<ItemObservation> captured = new ArrayList<>();
        MojangBackend.ItemSpawnHook hook = (spawnLevel, entity) -> {
            if(spawnLevel!=level)return;
            ItemStack stack = entity.getItem();
            if(stack.isEmpty())return;
            captured.add(new ItemObservation(entity.getX(), entity.getY(), entity.getZ(),
                    MojangMaterials.name(stack.getItem()).replace("minecraft:", ""), stack.getCount()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new MojangTestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){MojangVersions.player.closeScreen(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(MojangVersions.player.playerWorld(player(name)));}
    @Override public void preparePlayer(String name, boolean survival){
        ServerPlayer p = player(name);
        MojangVersions.player.setGameMode(p, survival ? GameType.SURVIVAL : GameType.CREATIVE);
        p.getInventory().clearContent();
        state(name).setTool(new MojangItemConnector(MojangMaterials.item("iron_axe")));
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(5.0f);
        state(name).setExhaustion(0.0f);
        MojangVersions.player.setFallDistance(p, 0.0);
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        GameType type = GameType.byName(mode.name().toLowerCase(Locale.ROOT), GameType.SURVIVAL);
        MojangVersions.player.setGameMode(player(name), type);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).setShiftKeyDown(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = MojangMaterials.name(material);
        return MojangMaterials.items.containsKey(id) || MojangMaterials.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return MojangVersions.nbt.supportsExtendedReach();}
    @Override public boolean usesItemComponents(){return MojangVersions.nbt.usesComponents();}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack base = MojangMaterials.item(fixture.material);
        ItemStack item = MojangVersions.nbt.equipTestItem(backend.server, fixture, base);
        state(name).setTool(new MojangItemConnector(item));
    }
    @Override public void setCustomModelData(String name, Integer value){
        ItemStack current = ((MojangItemConnector)tool(name)).stack;
        state(name).setTool(new MojangItemConnector(MojangVersions.nbt.setCustomModelData(backend.server, current, value)));
    }
    @Override public Runnable preventItemPickup(String name){
        UUID id = player(name).getUUID();
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        MojangPlayerConnector p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Item target = MojangMaterials.itemType(material);
        ServerPlayer p = player(name);
        int count = 0;
        for(int i = 0; i<p.getInventory().getContainerSize(); i++){
            ItemStack s = p.getInventory().getItem(i);
            if(!s.isEmpty() && s.getItem()==target)count += s.getCount();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = MojangMaterials.item(material);
        stack.setCount(count);
        state(name).setInventoryItem(slot, new MojangItemConnector(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        MojangVersions.player.setMayFly(player(name), true, true);
    }
    @Override public void showTestStatus(String name, String message){
        MojangVersions.player.sendMessage(player(name), "[TreeFeller test] "+message, false);
    }
    private final class TestWorld implements ITestWorld{
        final ServerLevel level;
        final MojangWorldConnector state;
        TestWorld(ServerLevel level){
            this.level = level;
            this.state = backend.world(level);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return MojangMaterials.blocks.containsKey(MojangMaterials.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            BlockState s = MojangMaterials.block(material);
            if(leafDistance>=0 && s.hasProperty(BlockStateProperties.DISTANCE)){
                s = s.setValue(BlockStateProperties.DISTANCE, Math.max(1, Math.min(7, leafDistance)));
            }
            if(axis!=null)s = ((MojangSnapshot)new MojangSnapshot(s).withAxis(axis)).state;
            MojangVersions.world.setBlockNoPhysics(level, new net.minecraft.core.BlockPos(x, y, z), s);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
            BlockState s = level.getBlockState(p);
            if(s.hasProperty(BlockStateProperties.PERSISTENT)){
                MojangVersions.world.setBlockNoPhysics(level, p, s.setValue(BlockStateProperties.PERSISTENT, persistent));
            }
        }
        @Override public String blockState(int x, int y, int z){return level.getBlockState(new net.minecraft.core.BlockPos(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return MojangMaterials.name(level.getBlockState(new net.minecraft.core.BlockPos(x, y, z))).equals(MojangMaterials.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Entity e : MojangVersions.world.allEntities(level)){
                if(!e.isRemoved() && e instanceof FallingBlockEntity){
                    FallingBlockEntity fb = (FallingBlockEntity)e;
                    Vec3 v = fb.getDeltaMovement();
                    result.add(new FallingObservation(fb.getX(), fb.getY(), fb.getZ(), v.x, v.y, v.z,
                            MojangMaterials.name(fb.getBlockState()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : MojangVersions.world.allEntities(level)){
                if(!e.isRemoved() && e instanceof FallingBlockEntity)toRemove.add(e);
            }
            for(Entity e : toRemove){
                MojangFallingBlock handle = backend.falling.get(e.getUUID());
                if(handle!=null)handle.remove();
                else e.discard();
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
            LivingEntity target = (LivingEntity)MojangVersions.player.spawnVillager(level, x, y, z);
            return new TestTarget(){
                @Override public float health(){return target.getHealth();}
                @Override public void remove(){if(!target.isRemoved())target.discard();}
            };
        }
        private boolean inside(Entity e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return e.getX()>=minX && e.getY()>=minY && e.getZ()>=minZ && e.getX()<=maxX && e.getY()<=maxY && e.getZ()<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Entity e : MojangVersions.world.allEntities(level)){
                if(!e.isRemoved() && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    MojangItemConnector item = new MojangItemConnector(((ItemEntity)e).getItem());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new MojangItemDefinition(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : MojangVersions.world.allEntities(level)){
                if(!e.isRemoved() && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ))toRemove.add(e);
            }
            for(Entity e : toRemove)e.discard();
        }
        @Override public void loadChunk(int x, int z){level.getChunk(x, z);}
        @Override public long fullTime(){return MojangVersions.world.getTimeOfDay(level);}
        @Override public void setFullTime(long ticks){MojangVersions.world.setTimeOfDay(level, ticks);}
        @Override public boolean daylightCycle(){return MojangVersions.world.getDaylightCycle(level);}
        @Override public void setDaylightCycle(boolean enabled){MojangVersions.world.setDaylightCycle(backend.server, level, enabled);}
        @Override public boolean mobSpawning(){return MojangVersions.world.getMobSpawning(level);}
        @Override public void setMobSpawning(boolean enabled){MojangVersions.world.setMobSpawning(backend.server, level, enabled);}
        @Override public String dimension(){return MojangVersions.registries.dimensionId(level);}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            MojangVersions.world.setBiome(level, x, y, z, MojangMaterials.name(biome));
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            int minY = state.minHeight();
            int maxY = state.maxHeight();
            for(Entity e : MojangVersions.world.allEntities(level)){
                if(!e.isRemoved() && e instanceof LivingEntity && !(e instanceof ServerPlayer) && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    toRemove.add(e);
                }
            }
            for(Entity e : toRemove)e.discard();
        }
        @Override public void daylight(){
            setFullTime(6000L);
            MojangVersions.world.clearWeather(level);
        }
    }
}
