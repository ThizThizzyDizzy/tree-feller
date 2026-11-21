package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.event.Event;
import org.spongepowered.api.event.EventListener;
import org.spongepowered.api.event.EventListenerRegistration;
import org.spongepowered.api.event.Order;
final class SpongeListeners{
    static <E extends Event> void register(Class<E> type,EventListener<E> listener){register(type,Order.DEFAULT,listener);}
    static <E extends Event> void register(Class<E> type,Order order,EventListener<E> listener){Sponge.eventManager().registerListener(EventListenerRegistration.builder(type).plugin(TreeFellerSponge.instance.container).order(order).listener(listener).build());}
}
