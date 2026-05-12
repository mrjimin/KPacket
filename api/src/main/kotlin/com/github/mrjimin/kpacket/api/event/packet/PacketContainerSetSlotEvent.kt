package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

data class PacketContainerSetSlotEvent(
    val player: Player,
    val containerId: Int,
    val slot: Int,
    var item: ItemStack
): PacketEvent()