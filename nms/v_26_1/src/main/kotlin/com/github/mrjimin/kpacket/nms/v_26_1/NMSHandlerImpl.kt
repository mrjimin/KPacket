package com.github.mrjimin.kpacket.nms.v_26_1

import com.github.mrjimin.kpacket.api.nms.NMSHandler
import net.kyori.adventure.text.Component
import net.minecraft.core.NonNullList
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket
import org.bukkit.Keyed
import org.bukkit.craftbukkit.CraftRegistry
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MenuType

object NMSHandlerImpl : NMSHandler() {
    override fun injectPacketListener(player: Player) {
        val craftPlayer = player as CraftPlayer
        val packetListener = PacketChannelHandlerImpl(craftPlayer)
        val connection = craftPlayer.handle.connection.connection
        addPacketListener(connection.channel, packetListener)
    }

    override fun uninjectPacketListener(player: Player) {
        val craftPlayer = player as CraftPlayer
        val connection = craftPlayer.handle.connection.connection
        removePacketListener(connection.channel)
    }

    override fun sendPacket(packet: Any, silent: Boolean, vararg players: Player) {
        if (packet !is Packet<*>) return
        for (player in players) {
            if (silent) {
                val playerConnection = (player as CraftPlayer).handle.connection.connection
                playerConnection.channel.pipeline().write(packet)
            } else {
                player.sendPacket(packet)
            }
        }
    }

    override fun createSetSlotItemPacket(
        containerId: Int,
        stateId: Int,
        slot: Int,
        itemStack: ItemStack?
    ): Any {
        val packet = ClientboundContainerSetSlotPacket(
            containerId,
            stateId,
            slot,
            itemStack?.let { NmsConversions.toNmsItemStack(it) } ?: net.minecraft.world.item.ItemStack.EMPTY
        )
        return packet
    }

    override fun createSetContainerItemsPacket(
        containerId: Int,
        stateId: Int,
        items: Collection<ItemStack?>,
        carriedItem: ItemStack?
    ): Any {
        val nmsItems = NonNullList.create<net.minecraft.world.item.ItemStack>()
        nmsItems += items.map { it?.let { item -> NmsConversions.toNmsItemStack(item) } ?: net.minecraft.world.item.ItemStack.EMPTY }
        val packet = ClientboundContainerSetContentPacket(
            containerId,
            stateId,
            nmsItems,
            carriedItem?.let { NmsConversions.toNmsItemStack(it) } ?: net.minecraft.world.item.ItemStack.EMPTY
        )
        return packet
    }

    override fun openContainerPacket(
        containerId: Int,
        menuType: MenuType,
        title: Component
    ): Any {
        val nmsType = CraftRegistry.bukkitToMinecraft<Keyed, net.minecraft.world.inventory.MenuType<*>>(
            menuType
        )

        val packet = ClientboundOpenScreenPacket(
            containerId,
            nmsType,
            NmsConversions.toNmsComponent(title)
        )
        return packet
    }

    override fun closeContainerPacket(containerId: Int): Any {
        return ClientboundContainerClosePacket(containerId)
    }

    private fun Player.sendPacket(packet: Packet<*>) {
        (this as CraftPlayer).handle.connection.send(packet)
    }

}