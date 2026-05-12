package com.github.mrjimin.kpacket

import com.github.mrjimin.kpacket.util.event.event
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin

class BukkitKPacketPlugin : JavaPlugin() {

    companion object {
        lateinit var INSTANCE: BukkitKPacketPlugin
            private set
    }

    init {
        INSTANCE = this
    }

    override fun onEnable() {
        initNMS()
        TestListener()
//        println("Bukkit v${Bukkit.getVersion()}")
//        println("Bukkit m v${Bukkit.getServer().minecraftVersion}")
//        println("Bukkit b v${Bukkit.getServer().bukkitVersion}")
    }

    private fun initNMS() {
        event<PlayerJoinEvent> {
            NMSManager.handler.injectPacketListener(it.player)
        }
        event<PlayerQuitEvent> {
            NMSManager.handler.injectPacketListener(it.player)
        }
    }
}