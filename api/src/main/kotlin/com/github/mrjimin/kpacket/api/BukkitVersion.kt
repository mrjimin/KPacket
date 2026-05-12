package com.github.mrjimin.kpacket.api

import org.bukkit.Bukkit

enum class BukkitVersion {

    V_26_1;

    companion object {
        fun ofMinecraft(): BukkitVersion? {
            val version = Bukkit.getServer().minecraftVersion

             return when {
                 version.startsWith("26.1") -> V_26_1
                else -> null
            }
        }
    }
}