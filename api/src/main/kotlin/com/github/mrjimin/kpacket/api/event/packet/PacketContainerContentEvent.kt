package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

data class PacketContainerContentEvent(
    val player: Player,
    val containerId: Int,
    val contents: MutableList<ItemStack>,
    var carriedItem: ItemStack
): PacketEvent()