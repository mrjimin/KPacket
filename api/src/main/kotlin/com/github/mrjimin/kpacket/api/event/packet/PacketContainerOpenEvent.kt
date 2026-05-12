package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player

data class PacketContainerOpenEvent(
    val player: Player,
    val containerId: Int,
): PacketEvent()