package com.github.mrjimin.kpacket.api.event

import org.bukkit.event.Cancellable

abstract class PacketEvent : Cancellable {
    private var cancelled: Boolean = false

    override fun isCancelled(): Boolean = cancelled
    override fun setCancelled(cancel: Boolean) { cancelled = cancel }

    fun cancel() {
        isCancelled = true
    }
}