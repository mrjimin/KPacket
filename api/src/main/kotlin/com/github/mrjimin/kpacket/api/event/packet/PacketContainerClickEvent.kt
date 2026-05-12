package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

data class PacketContainerClickEvent(
    val player: Player,
    var containerId: Int,
    var stateId: Int,
    var slot: Int,
    var button: Int,
    var clickTypeId: Int,
    var changedSlots: Map<Int, ItemStack?>,
    var carriedItem: ItemStack?
): PacketEvent()