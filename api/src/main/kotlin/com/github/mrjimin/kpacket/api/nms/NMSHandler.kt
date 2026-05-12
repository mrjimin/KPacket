package com.github.mrjimin.kpacket.api.nms

import io.netty.channel.Channel
import io.netty.channel.ChannelHandler
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MenuType

abstract class NMSHandler {
    private val CHANNEL_NAME = "naro_packet_listener"

    abstract fun injectPacketListener(player: Player)
    abstract fun uninjectPacketListener(player: Player)

    abstract fun sendPacket(packet: Any, silent: Boolean = false, vararg players: Player)

    open fun setSlotItem(containerId: Int, stateId: Int, slot: Int, itemStack: ItemStack?, vararg players: Player) {
        val packet = createSetSlotItemPacket(containerId, stateId, slot, itemStack)
        sendPacket(packet, silent = false, *players)
    }
    abstract fun createSetSlotItemPacket(containerId: Int, stateId: Int, slot: Int, itemStack: ItemStack?): Any

    open fun setContainerItems(
        containerId: Int,
        stateId: Int,
        items: Collection<ItemStack?>,
        carriedItem: ItemStack?,
        vararg players: Player
    ) {
        val packet = createSetContainerItemsPacket(containerId, stateId, items, carriedItem)
        sendPacket(packet, silent = false, *players)
    }
    abstract fun createSetContainerItemsPacket(
        containerId: Int,
        stateId: Int,
        items: Collection<ItemStack?>,
        carriedItem: ItemStack?
    ): Any

    open fun openContainer(containerId: Int, menuType: MenuType, title: Component, vararg players: Player) {
        val packet = openContainerPacket(containerId, menuType, title)
        sendPacket(packet, silent = false, *players)
    }
    open fun closeContainer(containerId: Int, vararg players: Player) {
        val packet = closeContainerPacket(containerId)
        sendPacket(packet, silent = false, *players)
    }
    abstract fun openContainerPacket(containerId: Int, menuType: MenuType, title: Component): Any
    abstract fun closeContainerPacket(containerId: Int): Any

    protected fun addPacketListener(channel: Channel, handler: ChannelHandler) {
        val pipeline = channel.pipeline()
        if (pipeline.get(CHANNEL_NAME) != null) return

        val baseHandler = pipeline.get("packet_handler")
        if (baseHandler != null) {
            pipeline.addBefore("packet_handler", CHANNEL_NAME, handler)
        } else {
            pipeline.addLast(CHANNEL_NAME, handler)
        }
    }

    protected fun removePacketListener(channel: Channel) {
        val pipeline = channel.pipeline()
        if (pipeline.get(CHANNEL_NAME) != null) {
            pipeline.remove(CHANNEL_NAME)
        }
    }

}