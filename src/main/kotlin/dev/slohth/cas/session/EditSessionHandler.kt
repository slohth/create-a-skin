package dev.slohth.cas.session

import dev.slohth.cas.PLUGIN
import org.bukkit.Bukkit
import org.bukkit.entity.Interaction
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.scheduler.BukkitRunnable

object EditSessionHandler : Listener {

    val SESSIONS = mutableSetOf<EditSession>()

    val UPDATE_TASK = object: BukkitRunnable() {
        override fun run() {
            SESSIONS.map { it.menu }.forEach { it.update() }
        }
    }

    init {
        UPDATE_TASK.runTaskTimer(PLUGIN, 1L, 1L)
        Bukkit.getPluginManager().registerEvents(this, PLUGIN)
    }

    @EventHandler
    fun onEntityDamageByEntity(event: EntityDamageByEntityEvent) {
        val player = event.damager as? Player ?: return
        val entity = event.entity as? Interaction ?: return
        val session = player.getCASSession() ?: return

        session.menu.buttons.firstOrNull { it.interactionEntity == entity.uniqueId }?.let { button ->
            button.onClick(player)
            event.isCancelled = true
        }
    }

    fun close() {
        UPDATE_TASK.cancel()
        SESSIONS.forEach { it.close() }
        SESSIONS.clear()
    }

    fun Player.getCASSession(): EditSession? {
        return SESSIONS.firstOrNull { it.player.uniqueId == this.uniqueId }
    }

}