package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.mojang.brigadier.CommandDispatcher;
import com.thizthizzydizzy.treefeller.platform.fabric.core.TreeFellerFabric;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_2168;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2797;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
public class IntermediaryHooksV1_14 implements IntermediaryHooks{
    private static final Field CHAT_MESSAGE_FIELD;
    static{
        Field found = null;
        for(Field f : class_2797.class.getDeclaredFields()){
            if(f.getType()==String.class){
                f.setAccessible(true);
                found = f;
                break;
            }
        }
        CHAT_MESSAGE_FIELD = found;
    }
    private static final boolean HAS_BLOCK_BREAK_EVENTS = hasClass("net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents");
    private BiPredicate<class_3222, String> pendingNettyChat;
    private final Map<UUID, class_3222> trackedOnline = new ConcurrentHashMap<>();
    private final Set<UUID> seenItems = ConcurrentHashMap.newKeySet();
    protected static boolean hasClass(String name){
        try{
            Class.forName(name, false, IntermediaryHooksV1_14.class.getClassLoader());
            return true;
        }catch(ClassNotFoundException ex){
            return false;
        }
    }
    @Override public void registerCommands(Consumer<CommandDispatcher<class_2168>> registrar){
        if(TreeFellerFabric.isModLoaded("fabric-command-api-v1") && hasClass("net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback")){
            ModernApi.registerCommandsV1(registrar);
        }else{
            LegacyFabricApiHooksV1_14.registerCommandsV0(registrar);
        }
    }
    @Override public void registerChat(BiPredicate<class_3222, String> allowChat){
        if(TreeFellerFabric.isModLoaded("fabric-networking-api-v1") && hasClass("net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents")){
            ModernApi.registerJoinChat(player -> attachChatHandler(player, allowChat));
        }else{
            pendingNettyChat = allowChat;
        }
    }
    @Override public void registerLifecycle(
            Consumer<MinecraftServer> onStarting,
            Consumer<MinecraftServer> onStarted,
            Consumer<MinecraftServer> onStopping,
            Consumer<MinecraftServer> onEndTick,
            Consumer<class_3222> onDisconnect,
            BiConsumer<class_3218, class_1542> onItemLoad,
            BlockBreakCallback onBreak){
        boolean hasLifecycleV1 = TreeFellerFabric.isModLoaded("fabric-lifecycle-events-v1")
                && hasClass("net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents")
                && hasClass("net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents");
        boolean hasEntityEvents = hasLifecycleV1 && hasClass("net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents");
        boolean hasNetV1 = TreeFellerFabric.isModLoaded("fabric-networking-api-v1")
                && hasClass("net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents");
        boolean hasBreakEvent = hasClass("net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents");
        Consumer<MinecraftServer> tickHook = srv -> {
            if(!hasNetV1 || !hasBreakEvent || pendingNettyChat!=null){
                Set<UUID> current = new HashSet<>();
                for(class_3222 p : srv.method_3760().method_14571()){
                    UUID id = p.method_5667();
                    current.add(id);
                    trackedOnline.put(id, p);
                    if(pendingNettyChat!=null)attachChatHandler(p, pendingNettyChat);
                    if(!hasBreakEvent)LegacyFabricApiHooksV1_14.ensureInteractionHook(p, onBreak);
                }
                if(!hasNetV1){
                    for(UUID id : new HashSet<>(trackedOnline.keySet())){
                        if(!current.contains(id)){
                            class_3222 left = trackedOnline.remove(id);
                            if(left!=null)onDisconnect.accept(left);
                        }
                    }
                }
            }
            if(!hasEntityEvents){
                Set<UUID> liveItems = new HashSet<>();
                for(class_3218 world : srv.method_3738()){
                    for(class_1297 entity : IntermediaryVersions.world.allEntities(world)){
                        if(entity instanceof class_1542 && !IntermediaryVersions.player.isEntityRemoved(entity)){
                            UUID id = entity.method_5667();
                            liveItems.add(id);
                            if(seenItems.add(id))onItemLoad.accept(world, (class_1542)entity);
                        }
                    }
                }
                seenItems.retainAll(liveItems);
            }
            onEndTick.accept(srv);
        };
        Consumer<MinecraftServer> stopHook = srv -> {
            trackedOnline.clear();
            seenItems.clear();
            onStopping.accept(srv);
        };
        if(hasLifecycleV1){
            ModernApi.registerLifecycleV1(onStarting, onStarted, stopHook, tickHook);
        }else{
            LegacyFabricApiHooksV1_14.registerLifecycleV0(onStarting, onStarted, stopHook, tickHook);
        }
        if(hasEntityEvents){
            ModernApi.registerEntityLoad(onItemLoad);
        }
        if(hasNetV1){
            ModernApi.registerDisconnect(onDisconnect);
        }
        if(hasBreakEvent){
            registerBlockBreak(onBreak);
        }
    }
    protected void registerBlockBreak(BlockBreakCallback onBreak){
        ModernApi.registerBlockBreak(onBreak);
    }
    private static void attachChatHandler(class_3222 player, BiPredicate<class_3222, String> allowChat){
        Channel ch = IntermediaryVersions.player.channel(player);
        if(ch!=null && ch.pipeline().get("packet_handler")!=null && ch.pipeline().get("treefeller_chat_input")==null){
            ch.pipeline().addBefore("packet_handler", "treefeller_chat_input", new ChannelInboundHandlerAdapter(){
                @Override public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception{
                    if(msg instanceof class_2797 && CHAT_MESSAGE_FIELD!=null){
                        String text = (String)CHAT_MESSAGE_FIELD.get(msg);
                        if(text!=null && !text.startsWith("/") && !allowChat.test(player, text)){
                            return;
                        }
                    }
                    super.channelRead(ctx, msg);
                }
            });
        }
    }
    private static final class ModernApi{
        static void registerCommandsV1(Consumer<CommandDispatcher<class_2168>> registrar){
            CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> registrar.accept(dispatcher));
        }
        static void registerJoinChat(Consumer<class_3222> onJoin){
            ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin.accept(handler.field_14140));
        }
        static void registerLifecycleV1(
                Consumer<MinecraftServer> onStarting,
                Consumer<MinecraftServer> onStarted,
                Consumer<MinecraftServer> onStopping,
                Consumer<MinecraftServer> onEndTick){
            ServerLifecycleEvents.SERVER_STARTING.register(onStarting::accept);
            ServerLifecycleEvents.SERVER_STARTED.register(onStarted::accept);
            ServerLifecycleEvents.SERVER_STOPPING.register(onStopping::accept);
            ServerTickEvents.END_SERVER_TICK.register(onEndTick::accept);
        }
        static void registerEntityLoad(BiConsumer<class_3218, class_1542> onItemLoad){
            ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
                if(entity instanceof class_1542)onItemLoad.accept(world, (class_1542)entity);
            });
        }
        static void registerDisconnect(Consumer<class_3222> onDisconnect){
            ServerPlayConnectionEvents.DISCONNECT.register((handler, srv) -> onDisconnect.accept(handler.field_14140));
        }
        static void registerBlockBreak(BlockBreakCallback onBreak){
            PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
                if(!(world instanceof class_3218) || !(player instanceof class_3222))return true;
                return onBreak.beforeBreak((class_3218)world, (class_3222)player, pos, state);
            });
        }
        static boolean fireBlockBreak(class_3218 world, class_3222 player, class_2338 pos, class_2680 state, class_2586 blockEntity){
            return PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, blockEntity);
        }
    }
    @Override public boolean fireBlockBreakEvent(class_3218 world, class_3222 player, class_2338 pos, class_2680 state, class_2586 blockEntity){
        return !HAS_BLOCK_BREAK_EVENTS || ModernApi.fireBlockBreak(world, player, pos, state, blockEntity);
    }
}
