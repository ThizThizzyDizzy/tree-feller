package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.nbt.NbtCompound;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.api.entity.living.Living;
import org.spongepowered.api.event.item.inventory.ChangeInventoryEvent;
import org.spongepowered.api.item.inventory.Inventory;
import org.spongepowered.api.registry.RegistryTypes;
import org.spongepowered.api.util.Ticks;
import org.spongepowered.api.world.weather.WeatherTypes;
import org.spongepowered.api.world.gamerule.GameRule;
import org.spongepowered.math.vector.Vector3i;
import org.spongepowered.math.vector.Vector3d;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.data.Keys;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.EntityTypes;
import org.spongepowered.api.entity.Item;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.api.entity.living.player.gamemode.GameModes;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.Order;
import org.spongepowered.api.event.block.ChangeBlockEvent;
import org.spongepowered.api.event.entity.SpawnEntityEvent;
import org.spongepowered.api.item.enchantment.Enchantment;
import org.spongepowered.api.item.enchantment.EnchantmentType;
import org.spongepowered.api.item.inventory.ItemStack;
import org.spongepowered.api.service.permission.SubjectData;
import net.kyori.adventure.text.Component;
import org.spongepowered.api.util.Tristate;
import org.spongepowered.api.world.BlockChangeFlags;
import org.spongepowered.api.world.server.ServerWorld;

