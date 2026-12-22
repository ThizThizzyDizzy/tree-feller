package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.thizthizzydizzy.treefeller.core.control.Screen;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ExplosionObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.MessageObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.ParticleObservation;
import com.thizthizzydizzy.treefeller.core.test.ITestPlatform.SoundObservation;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.command.CommandSource;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketBlockChange;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraft.network.play.server.SPacketOpenWindow;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.FoodStats;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.IRegistry;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.ForgeHooks;
public final class Forge113Ops{
    public interface PacketSink{
        void message(MessageObservation msg);
        void particle(ParticleObservation particle);
        void sound(SoundObservation sound);
        void explosion(ExplosionObservation explosion);
    }
    private static final Field EXHAUSTION = field(FoodStats.class, "field_75126_c");
    private static final Field SATURATION = field(FoodStats.class, "field_75125_b");
    private static final Field CHANNEL = field(NetworkManager.class, "field_150746_k");
    private static final Field WINDOW_ID = field(EntityPlayerMP.class, "field_71139_cq");
    private static final Method NEXT_WINDOW_ID = method(EntityPlayerMP.class, "func_71117_bO");
    private static final Field BC_POS = field(SPacketBlockChange.class, "field_179828_a");
    private static final Field BC_STATE = field(SPacketBlockChange.class, "field_197686_b");
    private static final Field CHAT_COMP = field(SPacketChat.class, "field_148919_a");
    private static final Field TITLE_TYPE = field(SPacketTitle.class, "field_179812_a");
    private static final Field TITLE_COMP = field(SPacketTitle.class, "field_179810_b");
    private static final Field SOUND_EVENT = field(SPacketSoundEffect.class, "field_186979_a");
    private static final Field SOUND_CAT = field(SPacketSoundEffect.class, "field_186980_b");
    private static final Field SOUND_X = field(SPacketSoundEffect.class, "field_149217_b");
    private static final Field SOUND_Y = field(SPacketSoundEffect.class, "field_149218_c");
    private static final Field SOUND_Z = field(SPacketSoundEffect.class, "field_149215_d");
    private static final Field SOUND_VOL = field(SPacketSoundEffect.class, "field_149216_e");
    private static final Field SOUND_PITCH = field(SPacketSoundEffect.class, "field_149214_f");
    private static final Field PART_X = field(SPacketParticles.class, "field_149234_b");
    private static final Field PART_Y = field(SPacketParticles.class, "field_149235_c");
    private static final Field PART_Z = field(SPacketParticles.class, "field_149232_d");
    private static final Field PART_OX = field(SPacketParticles.class, "field_149233_e");
    private static final Field PART_OY = field(SPacketParticles.class, "field_149230_f");
    private static final Field PART_OZ = field(SPacketParticles.class, "field_149231_g");
    private static final Field PART_SPEED = field(SPacketParticles.class, "field_149237_h");
    private static final Field PART_COUNT = field(SPacketParticles.class, "field_149238_i");
    private static final Field PART_DATA = field(SPacketParticles.class, "field_197700_j");
    private static final Field DUST_R = field(RedstoneParticleData.class, "field_197566_c");
    private static final Field DUST_G = field(RedstoneParticleData.class, "field_197567_d");
    private static final Field DUST_B = field(RedstoneParticleData.class, "field_197568_e");
    private static final Field DUST_SIZE = field(RedstoneParticleData.class, "field_197569_f");
    private static final Field ITEM_PART_STACK = field(ItemParticleData.class, "field_197559_c");
    private static final Field BLOCK_PART_STATE = field(BlockParticleData.class, "field_197587_c");
    private static final Field EXP_X = field(SPacketExplosion.class, "field_149158_a");
    private static final Field EXP_Y = field(SPacketExplosion.class, "field_149156_b");
    private static final Field EXP_Z = field(SPacketExplosion.class, "field_149157_c");
    private static final Field EXP_BLOCKS = field(SPacketExplosion.class, "field_149155_e");
    private static Field field(Class<?> owner, String name){
        try{Field f = owner.getDeclaredField(name); f.setAccessible(true); return f;}
        catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}
    }
    private static Method method(Class<?> owner, String name){
        try{Method m = owner.getDeclaredMethod(name); m.setAccessible(true); return m;}
        catch(ReflectiveOperationException ex){throw new ExceptionInInitializerError(ex);}
    }
    private Forge113Ops(){}
    // Registries
    public static void collectBlocks(Map<String, Block> out){
        for(Object o : IRegistry.field_212618_g){Block b = (Block)o; ResourceLocation id = IRegistry.field_212618_g.func_177774_c(b); if(id!=null)out.put(id.toString(), b);}
    }
    public static void collectItems(Map<String, Item> out){
        for(Object o : IRegistry.field_212630_s){Item i = (Item)o; ResourceLocation id = IRegistry.field_212630_s.func_177774_c(i); if(id!=null)out.put(id.toString(), i);}
    }
    public static void collectParticles(Map<String, ParticleType<?>> out){
        for(Object o : IRegistry.field_212632_u){ParticleType<?> p = (ParticleType<?>)o; ResourceLocation id = IRegistry.field_212632_u.func_177774_c(p); if(id!=null)out.put(id.toString(), p);}
    }
    public static void collectSounds(Map<String, SoundEvent> out){
        for(Object o : IRegistry.field_212633_v){SoundEvent s = (SoundEvent)o; ResourceLocation id = IRegistry.field_212633_v.func_177774_c(s); if(id!=null)out.put(id.toString(), s);}
    }
    public static void collectEnchantments(MinecraftServer server, Map<String, Object> out){
        for(Object o : IRegistry.field_212628_q){Enchantment e = (Enchantment)o; ResourceLocation id = IRegistry.field_212628_q.func_177774_c(e); if(id!=null)out.put(id.toString(), e);}
    }
    public static void collectBiomes(MinecraftServer server, Map<String, Object> out){
        for(Object o : IRegistry.field_212624_m){Biome b = (Biome)o; ResourceLocation id = IRegistry.field_212624_m.func_177774_c(b); if(id!=null)out.put(id.toString(), b);}
    }
    public static String blockId(Block b){ResourceLocation id = IRegistry.field_212618_g.func_177774_c(b); return id==null ? "minecraft:air" : id.toString();}
    public static String itemId(Item i){ResourceLocation id = IRegistry.field_212630_s.func_177774_c(i); return id==null ? "minecraft:air" : id.toString();}
    public static String particleId(ParticleType<?> p){ResourceLocation id = IRegistry.field_212632_u.func_177774_c(p); return id==null ? "" : id.toString();}
    public static String soundId(SoundEvent s){ResourceLocation id = IRegistry.field_212633_v.func_177774_c(s); return id==null ? "" : id.toString();}
    public static EntityType<?> entityType(String id){return IRegistry.field_212629_r.func_212608_b(new ResourceLocation(id));}
    public static String dimensionId(WorldServer level){
        ResourceLocation id = DimensionType.func_212678_a(level.field_73011_w.func_186058_p());
        return id==null ? "minecraft:overworld" : id.toString();
    }
    public static SoundEvent soundOrCreate(String id){
        ResourceLocation key = new ResourceLocation(id);
        SoundEvent s = IRegistry.field_212633_v.func_212608_b(key);
        return s!=null ? s : new SoundEvent(key);
    }
    // World ops
    public static int minHeight(WorldServer level){return 0;}
    public static int maxHeight(WorldServer level){return 256;}
    public static WorldServer overworld(MinecraftServer server){return server.func_71218_a(DimensionType.OVERWORLD);}
    public static String getBiome(WorldServer level, BlockPos pos){
        ResourceLocation id = IRegistry.field_212624_m.func_177774_c(level.func_180494_b(pos));
        return id==null ? "minecraft:plains" : id.toString();
    }
    public static void setBiome(WorldServer level, int x, int y, int z, String biomeId){
        Biome biome = IRegistry.field_212624_m.func_212608_b(new ResourceLocation(biomeId));
        if(biome==null)throw new IllegalArgumentException("Unknown biome: "+biomeId);
        Chunk chunk = level.func_72964_e(x>>4, z>>4);
        Biome[] biomes = chunk.func_201590_e();
        biomes[((z & 15)<<4) | (x & 15)] = biome;
        chunk.func_76630_e();
    }
    public static IParticleData dustParticle(int r, int g, int b, float scale){return new RedstoneParticleData(r/255f, g/255f, b/255f, scale);}
    @SuppressWarnings("unchecked") public static IParticleData itemParticle(ParticleType<?> type, ItemStack stack){return new ItemParticleData((ParticleType<ItemParticleData>)type, stack);}
    @SuppressWarnings("unchecked") public static IParticleData blockParticle(ParticleType<?> type, IBlockState state){return new BlockParticleData((ParticleType<BlockParticleData>)type, state);}
    public static void sendParticles(WorldServer level, IParticleData effect, double x, double y, double z, int count, double dx, double dy, double dz, double speed){
        level.func_195598_a(effect, x, y, z, count, dx, dy, dz, speed);
    }
    public static void playSound(WorldServer level, double x, double y, double z, SoundEvent sound, float volume, float pitch){
        level.func_184148_a(null, x, y, z, sound, SoundCategory.BLOCKS, volume, pitch);
    }
    public static void createExplosion(WorldServer level, double x, double y, double z, float power, boolean fire){
        level.func_72885_a(null, x, y, z, power, fire, true);
    }
    public static List<Entity> allEntities(WorldServer level){return new ArrayList<>(level.field_72996_f);}
    public static List<ItemStack> getDrops(IBlockState state, WorldServer level, BlockPos pos, TileEntity be, EntityPlayerMP player, ItemStack tool){
        NonNullList<ItemStack> drops = NonNullList.func_191196_a();
        if(!state.func_185904_a().func_76229_l()
                && !(tool.func_150998_b(state) || ForgeHooks.canToolHarvestBlock(level, pos, tool)))return drops;
        boolean silk = Forge113Nbt.INSTANCE.enchantmentLevel(level.func_73046_m(), tool, "silk_touch")>0;
        if(silk && state.func_177230_c().canSilkHarvest(state, level, pos, player)){
            drops.add(new ItemStack(state.func_177230_c()));
            return drops;
        }
        int fortune = Forge113Nbt.INSTANCE.enchantmentLevel(level.func_73046_m(), tool, "fortune");
        state.func_177230_c().getDrops(state, drops, level, pos, fortune);
        return drops;
    }
    public static int getRandomTickSpeed(WorldServer level){return level.func_82736_K().func_180263_c("randomTickSpeed");}
    public static void setRandomTickSpeed(MinecraftServer server, WorldServer level, int value){level.func_82736_K().func_82764_b("randomTickSpeed", Integer.toString(value), server);}
    public static boolean getMobSpawning(WorldServer level){return level.func_82736_K().func_82766_b("doMobSpawning");}
    public static void setMobSpawning(MinecraftServer server, WorldServer level, boolean value){level.func_82736_K().func_82764_b("doMobSpawning", Boolean.toString(value), server);}
    public static boolean getDaylightCycle(WorldServer level){return level.func_82736_K().func_82766_b("doDaylightCycle");}
    public static void setDaylightCycle(MinecraftServer server, WorldServer level, boolean value){level.func_82736_K().func_82764_b("doDaylightCycle", Boolean.toString(value), server);}
    public static void clearWeather(WorldServer level){
        WorldInfo info = level.func_72912_H();
        info.func_76084_b(false); info.func_76080_g(0); info.func_76069_a(false); info.func_76090_f(0);
    }
    public static void setTimeOfDay(WorldServer level, long ticks){level.func_72877_b(ticks);}
    public static long getTimeOfDay(WorldServer level){return level.func_72820_D();}
    public static void setBlockNoPhysics(WorldServer level, BlockPos pos, IBlockState state){
        if(level.func_180495_p(pos)==state)return;
        if(state.func_177230_c() instanceof BlockFalling){
            IBlockState placeholder = Blocks.field_150348_b.func_176223_P();
            level.func_180501_a(pos, placeholder, 2 | 16);
            Chunk chunk = level.func_72964_e(pos.func_177958_n()>>4, pos.func_177952_p()>>4);
            int idx = pos.func_177956_o()>>4;
            ChunkSection[] sections = chunk.func_76587_i();
            if(idx>=0 && idx<sections.length && sections[idx]!=null){
                sections[idx].func_177484_a(pos.func_177958_n() & 15, pos.func_177956_o() & 15, pos.func_177952_p() & 15, state);
                chunk.func_177427_f(true);
                level.func_184138_a(pos, placeholder, state, 2);
                return;
            }
        }
        level.func_180501_a(pos, state, 2 | 16);
    }
    public static boolean isClientSide(WorldServer level){return level.field_72995_K;}
    public static boolean hasProperty(IBlockState state, String name){
        for(IProperty<?> p : state.func_206871_b().keySet())if(p.func_177701_a().equals(name))return true;
        return false;
    }
    public static IBlockState withBooleanProperty(IBlockState state, String name, boolean value){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty)return state.func_206870_a((BooleanProperty)p, value);
        }
        return state;
    }
    public static IBlockState withIntProperty(IBlockState state, String name, int value){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof IntegerProperty)return state.func_206870_a((IntegerProperty)p, value);
        }
        return state;
    }
    public static boolean getBooleanProperty(IBlockState state, String name, boolean fallback){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof BooleanProperty)return state.func_177229_b((BooleanProperty)p);
        }
        return fallback;
    }
    public static int getIntProperty(IBlockState state, String name, int fallback){
        for(IProperty<?> p : state.func_206871_b().keySet()){
            if(p.func_177701_a().equals(name) && p instanceof IntegerProperty)return state.func_177229_b((IntegerProperty)p);
        }
        return fallback;
    }
    public static IBlockState applyStateProperties(IBlockState state, String spec){
        for(String part : spec.split(",")){
            String[] pair = part.split("=", 2);
            if(pair.length!=2)continue;
            IProperty<?> property = state.func_177230_c().func_176194_O().func_185920_a(pair[0].trim());
            if(property==null)throw new IllegalArgumentException("Unknown block state property: "+pair[0].trim());
            state = applyProp(state, property, pair[1].trim());
        }
        return state;
    }
    private static <T extends Comparable<T>> IBlockState applyProp(IBlockState state, IProperty<T> property, String value){
        return property.func_185929_b(value)
                .map(v -> state.func_206870_a(property, v))
                .orElseThrow(() -> new IllegalArgumentException("Invalid value "+value+" for property "+property.func_177701_a()));
    }
    public static EnumFacing.Axis getAxis(IBlockState state){
        if(!state.func_206871_b().containsKey(BlockStateProperties.field_208148_A))return null;
        return state.func_177229_b(BlockStateProperties.field_208148_A);
    }
    public static IBlockState withAxis(IBlockState state, EnumFacing.Axis axis){
        if(axis==null||!state.func_206871_b().containsKey(BlockStateProperties.field_208148_A))return state;
        return state.func_206870_a(BlockStateProperties.field_208148_A, axis);
    }
    // Player ops
    public static void sendMessage(EntityPlayerMP player, String message, boolean actionBar){player.func_146105_b(new TextComponentString(message), actionBar);}
    public static GameType gameMode(EntityPlayerMP player){return player.field_71134_c.func_73081_b();}
    public static void setGameMode(EntityPlayerMP player, GameType mode){player.func_71033_a(mode);}
    public static double getFallDistance(Entity entity){return entity.field_70143_R;}
    public static void setFallDistance(Entity entity, double distance){entity.field_70143_R = (float)distance;}
    public static void damageEntity(WorldServer level, EntityLivingBase target, float damage){target.func_70097_a(DamageSource.field_76377_j, damage);}
    public static void damageFalling(WorldServer level, Entity source, EntityLivingBase target, float damage){target.func_70097_a(DamageSource.field_188407_q, damage);}
    public static void setExhaustion(EntityPlayerMP player, float exhaustion){
        try{EXHAUSTION.setFloat(player.func_71024_bL(), exhaustion);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static float getExhaustion(EntityPlayerMP player){
        try{return EXHAUSTION.getFloat(player.func_71024_bL());}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static void setSaturation(EntityPlayerMP player, float saturation){
        try{SATURATION.setFloat(player.func_71024_bL(), saturation);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static boolean isOperator(MinecraftServer server, EntityPlayerMP player){return server.func_184103_al().func_152596_g(player.func_146103_bH());}
    public static WorldServer playerWorld(EntityPlayerMP player){return player.func_71121_q();}
    public static void sendBlockChange(EntityPlayerMP player, BlockPos pos, IBlockState state){
        try{
            SPacketBlockChange packet = new SPacketBlockChange();
            BC_POS.set(packet, pos);
            BC_STATE.set(packet, state);
            player.field_71135_a.func_147359_a(packet);
        }catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static void openControlMenu(EntityPlayerMP player, Screen screen, InventoryBasic container, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
        try{
            if(player.field_71070_bA!=player.field_71069_bz)player.func_71053_j();
            NEXT_WINDOW_ID.invoke(player);
            int windowId = WINDOW_ID.getInt(player);
            player.field_71135_a.func_147359_a(new SPacketOpenWindow(windowId, "minecraft:container", new TextComponentString(screen.title), screen.size));
            ControlMenu menu = new ControlMenu(player.field_71071_by, container, player, screen, onClick, onClose);
            menu.field_75152_c = windowId;
            player.field_71070_bA = menu;
            menu.func_75132_a(player);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot open control menu", ex);}
    }
    public static void closeScreen(EntityPlayerMP player){player.func_71053_j();}
    public static Channel channel(EntityPlayerMP player){
        try{return (Channel)CHANNEL.get(player.field_71135_a.field_147371_a);}catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static void observePacket(Object value, PacketSink sink){
        try{
            if(value instanceof SPacketChat){
                SPacketChat p = (SPacketChat)value;
                ITextComponent comp = (ITextComponent)CHAT_COMP.get(p);
                if(comp!=null)sink.message(new MessageObservation(p.func_192590_c()==ChatType.GAME_INFO, comp.getString()));
                return;
            }
            if(value instanceof SPacketTitle){
                SPacketTitle p = (SPacketTitle)value;
                if(TITLE_TYPE.get(p)==SPacketTitle.Type.ACTIONBAR){
                    ITextComponent comp = (ITextComponent)TITLE_COMP.get(p);
                    if(comp!=null)sink.message(new MessageObservation(true, comp.getString()));
                }
                return;
            }
            if(value instanceof SPacketSoundEffect){
                SPacketSoundEffect p = (SPacketSoundEffect)value;
                SoundEvent sound = (SoundEvent)SOUND_EVENT.get(p);
                SoundCategory cat = (SoundCategory)SOUND_CAT.get(p);
                String soundName = sound==null ? "" : soundId(sound);
                sink.sound(new SoundObservation(SOUND_X.getInt(p)/8.0, SOUND_Y.getInt(p)/8.0, SOUND_Z.getInt(p)/8.0, SOUND_VOL.getFloat(p), SOUND_PITCH.getFloat(p), soundName, cat==null ? "" : cat.name()));
                return;
            }
            if(value instanceof SPacketParticles){
                SPacketParticles packet = (SPacketParticles)value;
                IParticleData data = (IParticleData)PART_DATA.get(packet);
                if(data==null)return;
                String description = particleId(data.func_197554_b());
                double r = Double.NaN, g = Double.NaN, b = Double.NaN, size = Double.NaN;
                if(data instanceof RedstoneParticleData){
                    r = DUST_R.getFloat(data); g = DUST_G.getFloat(data); b = DUST_B.getFloat(data); size = DUST_SIZE.getFloat(data);
                }else if(data instanceof ItemParticleData){
                    ItemStack stack = (ItemStack)ITEM_PART_STACK.get(data);
                    description += " "+Forge113Materials.name(stack.func_77973_b());
                }else if(data instanceof BlockParticleData){
                    IBlockState state = (IBlockState)BLOCK_PART_STATE.get(data);
                    description += " "+state;
                }
                sink.particle(new ParticleObservation(PART_X.getDouble(packet), PART_Y.getDouble(packet), PART_Z.getDouble(packet),
                        PART_OX.getFloat(packet), PART_OY.getFloat(packet), PART_OZ.getFloat(packet),
                        PART_SPEED.getFloat(packet), PART_COUNT.getInt(packet), description, r, g, b, size));
                return;
            }
            if(value instanceof SPacketExplosion){
                SPacketExplosion p = (SPacketExplosion)value;
                List<?> blocks = (List<?>)EXP_BLOCKS.get(p);
                sink.explosion(new ExplosionObservation(EXP_X.getDouble(p), EXP_Y.getDouble(p), EXP_Z.getDouble(p), blocks==null ? 0 : blocks.size()));
            }
        }catch(IllegalAccessException ex){throw new IllegalStateException(ex);}
    }
    public static void setMayFly(EntityPlayerMP player, boolean mayFly, boolean flying){
        player.field_71075_bZ.field_75101_c = mayFly; player.field_71075_bZ.field_75100_b = flying; player.func_71016_p();
    }
    public static void setArmorStandMarker(Entity entity, WorldServer level, double x, double y, double z){
        EntityArmorStand stand = (EntityArmorStand)entity;
        stand.func_82142_c(true); stand.func_184224_h(true); stand.func_189654_d(true);
        NBTTagCompound nbt = new NBTTagCompound();
        stand.func_189511_e(nbt);
        nbt.func_74757_a("Marker", true); nbt.func_74757_a("Invisible", true);
        nbt.func_74757_a("Invulnerable", true); nbt.func_74757_a("NoGravity", true);
        stand.func_70020_e(nbt);
        stand.func_70107_b(x, y, z);
    }
    public static boolean isArmorStandMarker(Entity stand){return ((EntityArmorStand)stand).func_181026_s();}
    public static Set<String> entityTags(Entity entity){return entity.func_184216_O();}
    public static Entity spawnVillager(WorldServer level, double x, double y, double z){
        EntityLiving target = (EntityLiving)entityType("minecraft:villager").func_200721_a(level);
        if(target==null)throw new IllegalStateException("Cannot spawn villager target");
        target.func_70107_b(x, y, z); target.func_94061_f(true); target.func_70606_j(20.0f);
        level.func_72838_d(target);
        return target;
    }
    public static void sendSystemFeedback(CommandSource source, String message){source.func_197030_a(new TextComponentString(message), false);}
    public static EntityPlayerMP commandPlayer(CommandSource source){
        try{return source.func_197035_h();}catch(CommandSyntaxException ex){return null;}
    }
    public static void applyFallingGravity(Entity entity){entity.field_70181_x -= 0.04;}
    public static void moveEntitySelf(Entity entity){entity.func_70091_d(MoverType.SELF, entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);}
    public static double[] getVelocity(Entity entity){return new double[]{entity.field_70159_w, entity.field_70181_x, entity.field_70179_y};}
    public static void setVelocity(Entity entity, double x, double y, double z){entity.field_70159_w = x; entity.field_70181_x = y; entity.field_70179_y = z;}
    public static double entityX(Entity entity){return entity.field_70165_t;}
    public static double entityY(Entity entity){return entity.field_70163_u;}
    public static double entityZ(Entity entity){return entity.field_70161_v;}
    public static BlockPos entityBlockPos(Entity entity){return entity.func_180425_c();}
    public static boolean isEntityRemoved(Entity entity){return entity.field_70128_L;}
    public static World entityLevel(Entity entity){return entity.field_70170_p;}
    public static boolean entityOnClient(Entity entity){return entity.field_70170_p.field_72995_K;}
    public static boolean isSneaking(EntityPlayerMP player){return player.func_70093_af();}
    public static void setSneaking(EntityPlayerMP player, boolean sneaking){player.func_70095_a(sneaking);}
    public static boolean isOnGround(Entity entity){return entity.field_70122_E;}
    public static UUID entityUuid(Entity entity){return entity.func_110124_au();}
    public static AxisAlignedBB entityBox(Entity entity){return entity.func_174813_aQ();}
    private static final class ControlMenu extends ContainerChest{
        private final Screen screen;
        private final BiConsumer<Integer, Screen.Click> onClick;
        private final Runnable onClose;
        ControlMenu(IInventory playerInv, IInventory container, EntityPlayer player, Screen screen, BiConsumer<Integer, Screen.Click> onClick, Runnable onClose){
            super(playerInv, container, player);
            this.screen = screen; this.onClick = onClick; this.onClose = onClose;
        }
        @Override public ItemStack func_184996_a(int slotId, int button, ClickType clickType, EntityPlayer player){
            if(slotId>=0 && slotId<screen.size && (clickType==ClickType.PICKUP||clickType==ClickType.QUICK_MOVE) && (button==0||button==1)){
                onClick.accept(slotId, Screen.Click.of(button==1, clickType==ClickType.QUICK_MOVE));
            }
            return ItemStack.field_190927_a;
        }
        @Override public ItemStack func_82846_b(EntityPlayer player, int index){return ItemStack.field_190927_a;}
        @Override public void func_75134_a(EntityPlayer player){super.func_75134_a(player); onClose.run();}
    }
}
