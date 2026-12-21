package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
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
import com.thizthizzydizzy.treefeller.core.test.OptionTestSuite;
import com.thizthizzydizzy.treefeller.core.test.TestFeature;
import com.thizthizzydizzy.treefeller.core.test.TestItem;
import com.thizthizzydizzy.treefeller.platform.forge.core.ForgePermissions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongPredicate;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.block.Block;
import net.minecraft.util.ChatComponentText;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
final class Forge18TestPlatform implements ITestPlatform{
    private final Forge18Backend backend;
    Forge18TestPlatform(Forge18Backend backend){this.backend = backend;}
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
    private EntityPlayerMP player(String name){
        for(Object obj : Forge18Backend.onlinePlayers(backend.server)){
            if(obj instanceof EntityPlayerMP && ((EntityPlayerMP)obj).func_70005_c_().equals(name))return (EntityPlayerMP)obj;
        }
        throw new IllegalArgumentException("Offline test player: "+name);
    }
    private Forge18PlayerConnector state(String name){return backend.player(player(name));}
    @Override public UUID playerId(String name){return player(name).func_110124_au();}
    @Override public Runnable operator(String name, boolean enabled){
        return permissions(name, Collections.singletonMap("*", enabled));
    }
    @Override public Runnable permissions(String name, Map<String, Boolean> values){
        return ForgePermissions.apply(player(name).func_110124_au(), values);
    }
    @Override public BreakCapture captureBreaks(String name, LongPredicate cancelled){
        List<Long> positions = new ArrayList<>();
        Forge18Backend.BreakHook hook = (world, p, x, y, z) -> {
            if(!p.func_70005_c_().equals(name))return true;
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
        WorldServer world = (WorldServer)player(name).field_70170_p;
        List<ItemObservation> captured = new ArrayList<>();
        Forge18Backend.ItemSpawnHook hook = (spawnWorld, entity) -> {
            if(spawnWorld!=world)return;
            ItemStack stack = entity.func_92059_d();
            if(stack==null || stack.field_77994_a<=0)return;
            captured.add(new ItemObservation(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v,
                    Forge18Materials.name(stack).replace("minecraft:", ""), stack.field_77994_a));
        };
        backend.itemSpawnHooks.add(hook);
        return new ItemCapture(){
            @Override public List<ItemObservation> items(){return new ArrayList<>(captured);}
            @Override public void close(){backend.itemSpawnHooks.remove(hook);}
        };
    }
    @Override public TestOutputRecorder recordOutput(String name){return new Forge18TestOutputRecorder(player(name));}
    @Override public List<String> controlEntries(String name){
        List<String> entries = new ArrayList<>();
        for(ControlSlot slot : controlSlots(name))entries.add(slot.title);
        return entries;
    }
    @Override public List<ControlSlot> controlSlots(String name){return backend.controls.slots(player(name));}
    @Override public OptionalInt controlWindowId(String name){return OptionalInt.of(player(name).field_71070_bA.field_75152_c);}
    @Override public void clickControl(String name, int slot){
        EntityPlayerMP player = player(name);
        player.field_71070_bA.func_75144_a(slot, 0, 0, player);
    }
    @Override public void submitControlText(String name, String text){backend.controls.submit(player(name), text);}
    @Override public void closeControl(String name){player(name).func_71053_j();}
    @Override public Runnable freezeRandomTicks(){
        GameRules rules = player(OptionTestSuite.PLAYER).field_70170_p.func_82736_K();
        String previous = rules.func_82767_a("randomTickSpeed");
        rules.func_82764_b("randomTickSpeed", "0");
        return () -> rules.func_82764_b("randomTickSpeed", previous);
    }
    @Override public ITestWorld world(String name){return new TestWorld((WorldServer)player(name).field_70170_p);}
    @Override public void preparePlayer(String name, boolean survival){
        EntityPlayerMP p = player(name);
        p.func_71033_a(WorldSettings.func_77161_a(survival ? 0 : 1));
        for(int i = 0; i<p.field_71071_by.func_70302_i_(); i++)p.field_71071_by.func_70299_a(i, null);
        state(name).setTool(new Forge18ItemConnector(Forge18Materials.item("iron_axe")));
        p.func_70606_j(p.func_110138_aP());
        state(name).setFoodLevel(20);
        state(name).setSaturationLevel(5.0f);
        state(name).setExhaustion(0.0f);
        p.field_70143_R = 0.0f;
    }
    @Override public void setPlayerGameMode(String name, PlayerGameMode mode){
        int id = mode==PlayerGameMode.CREATIVE ? 1 : mode==PlayerGameMode.ADVENTURE ? 2 : 0;
        player(name).func_71033_a(WorldSettings.func_77161_a(id));
    }
    @Override public void setPlayerSneaking(String name, boolean sneaking){player(name).func_70095_a(sneaking);}
    @Override public boolean supportsMaterial(String material){
        String id = Forge18Materials.qualify(material);
        return Forge18Materials.items.containsKey(id) || Forge18Materials.blocks.containsKey(id);
    }
    @Override public boolean supportsExtendedReach(){return false;}
    @Override public boolean usesItemComponents(){return false;}
    @Override public void equipItem(String name, String definition){
        TestItem fixture = new TestItem(definition);
        ItemStack stack = Forge18Materials.item(fixture.material);
        NBTTagCompound tag = stack.func_77978_p()==null ? new NBTTagCompound() : stack.func_77978_p();
        if(fixture.components.hasPath("custom_name")){
            NBTTagCompound display = tag.func_74775_l("display");
            display.func_74778_a("Name", fixture.components.getString("custom_name"));
            tag.func_74782_a("display", display);
        }
        if(fixture.components.hasPath("lore")){
            NBTTagCompound display = tag.func_74775_l("display");
            NBTTagList list = new NBTTagList();
            for(String line : fixture.components.getStringList("lore"))list.func_74742_a(new NBTTagString(line));
            display.func_74782_a("Lore", list);
            tag.func_74782_a("display", display);
        }
        if(fixture.components.hasPath("unbreakable"))tag.func_74757_a("Unbreakable", true);
        if(fixture.components.hasPath("damage"))stack.func_77964_b(fixture.components.getInt("damage"));
        if(fixture.components.hasPath("enchantments")){
            NBTTagList list = new NBTTagList();
            fixture.components.getConfig("enchantments").root().forEach((key, value) -> {
                int id = enchantmentId(key);
                if(id>=0){
                    NBTTagCompound entry = new NBTTagCompound();
                    entry.func_74777_a("id", (short)id);
                    entry.func_74777_a("lvl", ((Number)value.unwrapped()).shortValue());
                    list.func_74742_a(entry);
                }
            });
            tag.func_74782_a("ench", list);
        }
        if(fixture.components.hasPath("tooltip_display.hidden_components")){
            int flags = tag.func_74762_e("HideFlags");
            for(String comp : fixture.components.getStringList("tooltip_display.hidden_components")){
                if(comp.equals("minecraft:enchantments"))flags |= 1;
            }
            tag.func_74768_a("HideFlags", flags);
        }
        if(!tag.func_82582_d())stack.func_77982_d(tag);
        byte[] bytes = Forge18Nbt.item(stack);
        if(fixture.components.hasPath("can_break")){
            bytes = fixture.legacyCanDestroy(Forge18Nbt.INSTANCE, bytes,
                    id -> Block.field_149771_c.func_177774_c(Forge18Materials.block(id).block).toString());
            stack = Forge18Nbt.item(bytes);
        }
        if(fixture.customData!=null){
            NbtCompound serialized = NbtCompound.read(bytes);
            NbtCompound data = NbtCompound.read(Forge18Nbt.INSTANCE.parse(fixture.customData));
            bytes = serialized.withChild("tag", serialized.child("tag").merge(data)).bytes();
            stack = Forge18Nbt.item(bytes);
        }
        state(name).setTool(new Forge18ItemConnector(stack));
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
        UUID id = player(name).func_110124_au();
        backend.noPickupPlayers.add(id);
        return () -> backend.noPickupPlayers.remove(id);
    }
    @Override public void setToolCount(String name, int count){
        IItemConnector item = tool(name);
        item.setCount(count);
        state(name).setTool(item);
    }
    @Override public void setPlayerLevels(String name, int food, float health, float saturation){
        Forge18PlayerConnector p = state(name);
        p.setFoodLevel(food);
        p.setHealth(health);
        p.setSaturationLevel(saturation);
        p.setExhaustion(0f);
    }
    @Override public IItemConnector tool(String name){return state(name).getTool();}
    @Override public IPlayerConnector playerState(String name){return state(name);}
    @Override public int inventoryItemCount(String name, String material){
        Forge18Materials.ItemEntry target = Forge18Materials.itemEntry(material);
        EntityPlayerMP p = player(name);
        int count = 0;
        for(int i = 0; i<p.field_71071_by.func_70302_i_(); i++){
            ItemStack s = p.field_71071_by.func_70301_a(i);
            if(s!=null && s.func_77973_b()==target.item && (!target.matchMeta || s.func_77952_i()==target.meta)){
                count += s.field_77994_a;
            }
        }
        return count;
    }
    @Override public void setInventoryItem(String name, int slot, String material, int count){
        ItemStack stack = Forge18Materials.item(material);
        stack.field_77994_a = count;
        state(name).setInventoryItem(slot, new Forge18ItemConnector(stack));
    }
    @Override public void prepareCamera(String name){
        preparePlayer(name, false);
        EntityPlayerMP p = player(name);
        p.field_71075_bZ.field_75101_c = true;
        p.field_71075_bZ.field_75100_b = true;
        p.func_71016_p();
    }
    @Override public void showTestStatus(String name, String message){
        player(name).func_145747_a(new ChatComponentText("[TreeFeller test] "+message));
    }
    private final class TestWorld implements ITestWorld{
        final WorldServer world;
        final Forge18WorldConnector state;
        TestWorld(WorldServer world){
            this.world = world;
            this.state = backend.world(world);
        }
        @Override public IWorldConnector state(){return state;}
        @Override public int maxHeight(){return 256;}
        @Override public boolean supports(String material){return Forge18Materials.blocks.containsKey(Forge18Materials.qualify(material));}
        @Override public void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance){
            Forge18Materials.BlockEntry entry = Forge18Materials.block(material);
            int meta = entry.meta;
            if(axis!=null)meta = ((Forge18Snapshot)new Forge18Snapshot(entry.block, meta).withAxis(axis)).meta;
            net.minecraft.block.state.IBlockState target = entry.block.func_176203_a(meta);
            net.minecraft.util.BlockPos p = new net.minecraft.util.BlockPos(x, y, z);
            if(y>=0 && y<256){
                Chunk chunk = world.func_72964_e(x>>4, z>>4);
                ExtendedBlockStorage section = chunk.func_76587_i()[y>>4];
                if(section!=null){
                    int lx = x & 15, ly = y & 15, lz = z & 15;
                    net.minecraft.block.state.IBlockState prev = section.func_177485_a(lx, ly, lz);
                    if(prev.equals(target))return;
                    String id = Forge18Materials.qualify(material);
                    if(id.equals("minecraft:grass_block") || id.equals("minecraft:gravel") || id.equals("minecraft:sand") || id.equals("minecraft:red_sand") || id.equals("minecraft:anvil")){
                        section.func_177484_a(lx, ly, lz, target);
                        chunk.func_76630_e();
                        world.func_175689_h(p);
                        return;
                    }
                }
            }
            world.func_180501_a(p, target, 2);
        }
        @Override public void setPersistent(int x, int y, int z, boolean persistent){
            net.minecraft.util.BlockPos p = new net.minecraft.util.BlockPos(x, y, z);
            net.minecraft.block.state.IBlockState s = world.func_180495_p(p);
            int m = s.func_177230_c().func_176201_c(s);
            world.func_180501_a(p, s.func_177230_c().func_176203_a(persistent ? (m | 4) : (m & ~4)), 2);
        }
        @Override public String blockState(int x, int y, int z){
            if(y<0 || y>=256)return "minecraft:air:0";
            Chunk chunk = world.func_72964_e(x>>4, z>>4);
            ExtendedBlockStorage section = chunk.func_76587_i()[y>>4];
            if(section==null)return "minecraft:air:0";
            net.minecraft.block.state.IBlockState s = section.func_177485_a(x & 15, y & 15, z & 15);
            Block block = s.func_177230_c();
            if(block==Forge18Materials.airBlock)return "minecraft:air:0";
            int meta = block.func_176201_c(s);
            String name = Forge18Materials.name(block, meta);
            if(Forge18Materials.isLog(block)){
                int orientation = meta & 12;
                String axis = orientation==4 ? "x" : orientation==8 ? "z" : orientation==12 ? "none" : "y";
                return name+"[axis="+axis+"]";
            }
            return name+":"+meta;
        }
        @Override public boolean isMaterial(int x, int y, int z, String material){
            net.minecraft.block.state.IBlockState s = world.func_180495_p(new net.minecraft.util.BlockPos(x, y, z));
            return Forge18Materials.name(s.func_177230_c(), s.func_177230_c().func_176201_c(s)).equals(Forge18Materials.qualify(material));
        }
        @Override public List<FallingObservation> fallingBlocks(){
            List<FallingObservation> result = new ArrayList<>();
            for(Object obj : new ArrayList<>(world.field_72996_f)){
                if(obj instanceof Forge18FallingBlock.TreeFellerFallingBlock){
                    Forge18FallingBlock.TreeFellerFallingBlock fb = (Forge18FallingBlock.TreeFellerFallingBlock)obj;
                    if(!fb.field_70128_L){
                        result.add(new FallingObservation(fb.field_70165_t, fb.field_70163_u, fb.field_70161_v, fb.field_70159_w, fb.field_70181_x, fb.field_70179_y,
                                Forge18Materials.name(fb.customBlock, fb.customMeta).replace("minecraft:", "")));
                    }
                }
            }
            return result;
        }
        @Override public void removeFallingBlocks(){
            for(Object obj : new ArrayList<>(world.field_72996_f)){
                if(obj instanceof EntityFallingBlock){
                    EntityFallingBlock fb = (EntityFallingBlock)obj;
                    Forge18FallingBlock handle = backend.falling.get(fb.func_110124_au());
                    if(handle!=null)handle.remove();
                    else fb.func_70106_y();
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
            world.func_72964_e(((int)Math.floor(x))>>4, ((int)Math.floor(z))>>4);
            EntityVillager target = new EntityVillager(world);
            target.func_70107_b(x, y, z);
            target.func_70606_j(20.0f);
            if(!world.func_72838_d(target))throw new IllegalStateException("Failed to spawn test target at "+x+","+y+","+z);
            return new TestTarget(){
                @Override public float health(){return target.func_110143_aJ();}
                @Override public void remove(){target.func_70106_y();}
            };
        }
        private boolean inside(Entity e, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return e.field_70165_t>=minX && e.field_70163_u>=minY && e.field_70161_v>=minZ && e.field_70165_t<=maxX && e.field_70163_u<=maxY && e.field_70161_v<=maxZ;
        }
        @Override public int droppedItemCount(IItemDefinition definition, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            int count = 0;
            for(Object obj : new ArrayList<>(world.field_72996_f)){
                if(obj instanceof EntityItem && !((EntityItem)obj).field_70128_L && inside((Entity)obj, minX, minY, minZ, maxX, maxY, maxZ)){
                    Forge18ItemConnector item = new Forge18ItemConnector(((EntityItem)obj).func_92059_d());
                    if(item.matches(definition))count += item.getCount();
                }
            }
            return count;
        }
        @Override public int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            return droppedItemCount(new Forge18ItemDefinition(material), minX, minY, minZ, maxX, maxY, maxZ);
        }
        @Override public void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ){
            for(Object obj : new ArrayList<>(world.field_72996_f)){
                if(obj instanceof EntityItem && inside((Entity)obj, minX, minY, minZ, maxX, maxY, maxZ)){
                    ((EntityItem)obj).func_70106_y();
                }
            }
        }
        @Override public void loadChunk(int x, int z){world.func_72964_e(x, z);}
        @Override public long fullTime(){return world.func_72820_D();}
        @Override public void setFullTime(long ticks){world.func_72877_b(ticks);}
        @Override public boolean daylightCycle(){return world.func_82736_K().func_82766_b("doDaylightCycle");}
        @Override public void setDaylightCycle(boolean enabled){world.func_82736_K().func_82764_b("doDaylightCycle", String.valueOf(enabled));}
        @Override public boolean mobSpawning(){return world.func_82736_K().func_82766_b("doMobSpawning");}
        @Override public void setMobSpawning(boolean enabled){world.func_82736_K().func_82764_b("doMobSpawning", String.valueOf(enabled));}
        @Override public String dimension(){return state.getDimension();}
        @Override public String biome(int x, int y, int z){return state.getBiome(BlockPos.toPos(x, y, z));}
        @Override public void setBiome(int x, int y, int z, String biome){
            String target = Forge18Materials.qualify(biome);
            BiomeGenBase resolved = null;
            for(BiomeGenBase b : BiomeGenBase.func_150565_n()){
                if(b!=null && Forge18Materials.biomeId(b).equals(target)){
                    resolved = b;
                    break;
                }
            }
            if(resolved==null)throw new IllegalArgumentException("Unknown biome: "+biome);
            Chunk chunk = world.func_72964_e(x>>4, z>>4);
            byte[] array = chunk.func_76605_m();
            array[((z & 15)<<4) | (x & 15)] = (byte)(resolved.field_76756_M & 0xFF);
            chunk.func_76616_a(array);
            chunk.func_76630_e();
        }
        @Override public void removeMobs(int minX, int minZ, int maxX, int maxZ){
            for(Object obj : new ArrayList<>(world.field_72996_f)){
                if(obj instanceof EntityLivingBase && !(obj instanceof EntityPlayerMP) && inside((Entity)obj, minX, 0, minZ, maxX, 256, maxZ)){
                    ((Entity)obj).func_70106_y();
                }
            }
        }
        @Override public void daylight(){
            setFullTime(6000L);
            world.func_72912_H().func_76084_b(false);
            world.func_72912_H().func_76069_a(false);
            world.func_72912_H().func_76080_g(0);
            world.func_72912_H().func_76090_f(0);
        }
    }
}
