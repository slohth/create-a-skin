package dev.slohth.cas

import com.google.common.collect.ArrayListMultimap
import com.google.common.collect.ListMultimap
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import dev.slohth.cas.session.EditSession
import dev.slohth.cas.session.EditSessionHandler
import dev.slohth.cas.session.EditSessionHandler.getCASSession
import dev.slohth.cas.skin.layer.SkinLayerRegistry
import dev.slohth.cas.util.sendMini
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Subcommand

@Command("cas")
object TestCommand {

    @Subcommand("layers")
    fun layersCommand(sender: Player) {
        val msg = mutableListOf<String>()
        msg.add("<aqua>Registered skin layers:")
        SkinLayerRegistry.data.forEach { group ->
            msg.add("<gray>(${group.priority}) <gold>${group.name}")
            group.layers.forEach { layer ->
                msg.add("  <gray>(${layer.priority}) <yellow>${layer.name}")
                layer.swatches.forEach { swatch ->
                    msg.add("    <gray>(${swatch.priority}) <#${swatch.hex}>${swatch.name}")
                }
            }
        }
        msg.add(" ")

        sender.sendMini(msg.joinToString("<br>"))
    }

    @Subcommand("session")
    fun sessionCommand(sender: Player) {
        val session = sender.getCASSession()
        if (session != null) {
            session!!.close()
            EditSessionHandler.SESSIONS.remove(session)
        }
        EditSessionHandler.SESSIONS.add(EditSession(sender))
    }

    @Subcommand("end")
    fun endCommand(sender: Player) {
        val session = sender.getCASSession()
        session?.close()
        EditSessionHandler.SESSIONS.remove(session)
    }

    @Subcommand("set")
    fun setCommand(sender: Player, arg: String) {
        val session = sender.getCASSession()
        if (session == null) {
            sender.sendMini("there is no session")
            return
        }
        val data = arg.split(" ")
        session?.set(data[0].toInt(), data[1].toInt(), data[2].toInt())
        session?.updateEntity()
        sender.sendMini("updated entity")
    }

    @Subcommand("apply")
    fun applyCommand(sender: Player) {
        val session = sender.getCASSession()
        if (session == null) {
            sender.sendMini("there is no session")
            return
        }

        val npcSkin = session!!.entity.profile.properties().first { it.name == "textures" }
        val multi: ListMultimap<String, Property> = ArrayListMultimap.create<String, Property>().apply {
            put("textures", Property("textures", npcSkin.value, npcSkin.signature))
        }
        val profile = GameProfile(sender.uniqueId, sender.name, PropertyMap(multi))
        (sender as CraftPlayer).handle.gameProfile = profile

        sender.playerProfile.update().thenAcceptAsync(
            sender::setPlayerProfile
        ) { runnable -> Bukkit.getScheduler().runTask(PLUGIN, runnable) }
    }

}