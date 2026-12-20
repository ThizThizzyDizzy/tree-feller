package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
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
final class SrgModernTestPlatform implements ITestPlatform{
    private final SrgModernBackend backend;
    SrgModernTestPlatform(SrgModernBackend backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private ServerPlayer player(String name){
        ServerPlayer player = backend.server.m_6846_().m_11255_(name);
        if(player==null)throw new IllegalArgumentException("Offline test player: "+name);
        return player;
    }
    private SrgModernPlayerConnector state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return SrgModernVersions.player.entityUuid(player(name));}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return ForgePermissions.apply(SrgModernVersions.player.entityUuid(player(name)), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        SrgModernBackend.BreakHook hook = (level, p, pos) -> {
            if(!p.m_7755_().getString().equals(name))return true;
            long packed = BlockPos.toPos(pos.m_123341_(), pos.m_123342_(), pos.m_123343_());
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
        for(ServerLevel level : backend.server.m_129785_()){
            previous.put(level, SrgModernVersions.world.getRandomTickSpeed(level));
            SrgModernVersions.world.setRandomTickSpeed(backend.server, level, 0);
        }
        return () -> previous.forEach((level, value) -> SrgModernVersions.world.setRandomTickSpeed(backend.server, level, value));
    }
    @Override public ItemCapture captureItems(String name){
        ServerLevel level = SrgModernVersions.player.playerWorld(player(name));
        List<ItemObservation> captured = new ArrayList<>();
        SrgModernBackend.ItemSpawnHook hook = (spawnLevel, entity) -> {
            if(spawnLevel!=level)return;
            ItemStack stack = entity.m_32055_();
            if(stack.m_41619_())return;
            captured.add(new ItemObservation(entity.m_20185_(), entity.m_20186_(), entity.m_20189_(),
                    SrgModernMaterials.name(stack.m_41720_()).replace("minecraft:", ""), stack.m_41613_()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new SrgModernTestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){SrgModernVersions.player.closeScreen(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(SrgModernVersions.player.playerWorld(player(name)));}
    @Override public void preparePlayer(String name, boolean survival){
        ServerPlayer p = player(name);
        SrgModernVersions.player.setGameMode(p, survival ? GameType.SURVIVAL : GameType.CREATIVE);
        p.m_150109_().m_6211_();
        state(name).setTool(new SrgModernItemConnector(SrgModernMaterials.item("iron_axe")));
        p.m_21153_(p.m_21233_());
        p.m_36324_().m_38705_(20);
        p.m_36324_().m_38717_(5.0f);
        state(name).setExhaustion(0.0f);
        SrgModernVersions.player.setFallDistance(p, 0.0);
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        GameType type = GameType.m_46402_(mode.name().toLowerCase(Locale.ROOT), GameType.SURVIVAL);
        SrgModernVersions.player.setGameMode(player(name), type);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).m_20260_(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = SrgModernMaterials.name(material);
        return SrgModernMaterials.items.containsKey(id) || SrgModernMaterials.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return SrgModernVersions.nbt.supportsExtendedReach();}
    @Override public boolean usesItemComponents(){return SrgModernVersions.nbt.usesComponents();}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack base = SrgModernMaterials.item(fixture.material);
        ItemStack item = SrgModernVersions.nbt.equipTestItem(backend.server, fixture, base);
        state(name).setTool(new SrgModernItemConnector(item));
    }
    @Override public void setCustomModelData(String name, Integer value){
        ItemStack current = ((SrgModernItemConnector)tool(name)).stack;
        state(name).setTool(new SrgModernItemConnector(SrgModernVersions.nbt.setCustomModelData(backend.server, current, value)));
    }
    @Override public Runnable preventItemPickup(String name){
        UUID id = SrgModernVersions.player.entityUuid(player(name));
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        SrgModernPlayerConnector p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Item target = SrgModernMaterials.itemType(material);
        ServerPlayer p = player(name);
        int count = 0;
        for(int i = 0; i<p.m_150109_().m_6643_(); i++){
            ItemStack s = p.m_150109_().m_8020_(i);
            if(!s.m_41619_() && s.m_41720_()==target)count += s.m_41613_();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = SrgModernMaterials.item(material);
        stack.m_41764_(count);
        state(name).setInventoryItem(slot, new SrgModernItemConnector(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        SrgModernVersions.player.setMayFly(player(name), true, true);
    }
    @Override public void showTestStatus(String name, String message){
        SrgModernVersions.player.sendMessage(player(name), "[TreeFeller test] "+message, false);
    }
    private final class TestWorld implements ITestWorld{
        final ServerLevel level;
        final SrgModernWorldConnector state;
        TestWorld(ServerLevel level){
            this.level = level;
            this.state = backend.world(level);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return SrgModernMaterials.blocks.containsKey(SrgModernMaterials.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            BlockState s = SrgModernMaterials.block(material);
            if(leafDistance>=0 && s.m_61138_(BlockStateProperties.f_61414_)){
                s = s.m_61124_(BlockStateProperties.f_61414_, Math.max(1, Math.min(7, leafDistance)));
            }
            if(axis!=null)s = ((SrgModernSnapshot)new SrgModernSnapshot(s).withAxis(axis)).state;
            SrgModernVersions.world.setBlockNoPhysics(level, new net.minecraft.core.BlockPos(x, y, z), s);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
            BlockState s = level.m_8055_(p);
            if(s.m_61138_(BlockStateProperties.f_61447_)){
                SrgModernVersions.world.setBlockNoPhysics(level, p, s.m_61124_(BlockStateProperties.f_61447_, persistent));
            }
        }
        @Override public String blockState(int x, int y, int z){return level.m_8055_(new net.minecraft.core.BlockPos(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return SrgModernMaterials.name(level.m_8055_(new net.minecraft.core.BlockPos(x, y, z))).equals(SrgModernMaterials.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Entity e : SrgModernVersions.world.allEntities(level)){
                if(!SrgModernVersions.player.isEntityRemoved(e) && e instanceof FallingBlockEntity){
                    FallingBlockEntity fb = (FallingBlockEntity)e;
                    Vec3 v = fb.m_20184_();
                    result.add(new FallingObservation(fb.m_20185_(), fb.m_20186_(), fb.m_20189_(), v.f_82479_, v.f_82480_, v.f_82481_,
                            SrgModernMaterials.name(fb.m_31980_()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : SrgModernVersions.world.allEntities(level)){
                if(!SrgModernVersions.player.isEntityRemoved(e) && e instanceof FallingBlockEntity)toRemove.add(e);
            }
            for(Entity e : toRemove){
                SrgModernFallingBlock handle = backend.falling.get(SrgModernVersions.player.entityUuid(e));
                if(handle!=null)handle.remove();
                else e.m_146870_();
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
            LivingEntity target = (LivingEntity)SrgModernVersions.player.spawnVillager(level, x, y, z);
            return new TestTarget(){
                @Override public float health(){return target.m_21223_();}
                @Override public void remove(){if(!SrgModernVersions.player.isEntityRemoved(target))target.m_146870_();}
            };
        }
        private boolean inside(Entity e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return e.m_20185_()>=minX && e.m_20186_()>=minY && e.m_20189_()>=minZ && e.m_20185_()<=maxX && e.m_20186_()<=maxY && e.m_20189_()<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Entity e : SrgModernVersions.world.allEntities(level)){
                if(!SrgModernVersions.player.isEntityRemoved(e) && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    SrgModernItemConnector item = new SrgModernItemConnector(((ItemEntity)e).m_32055_());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new SrgModernItemDefinition(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : SrgModernVersions.world.allEntities(level)){
                if(!SrgModernVersions.player.isEntityRemoved(e) && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ))toRemove.add(e);
            }
            for(Entity e : toRemove)e.m_146870_();
        }
        @Override public void loadChunk(int x, int z){level.m_6325_(x, z);}
        @Override public long fullTime(){return SrgModernVersions.world.getTimeOfDay(level);}
        @Override public void setFullTime(long ticks){SrgModernVersions.world.setTimeOfDay(level, ticks);}
        @Override public boolean daylightCycle(){return SrgModernVersions.world.getDaylightCycle(level);}
        @Override public void setDaylightCycle(boolean enabled){SrgModernVersions.world.setDaylightCycle(backend.server, level, enabled);}
        @Override public boolean mobSpawning(){return SrgModernVersions.world.getMobSpawning(level);}
        @Override public void setMobSpawning(boolean enabled){SrgModernVersions.world.setMobSpawning(backend.server, level, enabled);}
        @Override public String dimension(){return SrgModernVersions.registries.dimensionId(level);}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            SrgModernVersions.world.setBiome(level, x, y, z, SrgModernMaterials.name(biome));
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            int minY = state.minHeight();
            int maxY = state.maxHeight();
            for(Entity e : SrgModernVersions.world.allEntities(level)){
                if(!SrgModernVersions.player.isEntityRemoved(e) && e instanceof LivingEntity && !(e instanceof ServerPlayer) && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    toRemove.add(e);
                }
            }
            for(Entity e : toRemove)e.m_146870_();
        }
        @Override public void daylight(){
            setFullTime(6000L);
            SrgModernVersions.world.clearWeather(level);
        }
    }
}
