package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockPos;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.fabric.core.FabricPermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongPredicate;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.ClockState;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Unit;
final class FabricTestPlatformV26 implements ITestPlatform{
    private final FabricBackendV26 backend;
    FabricTestPlatformV26(FabricBackendV26 backend){this.backend = backend;}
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
    private FabricPlayerConnectorV26 state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return player(name).getUUID();}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return FabricPermissions.apply(player(name).getUUID(), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        FabricBackendV26.BreakHook hook = (level, p, pos) -> {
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
            previous.put(level, level.getGameRules().get(GameRules.RANDOM_TICK_SPEED));
            level.getGameRules().set(GameRules.RANDOM_TICK_SPEED, 0, backend.server);
        }
        return () -> previous.forEach((level, value) -> level.getGameRules().set(GameRules.RANDOM_TICK_SPEED, value, backend.server));
    }
    @Override public ItemCapture captureItems(String name){
        ServerLevel level = player(name).level();
        List<ItemObservation> captured = new ArrayList<>();
        FabricBackendV26.ItemSpawnHook hook = (spawnLevel, entity) -> {
            if(spawnLevel!=level)return;
            ItemStack stack = entity.getItem();
            if(stack.isEmpty())return;
            captured.add(new ItemObservation(entity.getX(), entity.getY(), entity.getZ(),
                    FabricMaterialsV26.name(stack.getItem()).replace("minecraft:", ""), stack.getCount()));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new FabricTestOutputRecorderV26(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public void clickControl(String name, int slot){backend.controls.click(player(name), slot, Screen.Click.LEFT);}
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){player(name).closeContainer();}
    @Override public ITestWorld world(String name){return new TestWorld(player(name).level());}
    @Override public void preparePlayer(String name, boolean survival){
        ServerPlayer p = player(name);
        p.setGameMode(survival ? GameType.SURVIVAL : GameType.CREATIVE);
        p.getInventory().clearContent();
        state(name).setTool(new FabricItemConnectorV26(FabricMaterialsV26.item("iron_axe")));
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(5.0f);
        state(name).setExhaustion(0.0f);
        p.fallDistance = 0.0;
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        GameType type = GameType.byName(mode.name().toLowerCase(Locale.ROOT), GameType.SURVIVAL);
        player(name).setGameMode(type);
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).setShiftKeyDown(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = FabricMaterialsV26.name(material);
        return FabricMaterialsV26.items.containsKey(id) || FabricMaterialsV26.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return true;}
    @Override public boolean usesItemComponents(){return true;}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack item = FabricMaterialsV26.item(fixture.material);
        if(fixture.components.hasPath("attribute_modifiers"))item = FabricNbtV26.reachItem(item, fixture);
        if(fixture.components.hasPath("custom_name")){
            item.set(DataComponents.CUSTOM_NAME, Component.literal(fixture.components.getString("custom_name")));
        }
        if(fixture.components.hasPath("lore")){
            List<Component> lines = new ArrayList<>();
            for(String line : fixture.components.getStringList("lore"))lines.add(Component.literal(line));
            item.set(DataComponents.LORE, new ItemLore(lines));
        }
        if(fixture.components.hasPath("unbreakable"))item.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        if(fixture.components.hasPath("damage"))item.setDamageValue(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(item.getEnchantments());
            backend.server.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(registry -> {
                fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                    Identifier id = Identifier.parse(FabricMaterialsV26.name(key));
                    registry.get(ResourceKey.create(Registries.ENCHANTMENT, id)).ifPresent(holder ->
                            mutable.set(holder, ((Number)value.unwrapped()).intValue()));
                });
            });
            item.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            Set<DataComponentType<?>> hidden = new LinkedHashSet<>();
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))hidden.add(DataComponents.ENCHANTMENTS);
                else throw new IllegalArgumentException("Unknown fixture tooltip component: "+comp);
            }
            item.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(false, new ReferenceLinkedOpenHashSet<>(hidden)));
        }
        if(fixture.components.hasPath("can_break")){
            item = FabricNbtV26.item(item, fixture.canBreak(FabricNbtV26.INSTANCE, FabricNbtV26.item(item), true, true));
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(FabricNbtV26.item(item));
            NbtCompound data = NbtCompound.read(FabricNbtV26.INSTANCE.parse(fixture.customData));
            NbtCompound wrapped = FabricNbtV26.empty().withChild("minecraft:custom_data", data);
            item = FabricNbtV26.item(item, serialized.withChild("components", serialized.child("components").merge(wrapped)).bytes());
        }
        state(name).setTool(new FabricItemConnectorV26(item));
    }
    @Override public void setCustomModelData(String name, Integer value){
        ItemStack current = ((FabricItemConnectorV26)tool(name)).stack;
        state(name).setTool(new FabricItemConnectorV26(FabricNbtV26.customModelData(current, value)));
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
        FabricPlayerConnectorV26 p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Item target = FabricMaterialsV26.itemType(material);
        ServerPlayer p = player(name);
        int count = 0;
        for(int i = 0; i<p.getInventory().getContainerSize(); i++){
            ItemStack s = p.getInventory().getItem(i);
            if(!s.isEmpty() && s.getItem()==target)count += s.getCount();
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = FabricMaterialsV26.item(material);
        stack.setCount(count);
        state(name).setInventoryItem(slot, new FabricItemConnectorV26(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        ServerPlayer p = player(name);
        p.getAbilities().mayfly = true;
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
    }
    @Override public void showTestStatus(String name, String message){
        player(name).sendSystemMessage(Component.literal("[TreeFeller test] "+message), false);
    }
    private final class TestWorld implements ITestWorld{
        final ServerLevel level;
        final FabricWorldConnectorV26 state;
        TestWorld(ServerLevel level){
            this.level = level;
            this.state = backend.world(level);
        }
        private Holder<WorldClock> clock(){
            return level.dimensionType().defaultClock().orElseThrow(() -> new IllegalStateException("Dimension has no day clock"));
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return FabricMaterialsV26.blocks.containsKey(FabricMaterialsV26.name(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            BlockState s = FabricMaterialsV26.block(material);
            if(leafDistance>=0 && s.hasProperty(BlockStateProperties.DISTANCE)){
                s = s.setValue(BlockStateProperties.DISTANCE, Math.max(1, Math.min(7, leafDistance)));
            }
            if(axis!=null)s = ((FabricSnapshotV26)new FabricSnapshotV26(s).withAxis(axis)).state;
            level.setBlock(new net.minecraft.core.BlockPos(x, y, z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
            BlockState s = level.getBlockState(p);
            if(s.hasProperty(BlockStateProperties.PERSISTENT)){
                level.setBlock(p, s.setValue(BlockStateProperties.PERSISTENT, persistent), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
            }
        }
        @Override public String blockState(int x, int y, int z){return level.getBlockState(new net.minecraft.core.BlockPos(x, y, z)).toString();}
        @Override public boolean isMaterial(int x, int y, int z, String material){
            return FabricMaterialsV26.name(level.getBlockState(new net.minecraft.core.BlockPos(x, y, z))).equals(FabricMaterialsV26.name(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Entity e : level.getAllEntities()){
                if(!e.isRemoved() && e instanceof FallingBlockEntity){
                    FallingBlockEntity fb = (FallingBlockEntity)e;
                    Vec3 v = fb.getDeltaMovement();
                    result.add(new FallingObservation(fb.getX(), fb.getY(), fb.getZ(), v.x, v.y, v.z,
                            FabricMaterialsV26.name(fb.getBlockState()).replace("minecraft:", "")));
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : level.getAllEntities()){
                if(!e.isRemoved() && e instanceof FallingBlockEntity)toRemove.add(e);
            }
            for(Entity e : toRemove){
                FabricFallingBlockV26 handle = backend.falling.get(e.getUUID());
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
            @SuppressWarnings("unchecked")
            EntityType<Villager> villagerType = (EntityType<Villager>)BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:villager"));
            Villager target = new Villager(villagerType, level);
            target.setPos(x, y, z);
            target.setNoAi(true);
            target.setHealth(20.0f);
            level.addFreshEntity(target);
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
            for(Entity e : level.getAllEntities()){
                if(!e.isRemoved() && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ)){
                    FabricItemConnectorV26 item = new FabricItemConnectorV26(((ItemEntity)e).getItem());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new FabricItemDefinitionV26(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : level.getAllEntities()){
                if(!e.isRemoved() && e instanceof ItemEntity && inside(e, minX, minY, minZ, maxX, maxY, maxZ))toRemove.add(e);
            }
            for(Entity e : toRemove)e.discard();
        }
        @Override public void loadChunk(int x, int z){level.getChunk(x, z);}
        @Override public long fullTime(){return level.getDefaultClockTime();}
        @Override public void setFullTime(long ticks){level.clockManager().setTotalTicks(clock(), ticks);}
        @Override public boolean daylightCycle(){
            ClockState clockState = level.clockManager().packState().clocks().get(clock());
            return clockState==null || !clockState.paused();
        }
        @Override public void setDaylightCycle(boolean enabled){level.clockManager().setPaused(clock(), !enabled);}
        @Override public boolean mobSpawning(){return level.getGameRules().get(GameRules.SPAWN_MOBS);}
        @Override public void setMobSpawning(boolean enabled){level.getGameRules().set(GameRules.SPAWN_MOBS, enabled, backend.server);}
        @Override public String dimension(){return level.dimension().identifier().toString();}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            Holder<Biome> holder = level.registryAccess().lookupOrThrow(Registries.BIOME)
                    .getOrThrow(ResourceKey.create(Registries.BIOME, Identifier.parse(FabricMaterialsV26.name(biome))));
            int[] quart = new int[]{x>>2, y>>2, z>>2};
            new BiomeManager((bx, by, bz) -> {
                quart[0] = bx;
                quart[1] = by;
                quart[2] = bz;
                return holder;
            }, BiomeManager.obfuscateSeed(level.getSeed())).getBiome(new net.minecraft.core.BlockPos(x, y, z));
            int minQy = level.getMinY()>>2;
            int maxQy = (maxHeight()-1)>>2;
            quart[1] = Math.max(minQy, Math.min(maxQy, quart[1]));
            LevelChunk chunk = level.getChunk(quart[0]>>2, quart[2]>>2);
            int sectionIndex = level.getSectionIndex(quart[1]<<2);
            if(sectionIndex>=0 && sectionIndex<chunk.getSectionsCount()){
                LevelChunkSection section = chunk.getSection(sectionIndex);
                PalettedContainer<Holder<Biome>> container = (PalettedContainer<Holder<Biome>>)section.getBiomes();
                container.set(quart[0] & 3, quart[1] & 3, quart[2] & 3, holder);
                chunk.markUnsaved();
            }
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            List<Entity> toRemove = new ArrayList<>();
            for(Entity e : level.getAllEntities()){
                if(!e.isRemoved() && e instanceof LivingEntity && !(e instanceof ServerPlayer) && inside(e, minX, level.getMinY(), minZ, maxX, maxHeight(), maxZ)){
                    toRemove.add(e);
                }
            }
            for(Entity e : toRemove)e.discard();
        }
        @Override public void daylight(){
            setFullTime(6000L);
            level.resetWeatherCycle();
        }
    }
}
