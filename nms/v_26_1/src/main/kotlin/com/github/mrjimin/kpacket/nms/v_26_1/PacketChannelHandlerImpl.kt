package com.github.mrjimin.kpacket.nms.v_26_1

import com.github.mrjimin.kpacket.api.nms.listener.PacketChannelHandler
import com.github.mrjimin.kpacket.api.event.PacketEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketChatReceiveEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketChatSendEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerClickEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerCloseEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerContentEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerOpenEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerSetSlotEvent
import com.github.mrjimin.kpacket.api.nms.listener.OutboundHandlerResult
import net.minecraft.core.NonNullList
import net.minecraft.network.HashedStack
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket
import net.minecraft.network.protocol.game.ServerboundChatPacket
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

class PacketChannelHandlerImpl(player: Player) : PacketChannelHandler(player) {
    override fun inbound(packet: Any, player: Player): PacketEvent? {
        return when (packet) {

            is ServerboundChatPacket -> {
                PacketChatSendEvent(
                    player,
                    packet.message
                )
            }

            is ServerboundContainerClosePacket -> {
                PacketContainerCloseEvent(
                    player,
                    packet.containerId
                )
            }

            is ServerboundContainerClickPacket -> {
                val carriedItem = (packet.carriedItem as? HashedStack.ActualItem)?.let { carried ->
                    val typeKey = NamespacedKey.fromString(carried.item.registeredName) ?: return@let null

                    val baseItem = Registry.ITEM.get(typeKey)?.createItemStack(carried.count)
                        .takeIf { it?.type != Material.AIR } ?: return@let null

                    CraftItemStack.asBukkitCopy(
                        CraftItemStack.asNMSCopy(baseItem).apply {
                            applyComponents(components)
                        }
                    )
                }
                PacketContainerClickEvent(
                    player,
                    packet.containerId(),
                    packet.stateId(),
                    packet.slotNum().toInt(),
                    packet.buttonNum().toInt(),
                    packet.containerInput().id(),
                    packet.changedSlots().mapValues { null as ItemStack? },
                    carriedItem,
                )
            }

            else -> null
        }
    }

    override fun outbound(packet: Any, player: Player): OutboundHandlerResult? {
        return when (packet) {

            is ClientboundSystemChatPacket -> {
                val event = PacketChatReceiveEvent(
                    player,
                    packet.content.toString()
                )
                OutboundHandlerResult.Forward(event) { packet }
            }

            is ClientboundOpenScreenPacket -> {
                val event = PacketContainerOpenEvent(
                    player,
                    packet.containerId
                )
                OutboundHandlerResult.Forward(event) { packet }
            }

            is ClientboundContainerSetSlotPacket -> {
                val event = PacketContainerSetSlotEvent(
                    player,
                    packet.containerId,
                    packet.stateId,
                    CraftItemStack.asCraftMirror(packet.item)
                )
                OutboundHandlerResult.Forward(event) {
                    ClientboundContainerSetSlotPacket(
                        packet.containerId,
                        packet.stateId,
                        packet.slot,
                        CraftItemStack.asNMSCopy(event.item)
                    )
                }
            }

            is ClientboundContainerSetContentPacket -> {
                val event = PacketContainerContentEvent(
                    player,
                    packet.containerId,
                    packet.items.map { CraftItemStack.asCraftMirror(it) }.toMutableList(),
                    CraftItemStack.asCraftMirror(packet.carriedItem)
                )
                OutboundHandlerResult.Forward(event) {
                    ClientboundContainerSetContentPacket(
                        packet.containerId,
                        packet.stateId,
                        NonNullList.create<net.minecraft.world.item.ItemStack>().apply {
                            addAll(event.contents.map { CraftItemStack.asNMSCopy(it) })
                        },
                        CraftItemStack.asNMSCopy(event.carriedItem)
                    )
                }
            }

            else -> null
        }
    }

}