package com.github.mrjimin.kpacket

import com.github.mrjimin.kpacket.api.BukkitVersion
import com.github.mrjimin.kpacket.api.event.PacketEvent
import com.github.mrjimin.kpacket.api.event.PacketEventBus
import com.github.mrjimin.kpacket.api.nms.NMSHandler
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import com.github.mrjimin.kpacket.nms.v_26_1.NMSHandlerImpl as NMSHandlerImpl_26_1

object NMSManager {

    val handler: NMSHandler by lazy {
        when (BukkitVersion.ofMinecraft()) {
            BukkitVersion.V_26_1 -> NMSHandlerImpl_26_1
            else -> throw IllegalStateException("Unsupported version: ${Bukkit.getServer().minecraftVersion}.")
        }
    }

}
inline fun <reified T : PacketEvent> packetEvent(
    crossinline callback: T.() -> Unit
) {
    PacketEventBus.register<T> { it.callback() }
}

fun Player.sendPacket(packet: Any, silent: Boolean = false) = NMSManager.handler.sendPacket(packet, silent, this)