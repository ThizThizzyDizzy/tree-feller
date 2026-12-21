package com.thizthizzydizzy.treefeller.core.test;
import com.thizthizzydizzy.treefeller.core.TreeFellerCore;
import com.thizthizzydizzy.treefeller.core.config.structure.special.IItemDefinition;
import com.thizthizzydizzy.treefeller.core.connector.item.IItemConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.IPlayerConnector;
import com.thizthizzydizzy.treefeller.core.connector.player.PlayerGameMode;
import com.thizthizzydizzy.treefeller.core.connector.world.BlockAxis;
import com.thizthizzydizzy.treefeller.core.connector.world.IWorldConnector;
import java.util.List;
import java.util.OptionalInt;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongPredicate;

/** Integration hooks only. Calls touching local state run on its owning server thread. */
public interface ITestPlatform{
    default boolean supports(TestFeature feature){return true;}
    /** Optional native hooks for verifying independent Folia regions. */
    default FoliaTestSequences.Hooks folia(){return null;}
    /** Keep fixture leaves and crops stable while an option suite runs. */
    default Runnable freezeRandomTicks(){
        FoliaTestSequences.Hooks hooks=folia();
        return hooks==null?() -> {}:hooks.freezeRandomTicks();
    }
    default void prepareArena(String player,int minX,int minZ,int size){}
    default void scheduleTest(Runnable action){TreeFellerCore.connector.schedule(1,action);}

