package dev.slohth.cas

import dev.slohth.cas.cache.SkinCacheRegistry
import dev.slohth.cas.session.EditSessionHandler
import dev.slohth.cas.skin.layer.SkinLayerRegistry
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.Lamp
import revxrsal.commands.bukkit.BukkitLamp
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import java.util.logging.Logger

class CAS : JavaPlugin() {

    private lateinit var lamp: Lamp<BukkitCommandActor>

    override fun onEnable() {
        PLUGIN = this
        LOGGER = logger

        TEST_LOC = Location(Bukkit.getWorld("world"), -11.5, 128.0, 8.5, 0f, 0f)

        run {
            SkinCacheRegistry
            SkinLayerRegistry
            EditSessionHandler
        }

        lamp = BukkitLamp.builder(this).build()
        lamp.register(SkinCacheRegistry)
        lamp.register(TestCommand)
    }

    override fun onDisable() {
        EditSessionHandler.close()
    }

}

lateinit var PLUGIN: CAS
lateinit var LOGGER: Logger

lateinit var TEST_LOC: Location

fun async(block: () -> Unit) {
    Bukkit.getScheduler().runTaskAsynchronously(PLUGIN, block)
}