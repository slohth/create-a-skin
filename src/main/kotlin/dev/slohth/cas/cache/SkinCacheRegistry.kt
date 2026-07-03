package dev.slohth.cas.cache

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import dev.slohth.cas.LOGGER
import dev.slohth.cas.PLUGIN
import dev.slohth.cas.async
import dev.slohth.cas.skin.Skin
import dev.slohth.cas.util.Messages
import dev.slohth.cas.util.sendMini
import org.bukkit.command.CommandSender
import org.bukkit.command.ConsoleCommandSender
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Subcommand
import java.io.File

/**
 * Stores a cache of all pre-generated texture/signature values to prevent duplicate querying of MineSkin
 */
@Command("skincache")
object SkinCacheRegistry {

    private val CONFIG_FILE = File(PLUGIN.dataFolder, "config.json")
    private val CACHE_FILE = File(PLUGIN.dataFolder, "cache.json")
    private val GSON = GsonBuilder().setPrettyPrinting().create()

    var MINESKIN_API_KEY = ""
        private set

    var data = JsonObject()
        private set

    init {
        CACHE_FILE.parentFile.mkdirs()
        if (CACHE_FILE.createNewFile()) {
            saveToFile(JsonObject())
            LOGGER.info(Messages.skinCacheCreationSuccess)
        }
        if (CONFIG_FILE.createNewFile()) {
            saveToFile(JsonObject().apply {
                addProperty("mineskin-api-key", "PUT-API-KEY-HERE")
            })
            LOGGER.info(Messages.configFileMissing)
        }

        data = loadFromFile(CACHE_FILE)
        MINESKIN_API_KEY = loadFromFile(CONFIG_FILE).get("mineskin-api-key").asString
    }

    private fun saveToFile(json: JsonObject) {
        CACHE_FILE.writeText(GSON.toJson(json))
    }

    private fun loadFromFile(file: File): JsonObject {
        return GSON.fromJson(file.readText(), JsonObject::class.java) ?: JsonObject()
    }

    fun cacheSkin(id: String, skin: Skin) {
        data.add(id, JsonObject().apply {
            addProperty("texture", skin.texture)
            addProperty("signature", skin.signature)
        })
        saveToFile(data)
    }

    @Subcommand("clear")
    fun clearSkinCacheCommand(sender: CommandSender) {
        async { saveToFile(JsonObject()) }
        data = JsonObject()

        LOGGER.info(Messages.skinCacheClearedSuccess)
        if (sender !is ConsoleCommandSender) sender.sendMini("<green>${Messages.skinCacheClearedSuccess}")
    }

    @Subcommand("pregen")
    fun preGenSkinCacheCommand(sender: CommandSender) {

        val combinations = 10
        val estSeconds = combinations * 15

        val msg = Messages.skinCachePregenInit
            .replace("<0>", combinations.toString())
            .replace("<1>", estSeconds.toString())

        LOGGER.info(msg)
        if (sender !is ConsoleCommandSender) sender.sendMini("<yellow>$msg")
    }

}