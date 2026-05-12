package com.github.mrjimin.kpacket

import com.github.mrjimin.kpacket.api.event.packet.PacketChatSendEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerClickEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerCloseEvent
import com.github.mrjimin.kpacket.api.event.packet.PacketContainerOpenEvent
import com.github.mrjimin.kpacket.util.toMMComponent
import org.bukkit.inventory.MenuType

class TestListener {

    init {
        initChatPacket()
        initContainerPacket()
    }

    fun initChatPacket() {
        packetEvent<PacketChatSendEvent> {
            if (message.contains("bad")) cancel()
            println("chat: $message")

            if (message == "openInv") {
                NMSManager.handler.openContainer(0, MenuType.ANVIL, "&aaaaa".toMMComponent(), player)
            }
        }
    }

    fun initContainerPacket() {
        packetEvent<PacketContainerOpenEvent> {
            player.sendMessage("Open Container: $containerId")
        }

        packetEvent<PacketContainerCloseEvent> {
            player.sendMessage("Close Container: $containerId")
        }

        packetEvent<PacketContainerClickEvent> {
            player.sendMessage("Clicked Container: $containerId")
            player.sendMessage("Clicked Slot: $slot")
            if (slot == 0) {
                println("Clicked Slot: 0!!!!")
                cancel()
            }
        }
    }
}