package com.github.mrjimin.kpacket.api.event

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.reflect.KClass

object PacketEventBus {
    @PublishedApi
    internal val listeners =
        ConcurrentHashMap<KClass<out PacketEvent>, CopyOnWriteArrayList<(PacketEvent) -> Unit>>()

    @PublishedApi
    internal val listenerMap = ConcurrentHashMap<Any, (PacketEvent) -> Unit>()

    inline fun <reified T : PacketEvent> register(noinline listener: (T) -> Unit) {
        val wrapper: (PacketEvent) -> Unit = { listener(it as T) }
        listenerMap[listener] = wrapper
        listeners.computeIfAbsent(T::class) { CopyOnWriteArrayList() }.add(wrapper)
    }

    inline fun <reified T : PacketEvent> unregister(noinline listener: (T) -> Unit) {
        val wrapper = listenerMap.remove(listener) ?: return
        listeners[T::class]?.remove(wrapper)
        if (listeners[T::class]?.isEmpty() == true) listeners.remove(T::class)
    }

    fun dispatch(event: PacketEvent) {
        listeners[event::class]?.forEach { it(event) }
    }
}