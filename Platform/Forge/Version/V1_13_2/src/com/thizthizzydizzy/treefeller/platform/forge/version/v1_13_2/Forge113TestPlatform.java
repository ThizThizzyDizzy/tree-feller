package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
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
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.GameType;
import net.minecraft.block.state.IBlockState;
final class Forge113TestPlatform implements ITestPlatform{
    private final Forge113Backend backend;
    Forge113TestPlatform(Forge113Backend backend){this.backend = backend;}
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:
            case CUSTOM_MODEL_DATA:
            case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private EntityPlayerMP player(String name){
        EntityPlayerMP player = backend.server.func_184103_al().func_152612_a(name);
        if(player==null)throw new IllegalArgumentException("Offline test player: "+name);
        return player;
    }
    private Forge113PlayerConnector state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return Forge113Ops.entityUuid(player(name));}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return ForgePermissions.apply(Forge113Ops.entityUuid(player(name)), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        Forge113Backend.BreakHook hook = (level, p, pos) -> {
            if(!p.func_145748_c_().getString().equals(name))return true;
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
        Map<WorldServer, Integer> previous = new LinkedHashMap<>();
        for(WorldServer level : backend.server.func_212370_w()){
            previous.put(level, Forge113Ops.getRandomTickSpeed(level));
            Forge113Ops.setRandomTickSpeed(backend.server, level, 0);
        }
        return () -> previous.forEach((level, value) -> Forge113Ops.setRandomTickSpeed(backend.server, level, value));
    }
    @Override public ItemCapture captureItems(String name){
        WorldServer level = Forge113Ops.playerWorld(player(name));
        List<ItemObservation> captured = new ArrayList<>();
        Forge113Backend.ItemSpawnHook hook = (spawnLevel, entity) -> {
            if(spawnLevel!=level)return;
            ItemStack stack = entity.func_92059_d();
            if(stack.func_190926_b())return;
            captured.add(new ItemObservation(Forge113Ops.entityX(entity), Forge113Ops.entityY(entity), Forge113Ops.entityZ(entity),
                    Forge113Materials.name(stack.func_77973_b()).replace("minecraft:", ""), stack.func_190916_E()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new Forge113TestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){Forge113Ops.closeScreen(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(Forge113Ops.playerWorld(player(name)));}
    @Override public void preparePlayer(String name, boolean survival){
        EntityPlayerMP p = player(name);
        Forge113Ops.setGameMode(p, survival ? GameType.SURVIVAL : GameType.CREATIVE);
        p.field_71071_by.func_174888_l();
        state(name).setTool(new Forge113ItemConnector(Forge113Materials.item("iron_axe")));
        p.func_70606_j(p.func_110138_aP());
        p.func_71024_bL().func_75114_a(20);
        Forge113Ops.setSaturation(p, 5.0f);
        state(name).setExhaustion(0.0f);
        Forge113Ops.setFallDistance(p, 0.0);
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        GameType type = GameType.valueOf(mode.name());
        Forge113Ops.setGameMode(player(name), type);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){Forge113Ops.setSneaking(player(name), sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = Forge113Materials.name(material);
        return Forge113Materials.items.containsKey(id) || Forge113Materials.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return Forge113Nbt.INSTANCE.supportsExtendedReach();}
    @Override public boolean usesItemComponents(){return Forge113Nbt.INSTANCE.usesComponents();}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack base = Forge113Materials.item(fixture.material);
        ItemStack item = Forge113Nbt.INSTANCE.equipTestItem(backend.server, fixture, base);
        state(name).setTool(new Forge113ItemConnector(item));
    }
    @Override public void setCustomModelData(String name, Integer value){
        ItemStack current = ((Forge113ItemConnector)tool(name)).stack;
        state(name).setTool(new Forge113ItemConnector(Forge113Nbt.INSTANCE.setCustomModelData(backend.server, current, value)));
    }
    @Override public Runnable preventItemPickup(String name){
        UUID id = Forge113Ops.entityUuid(player(name));
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        Forge113PlayerConnector p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Item target = Forge113Materials.itemType(material);
        EntityPlayerMP p = player(name);
        int count = 0;
        for(int i = 0; i<p.field_71071_by.func_70302_i_(); i++){
            ItemStack s = p.field_71071_by.func_70301_a(i);
            if(!s.func_190926_b() && s.func_77973_b()==target)count += s.func_190916_E();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = Forge113Materials.item(material);
        stack.func_190920_e(count);
        state(name).setInventoryItem(slot, new Forge113ItemConnector(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        Forge113Ops.setMayFly(player(name), true, true);
    }
    @Override public void showTestStatus(String name, String message){
        Forge113Ops.sendMessage(player(name), "[TreeFeller test] "+message, false);
    }
    private final class TestWorld implements ITestWorld{
        final WorldServer level;
        final Forge113WorldConnector state;
        TestWorld(WorldServer level){
            this.level = level;
            this.state = backend.world(level);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return Forge113Materials.blocks.containsKey(Forge113Materials.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            IBlockState s = Forge113Materials.block(material);
            if(leafDistance>=0 && Forge113Ops.hasProperty(s, "distance")){
                s = Forge113Ops.withIntProperty(s, "distance", Math.max(1, Math.min(7, leafDistance)));
            }
            if(axis!=null)s = ((Forge113Snapshot)new Forge113Snapshot(s).withAxis(axis)).state;
            Forge113Ops.setBlockNoPhysics(level, new net.minecraft.util.math.BlockPos(x, y, z), s);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
            IBlockState s = level.func_180495_p(p);
            if(Forge113Ops.hasProperty(s, "persistent")){
                Forge113Ops.setBlockNoPhysics(level, p, Forge113Ops.withBooleanProperty(s, "persistent", persistent));
            }
        }
        @Override public String blockState(int x, int y, int z){return level.func_180495_p(new net.minecraft.util.math.BlockPos(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return Forge113Materials.name(level.func_180495_p(new net.minecraft.util.math.BlockPos(x, y, z))).equals(Forge113Materials.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Entity e : Forge113Ops.allEntities(level)){
                if(!Forge113Ops.isEntityRemoved(e) && e instanceof EntityFallingBlock){
                    EntityFallingBlock fb = (EntityFallingBlock)e;
                    double[] v = Forge113Ops.getVelocity(fb);
                    result.add(new FallingObservation(Forge113Ops.entityX(fb), Forge113Ops.entityY(fb), Forge113Ops.entityZ(fb), v[0], v[1], v[2],
                            Forge113Materials.name(fb.func_195054_l()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : Forge113Ops.allEntities(level)){
                if(!Forge113Ops.isEntityRemoved(e) && e instanceof EntityFallingBlock)toRemove.add(e);
            }
            for(Entity e : toRemove){
                Forge113FallingBlock handle = backend.falling.get(Forge113Ops.entityUuid(e));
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
            EntityLivingBase target = (EntityLivingBase)Forge113Ops.spawnVillager(level, x, y, z);
            return new TestTarget(){
                @Override public float health(){return target.func_110143_aJ();}
                @Override public void remove(){if(!Forge113Ops.isEntityRemoved(target))target.func_70106_y();}
            };
        }
        private boolean inside(Entity e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return Forge113Ops.entityX(e)>=minX && Forge113Ops.entityY(e)>=minY && Forge113Ops.entityZ(e)>=minZ && Forge113Ops.entityX(e)<=maxX && Forge113Ops.entityY(e)<=maxY && Forge113Ops.entityZ(e)<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Entity e : Forge113Ops.allEntities(level)){
                if(!Forge113Ops.isEntityRemoved(e) && e instanceof EntityItem && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    Forge113ItemConnector item = new Forge113ItemConnector(((EntityItem)e).func_92059_d());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new Forge113ItemDefinition(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : Forge113Ops.allEntities(level)){
                if(!Forge113Ops.isEntityRemoved(e) && e instanceof EntityItem && inside(e, minX, minY, minZ, maxX, maxY, maxZ))toRemove.add(e);
            }
            for(Entity e : toRemove)e.func_70106_y();
        }
        @Override public void loadChunk(int x, int z){level.func_72964_e(x, z);}
        @Override public long fullTime(){return Forge113Ops.getTimeOfDay(level);}
        @Override public void setFullTime(long ticks){Forge113Ops.setTimeOfDay(level, ticks);}
        @Override public boolean daylightCycle(){return Forge113Ops.getDaylightCycle(level);}
        @Override public void setDaylightCycle(boolean enabled){Forge113Ops.setDaylightCycle(backend.server, level, enabled);}
        @Override public boolean mobSpawning(){return Forge113Ops.getMobSpawning(level);}
        @Override public void setMobSpawning(boolean enabled){Forge113Ops.setMobSpawning(backend.server, level, enabled);}
        @Override public String dimension(){return Forge113Ops.dimensionId(level);}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            Forge113Ops.setBiome(level, x, y, z, Forge113Materials.name(biome));
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            int minY = state.minHeight();
            int maxY = state.maxHeight();
            for(Entity e : Forge113Ops.allEntities(level)){
                if(!Forge113Ops.isEntityRemoved(e) && e instanceof EntityLivingBase && !(e instanceof EntityPlayerMP) && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    toRemove.add(e);
                }
            }
            for(Entity e : toRemove)e.func_70106_y();
        }
        @Override public void daylight(){
            setFullTime(6000L);
            Forge113Ops.clearWeather(level);
        }
    }
}
