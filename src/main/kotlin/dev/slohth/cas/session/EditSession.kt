package dev.slohth.cas.session

import dev.slohth.cas.TEST_LOC
import dev.slohth.cas.async
import dev.slohth.cas.cache.SkinCacheRegistry
import dev.slohth.cas.session.menu.EditMenu
import dev.slohth.cas.skin.Skin
import dev.slohth.cas.skin.layer.SkinLayerRegistry
import dev.slohth.cas.util.SkinUtil
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Mannequin
import org.bukkit.entity.Player
import java.awt.image.BufferedImage
import java.net.URI
import javax.imageio.ImageIO

class EditSession(val player: Player) {

    val currentLayers = mutableListOf<EditSessionLayerParam>()
    private val entities = mutableSetOf<Entity>()

    val entity = (TEST_LOC.world.spawnEntity(TEST_LOC, EntityType.MANNEQUIN) as Mannequin).apply {
        isImmovable = true
        isInvulnerable = true
        profile = Skin.CAS_BASE.toResolvableProfile()
    }.also { entities.add(it) }
    val menu = EditMenu(this)

    fun updateEntity() {
        if (currentLayers.isEmpty()) {
            entity.profile = Skin.CAS_BASE.toResolvableProfile()
            return
        }

        val id = currentLayers.sortedBy { it.group }.joinToString("_") { it.toString() }

        if (SkinCacheRegistry.data.has(id)) {

            val data = SkinCacheRegistry.data.getAsJsonObject(id)
            entity.profile = Skin(
                data.get("texture").asString,
                data.get("signature").asString
            ).toResolvableProfile()

        } else {

            async {
                SkinUtil.queryMineskin(buildSkinImage())?.let { skin ->
                    SkinCacheRegistry.cacheSkin(id, skin)
                    entity.profile = skin.toResolvableProfile()
                }
            }

        }
    }

    fun buildSkinImage(): BufferedImage {
        val image = BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()

        val base = ImageIO.read(URI.create(Skin.CAS_BASE.url!!).toURL())
        graphics.drawImage(base.getSubimage(0, 0, base.width, base.height), 0, 0, null)

        currentLayers.sortedBy { it.group }.forEach { (group, layer, swatch) ->
            val layerImage = ImageIO.read(SkinLayerRegistry.data[group - 1].layers[layer - 1].swatches[swatch - 1].file)
            graphics.drawImage(layerImage, 0, 0, null)
        }

        graphics.dispose()
        return image
    }

    fun set(group: Int, layer: Int, swatch: Int) {
        currentLayers.removeIf { it.group == group }
        if (layer == 0 || swatch == 0) return
        currentLayers.add(EditSessionLayerParam(group, layer, swatch))
    }

    fun close() {
        currentLayers.clear()
        entities.forEach { it.remove() }
        entities.clear()
        menu.close()
    }

}

data class EditSessionLayerParam(val group: Int, val layer: Int, val swatch: Int) {
    override fun toString() = "$group-$layer-$swatch"
}