package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player

data class PacketChatReceiveEvent(
    val player: Player,
    var message: String
) : PacketEvent()