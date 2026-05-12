package com.github.mrjimin.kpacket.api.event.packet

import com.github.mrjimin.kpacket.api.event.PacketEvent
import org.bukkit.entity.Player

data class PacketChatSendEvent(
    val player: Player,
    val message: String
) : PacketEvent()