/** Native integration hooks. The existing Core sequences own setup and assertions. */
public final class SpongeTestPlatform implements ITestPlatform{
    @Override public boolean supports(TestFeature feature){
        switch(feature){
            case BUKKIT_INTEGRATION:case BUKKIT_PERSISTENT_BLOCK_TAGS:return false;
            default:return true;
        }
    }
    private final TreeFellerSponge plugin;
    SpongeTestPlatform(TreeFellerSponge plugin){this.plugin=plugin;}
    private ServerPlayer player(String name){return Sponge.server().player(name).orElseThrow(() -> new IllegalArgumentException("Offline test player: "+name));}
    private SpongePlayerConnector state(String name){return plugin.player(player(name));}
    @Override public UUID playerId(String name){return player(name).uniqueId();}
    @Override public Runnable operator(String name,boolean enabled){return permissions(name,Collections.singletonMap("*",enabled));}
    @Override public Runnable permissions(String name,Map<String,Boolean> values){
        SubjectData data=player(name).transientSubjectData();Map<String,Tristate> previous=new LinkedHashMap<>();
        values.forEach((key,value) -> {previous.put(key,data.permissions(Collections.emptySet()).containsKey(key)?Tristate.fromBoolean(data.permissions(Collections.emptySet()).get(key)):Tristate.UNDEFINED);data.setPermission(Collections.emptySet(),key,Tristate.fromBoolean(value));});
        return () -> previous.forEach((key,value) -> data.setPermission(Collections.emptySet(),key,value));
    }
    @Override public BreakCapture captureBreaks(String name,LongPredicate cancelled){
        List<Long> positions=new ArrayList<>();
        EventListener<ChangeBlockEvent.All> listener=event -> {if(!event.cause().first(ServerPlayer.class).map(p -> p.name().equals(name)).orElse(false))return;
            event.transactions().forEach(t -> {Vector3i p=t.original().position();long pos=BlockPos.toPos(p.x(),p.y(),p.z());positions.add(pos);if(cancelled.test(pos))t.setValid(false);});};
        SpongeListeners.register(ChangeBlockEvent.All.class,Order.EARLY,listener);
        return new BreakCapture(){public List<Long> positions(){return new ArrayList<>(positions);}public void close(){Sponge.eventManager().unregisterListeners(listener);}};
    }
    @Override public Runnable freezeRandomTicks(){
        Map<ServerWorld,Integer> previous=new LinkedHashMap<>();GameRule<Integer> rule=SpongeVersions.randomTickRule();
        for(ServerWorld world:Sponge.server().worldManager().worlds()){
            previous.put(world,world.properties().gameRule(rule));world.properties().setGameRule(rule,0);
        }
        return () -> previous.forEach((world,value) -> world.properties().setGameRule(rule,value));
    }
    @Override public ItemCapture captureItems(String name){
        Map<UUID,ItemObservation> candidates=new LinkedHashMap<>();
        Map<UUID,SpawnEntityEvent> latest=new LinkedHashMap<>();
        ServerWorld world=player(name).world();
        EventListener<SpawnEntityEvent> listener=event -> {
            for(Entity entity:event.entities())if(entity instanceof Item&&entity.world()==world){
                Vector3d p=entity.serverLocation().position();ItemStack stack=SpongeVersions.inventory.mutable(entity.get(Keys.ITEM_STACK_SNAPSHOT).get());
                latest.put(entity.uniqueId(),event);
                candidates.putIfAbsent(entity.uniqueId(),new ItemObservation(p.x(),p.y(),p.z(),SpongeMaterials.name(stack.type()).replace("minecraft:",""),stack.quantity()));
            }
        };
        SpongeListeners.register(SpawnEntityEvent.class,Order.FIRST,listener);
        return new ItemCapture(){
            public List<ItemObservation> items(){
                // Observe before filters, then count only entities retained by the final transaction.
                // The later transaction event supersedes preliminary spawns, even after item merges.
                List<ItemObservation> result=new ArrayList<>();
                candidates.forEach((id,item) -> {
                    SpawnEntityEvent event=latest.get(id);
                    if(!event.isCancelled()&&event.entities().stream().anyMatch(entity -> entity.uniqueId().equals(id)))result.add(item);
                });
                return result;
            }
            public void close(){Sponge.eventManager().unregisterListeners(listener);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new SpongeTestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){return plugin.controls.entries(player(name));}
    @Override public List<ControlSlot> controlSlots(String name){
        List<ControlSlot> slots = new ArrayList<>();
        org.spongepowered.api.item.inventory.type.ViewableInventory inv = plugin.controls.inventory(player(name));
        if(inv==null)return slots;
        int i = 0;
        for(org.spongepowered.api.item.inventory.Slot slot : inv.slots()){
            ItemStack item = slot.peek();
            if(item.isEmpty()){
                slots.add(new ControlSlot(i++, "", 0, "", Collections.emptyList()));
                continue;
            }
            String title = item.get(Keys.CUSTOM_NAME).map(net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()::serialize).orElse("");
            List<String> lore = new ArrayList<>();
            item.get(Keys.LORE).ifPresent(lines -> lines.forEach(line -> lore.add(net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(line))));
            slots.add(new ControlSlot(i++, SpongeMaterials.name(item.type()).replace("minecraft:", ""), item.quantity(), title, lore));
        }
        return slots;
    }
    @Override public void clickControl(String name,int slot){plugin.controls.click(player(name),slot);}
    @Override public void submitControlText(String name,String text){plugin.controls.submit(player(name),text);}
    @Override public void closeControl(String name){SpongeNativeInventory.close(player(name));}
    @Override public ITestWorld world(String name){return new TestWorld(player(name).world());}
    @Override public void preparePlayer(String name,boolean survival){ServerPlayer p=player(name);p.offer(Keys.GAME_MODE,survival?GameModes.SURVIVAL.get():GameModes.CREATIVE.get());p.inventory().clear();state(name).setTool(new SpongeItemConnector(SpongeMaterials.item("iron_axe")));p.offer(Keys.HEALTH,p.get(Keys.MAX_HEALTH).get());p.offer(Keys.FOOD_LEVEL,20);p.offer(Keys.FALL_DISTANCE,0d);}
    @Override public void setPlayerGameMode(String name,PlayerGameMode mode){player(name).offer(Keys.GAME_MODE,RegistryTypes.GAME_MODE.get().value(ResourceKey.sponge(mode.name().toLowerCase(Locale.ROOT))));}
    @Override public void setPlayerSneaking(String name,boolean sneaking){player(name).offer(Keys.IS_SNEAKING,sneaking);}
    @Override public boolean supportsMaterial(String material){return SpongeMaterials.items.containsKey(SpongeMaterials.name(material))||SpongeMaterials.blocks.containsKey(SpongeMaterials.name(material));}
    @Override public boolean supportsExtendedReach(){return SpongeVersions.components;}
    @Override public boolean usesItemComponents(){return SpongeVersions.components;}
    @Override public void equipItem(String name,String definition){
        TestItem fixture=new TestItem(definition);ItemStack item=SpongeMaterials.item(fixture.material);
        if(fixture.components.hasPath("attribute_modifiers"))item=SpongeNbt.reachItem(item,fixture);
        if(fixture.components.hasPath("custom_name"))item.offer(Keys.CUSTOM_NAME,Component.text(fixture.components.getString("custom_name")));
        if(fixture.components.hasPath("lore")){List<Component> lore=new ArrayList<>();fixture.components.getStringList("lore").forEach(line -> lore.add(Component.text(line)));item.offer(Keys.LORE,lore);}
        if(fixture.components.hasPath("unbreakable"))item.offer(Keys.IS_UNBREAKABLE,true);
        if(fixture.components.hasPath("damage"))new SpongeItemConnector(item).setDamage(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){List<Enchantment> enchantments=new ArrayList<>();fixture.components.getConfig("enchantments").root().forEach((key,value) -> enchantments.add(Enchantment.of((EnchantmentType)RegistryTypes.ENCHANTMENT_TYPE.get().value(ResourceKey.resolve(SpongeMaterials.name(key))),((Number)value.unwrapped()).intValue())));item.offer(Keys.APPLIED_ENCHANTMENTS,enchantments);}
        if(fixture.components.hasPath("tooltip_display.hidden_components"))for(String component:fixture.components.getStringList("tooltip_display.hidden_components")){
            if(!component.equals("minecraft:enchantments"))throw new IllegalArgumentException("Unknown fixture tooltip component: "+component);
            item.offer(Keys.HIDE_ENCHANTMENTS,true);
        }
        if(fixture.components.hasPath("can_break"))item=SpongeNbt.item(item,fixture.canBreak(SpongeNbt.INSTANCE,SpongeNbt.item(item),SpongeVersions.components,SpongeVersions.flatItemModifiers));
        if(fixture.customData!=null){
            NbtCompound serialized=NbtCompound.read(SpongeNbt.item(item));
            NbtCompound data=NbtCompound.read(SpongeNbt.INSTANCE.parse(fixture.customData));
            String key=SpongeNbt.itemDataKey();
            if(SpongeVersions.components)data=NbtCompound.read(SpongeNbt.INSTANCE.parse("{}")).withChild("minecraft:custom_data",data);
            item=SpongeNbt.item(item,serialized.withChild(key,serialized.child(key).merge(data)).bytes());
        }
        state(name).setTool(new SpongeItemConnector(item));
    }
    @Override public void setCustomModelData(String name,Integer value){ItemStack item=((SpongeItemConnector)tool(name)).stack;state(name).setTool(new SpongeItemConnector(SpongeNbt.customModelData(item,value)));}
    @Override public Runnable preventItemPickup(String name){
        EventListener<ChangeInventoryEvent.Pickup> listener=event -> {if(event.cause().contains(player(name)))event.setCancelled(true);};
        SpongeListeners.register(ChangeInventoryEvent.Pickup.class,listener);
        return () -> Sponge.eventManager().unregisterListeners(listener);
    }
    @Override public void setToolCount(String name,int count){IItemConnector item=tool(name);item.setCount(count);state(name).setTool(item);}
    @Override public void setPlayerLevels(String name,int food,float health,float saturation){SpongePlayerConnector p=state(name);p.setFoodLevel(food);p.setHealth(health);p.setSaturationLevel(saturation);p.setExhaustion(0);}
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name,String material){int count=0;for(Inventory slot:player(name).inventory().slots()){ItemStack item=slot.peek();if(item.type().equals(SpongeMaterials.item(material).type()))count+=item.quantity();}return count;}
    @Override public void setInventoryItem(String name,int slot,String material,int count){ItemStack item=SpongeMaterials.item(material);item.setQuantity(count);state(name).setInventoryItem(slot,new SpongeItemConnector(item));}
    @Override public void prepareCamera(String name){preparePlayer(name,false);player(name).offer(Keys.CAN_FLY,true);player(name).offer(Keys.IS_FLYING,true);}
    @Override public void showTestStatus(String name,String message){player(name).sendMessage(Component.text("[TreeFeller test] "+message));}
    private final class TestWorld implements ITestWorld{
        final ServerWorld world;final SpongeWorldConnector state;
        TestWorld(ServerWorld world){this.world=world;state=plugin.world(world);}
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return state.maxHeight();}
        @Override public boolean supports(String material){return SpongeMaterials.blocks.containsKey(SpongeMaterials.name(material));}
        @Override public void setBlock(int x,int y,int z,String material,BlockAxis axis,int leafDistance){BlockState block=SpongeMaterials.block(material);if(leafDistance>=0)block=block.with(Keys.DECAY_DISTANCE,leafDistance).orElse(block);if(axis!=null)block=((SpongeSnapshot)new SpongeSnapshot(block).withAxis(axis)).state;world.setBlock(x,y,z,block,BlockChangeFlags.NONE.withNotifyClients(true));}
        @Override public void setPersistent(int x,int y,int z,boolean persistent){world.setBlock(x,y,z,world.block(x,y,z).with(Keys.IS_PERSISTENT,persistent).orElse(world.block(x,y,z)),BlockChangeFlags.NONE.withNotifyClients(true));}
        @Override public String blockState(int x,int y,int z){return world.block(x,y,z).toString();}
        @Override public boolean isMaterial(int x,int y,int z,String material){return SpongeMaterials.name(world.block(x,y,z)).equals(SpongeMaterials.name(material));}
        @Override public List<FallingObservation> fallingBlocks(){List<FallingObservation> result=new ArrayList<>();for(Entity e:world.entities())if(!e.isRemoved()&&e.type()==EntityTypes.FALLING_BLOCK.get()){Vector3d p=e.serverLocation().position(),v=e.get(Keys.VELOCITY).get();result.add(new FallingObservation(p.x(),p.y(),p.z(),v.x(),v.y(),v.z(),SpongeMaterials.name(e.get(Keys.BLOCK_STATE).get()).replace("minecraft:","")));}return result;}
        @Override public void removeFallingBlocks(){for(Entity e:world.entities())if(!e.isRemoved()&&e.type()==EntityTypes.FALLING_BLOCK.get()){SpongeFallingBlock handle=plugin.falling.get(e.uniqueId());if(handle==null)e.remove();else handle.remove();}}
        @Override public int fireCount(int minX,int minY,int minZ,int maxX,int maxY,int maxZ){int count=0;for(int x=minX;x<=maxX;x++)for(int y=minY;y<=maxY;y++)for(int z=minZ;z<=maxZ;z++)if(isMaterial(x,y,z,"fire"))count++;return count;}
        @Override public TestTarget spawnTarget(double x,double y,double z){Entity target=world.createEntity(EntityTypes.VILLAGER.get(),new Vector3d(x,y,z));target.offer(Keys.IS_AI_ENABLED,false);target.offer(Keys.HEALTH,20d);world.spawnEntity(target);return new TestTarget(){public float health(){return target.get(Keys.HEALTH).orElse(0d).floatValue();}public void remove(){target.remove();}};}
        private boolean inside(Entity e,int a,int b,int c,int d,int f,int g){Vector3d p=e.serverLocation().position();return p.x()>=a&&p.y()>=b&&p.z()>=c&&p.x()<=d&&p.y()<=f&&p.z()<=g;}
        @Override public int droppedItemCount(IItemDefinition definition,int a,int b,int c,int d,int f,int g){int count=0;for(Entity e:world.entities())if(!e.isRemoved()&&e instanceof Item&&inside(e,a,b,c,d,f,g)){SpongeItemConnector item=new SpongeItemConnector(SpongeVersions.inventory.mutable(e.get(Keys.ITEM_STACK_SNAPSHOT).get()));if(item.matches(definition))count+=item.getCount();}return count;}
        @Override public int droppedItemCount(String material,int a,int b,int c,int d,int f,int g){return droppedItemCount(new SpongeItemDefinition(material),a,b,c,d,f,g);}
        @Override public void removeDroppedItems(int a,int b,int c,int d,int f,int g){for(Entity e:world.entities())if(!e.isRemoved()&&e instanceof Item&&inside(e,a,b,c,d,f,g))e.remove();}
        @Override public void loadChunk(int x,int z){world.loadChunk(x,0,z,true);}
        @Override public long fullTime(){return SpongeVersions.time.time(world);}
        @Override public void setFullTime(long ticks){SpongeVersions.time.time(world,ticks);}
        private boolean rule(String name){return world.properties().gameRule(SpongeVersions.gameRule(!name.equals("doDaylightCycle")));}
        private void rule(String name,boolean value){world.properties().setGameRule(SpongeVersions.gameRule(!name.equals("doDaylightCycle")),value);}
        @Override public boolean daylightCycle(){return SpongeVersions.time.cycling(world);}
        @Override public void setDaylightCycle(boolean enabled){SpongeVersions.time.cycling(world,enabled);}
        @Override public boolean mobSpawning(){return rule("doMobSpawning");}
        @Override public void setMobSpawning(boolean enabled){rule("doMobSpawning",enabled);}
        @Override public String dimension(){return world.key().formatted();}
        @Override public String biome(int x,int y,int z){return Identifiers.resolve(IdentifierType.BIOME,SpongeVersions.biomes.name(world,x,y,z));}
        @Override public void setBiome(int x,int y,int z,String biome){SpongeVersions.biomes.setBiome(world,x,y,z,world.registry(SpongeVersions.BIOME).value(ResourceKey.resolve(SpongeMaterials.name(biome))));}
        @Override public void removeMobs(int minX,int minZ,int maxX,int maxZ){for(Entity e:world.entities())if(e instanceof Living&&!(e instanceof ServerPlayer)&&inside(e,minX,0,minZ,maxX,maxHeight(),maxZ))e.remove();}
        @Override public void daylight(){setFullTime(6000);world.setWeather(WeatherTypes.CLEAR.get(),Ticks.of(12000));}
    }
}