    /** Observe native output during a real client action. Close removes every hook. */
    TestOutputRecorder recordOutput(String player);
    ItemCapture captureItems(String player);
    interface ItemCapture extends AutoCloseable{
        List<ItemObservation> items();
        @Override void close();
    }
    final class ItemObservation{
        public final double x,y,z;
        public final String material;
        public final int count;
        public ItemObservation(double x,double y,double z,String material,int count){this.x=x;this.y=y;this.z=z;this.material=material;this.count=count;}
    }
    BreakCapture captureBreaks(String player,LongPredicate cancelled);
    interface BreakCapture extends AutoCloseable{
        List<Long> positions();
        @Override void close();
    }
    UUID playerId(String player);
    Runnable operator(String player,boolean enabled);
    /**
     * Start before a test action, then read snapshots of the actual player
     * messages, particles, sounds, marker entities, and explosions it produced.
     * Close after assertions to detach listeners and remove test markers.
     */
    interface TestOutputRecorder extends AutoCloseable{
        List<MessageObservation> messages();
        List<ParticleObservation> particles();
        List<SoundObservation> sounds();
        List<MarkerObservation> markers();
        List<ExplosionObservation> explosions();
        /** Number of clientbound menu-close packets, where the platform observes them. */
        default OptionalInt menuCloses(){return OptionalInt.empty();}
        @Override void close();
    }
    final class MessageObservation{
        public final boolean actionbar;
        public final String text;
        public MessageObservation(boolean actionbar,String text){this.actionbar=actionbar;this.text=text;}
    }
    final class ParticleObservation{
        public final double x,y,z,dx,dy,dz,speed,r,g,b,size;
        public final int count;
        public final String data;
        public ParticleObservation(double x,double y,double z,double dx,double dy,double dz,double speed,int count,String data,double r,double g,double b,double size){
            this.x=x;this.y=y;this.z=z;this.dx=dx;this.dy=dy;this.dz=dz;this.speed=speed;this.count=count;this.data=data;this.r=r;this.g=g;this.b=b;this.size=size;
        }
    }
    final class SoundObservation{
        public final double x,y,z,volume,pitch;
        public final String sound,category;
        public SoundObservation(double x,double y,double z,double volume,double pitch,String sound,String category){
            this.x=x;this.y=y;this.z=z;this.volume=volume;this.pitch=pitch;this.sound=sound;this.category=category;
        }
    }
    final class MarkerObservation{
        public final double x,y,z;
        public final boolean permanent,alive,invisible,invulnerable,gravity,marker;
        public final Set<String> tags;
        public MarkerObservation(double x,double y,double z,boolean permanent,boolean alive,boolean invisible,boolean invulnerable,boolean gravity,boolean marker,Set<String> tags){
            this.x=x;this.y=y;this.z=z;this.permanent=permanent;this.alive=alive;this.invisible=invisible;this.invulnerable=invulnerable;this.gravity=gravity;this.marker=marker;this.tags=tags;
        }
    }
    final class ExplosionObservation{
        public final double x,y,z;
        public final int blocks;
        public ExplosionObservation(double x,double y,double z,int blocks){this.x=x;this.y=y;this.z=z;this.blocks=blocks;}
    }
    final class ControlSlot{
        public final int slot;
        public final String material;
        public final int count;
        public final String title;
        public final List<String> lore;
        public ControlSlot(int slot, String material, int count, String title, List<String> lore){
            this.slot = slot;
            this.material = material==null?"":material;
            this.count = count;
            this.title = title==null?"":title;
            this.lore = lore==null?java.util.Collections.emptyList():java.util.Collections.unmodifiableList(new java.util.ArrayList<>(lore));
        }
    }
    /** Native UI event translation; assertions and navigation choices stay in Core. */
    List<String> controlEntries(String player);
    List<ControlSlot> controlSlots(String player);
    default OptionalInt controlWindowId(String player){return OptionalInt.empty();}
    void clickControl(String player, int slot);
    void submitControlText(String player, String text);
    void closeControl(String player);
    ITestWorld world(String player);
    void preparePlayer(String player, boolean survival);
    void setPlayerGameMode(String player, PlayerGameMode mode);
    void setPlayerSneaking(String player, boolean sneaking);
    /** Install explicit permission values; the returned hook removes the attachment. */
    Runnable permissions(String player, Map<String, Boolean> values);
    /** Equip an item using Minecraft's item definition syntax. */
    void equipItem(String player, String definition);
    boolean usesItemComponents();
    boolean supportsMaterial(String material);
    boolean supportsExtendedReach();
    void setToolCount(String player, int count);
    void setCustomModelData(String player, Integer value);
    Runnable preventItemPickup(String player);
    void setPlayerLevels(String player, int food, float health, float saturation);
    IItemConnector tool(String player);
    IPlayerConnector playerState(String player);
    int inventoryItemCount(String player, String material);
    void setInventoryItem(String player, int slot, String material, int count);
    void prepareCamera(String player);
    /** Announce the current test in chat. */
    void showTestStatus(String player, String message);
    final class FallingObservation{
        public final double x,y,z,vx,vy,vz;
        public final String material;
        public FallingObservation(double x,double y,double z,double vx,double vy,double vz,String material){
            this.x=x;this.y=y;this.z=z;this.vx=vx;this.vy=vy;this.vz=vz;this.material=material;
        }
    }
    interface TestTarget{
        float health();
        void remove();
    }
    interface ITestWorld{
        List<FallingObservation> fallingBlocks();
        void removeFallingBlocks();
        int fireCount(int minX,int minY,int minZ,int maxX,int maxY,int maxZ);
        TestTarget spawnTarget(double x,double y,double z);

        IWorldConnector state();
        int droppedItemCount(IItemDefinition definition,int minX,int minY,int minZ,int maxX,int maxY,int maxZ);
        int maxHeight(); // Exclusive build ceiling; arenas deliberately use positive Y.
        boolean supports(String material);
        void setBlock(int x, int y, int z, String material, BlockAxis axis, int leafDistance);
        void setPersistent(int x, int y, int z, boolean persistent);
        String blockState(int x, int y, int z);
        boolean isMaterial(int x, int y, int z, String material);
        int droppedItemCount(String material, int minX, int minY, int minZ, int maxX, int maxY, int maxZ);
        void removeDroppedItems(int minX, int minY, int minZ, int maxX, int maxY, int maxZ);
        void loadChunk(int x, int z);
        void daylight();
        boolean mobSpawning();
        void setMobSpawning(boolean enabled);
        void removeMobs(int minX,int minZ,int maxX,int maxZ);
        long fullTime();
        void setFullTime(long ticks);
        boolean daylightCycle();
        void setDaylightCycle(boolean enabled);
        String dimension();
        String biome(int x, int y, int z);
        void setBiome(int x, int y, int z, String biome);
    }
}
