package dev.slohth.cas.session.menu

import dev.slohth.cas.session.EditSession
import dev.slohth.cas.skin.layer.SkinLayerRegistry
import dev.slohth.cas.util.toMini
import org.bukkit.Color
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Interaction
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import java.util.UUID

class EditMenu(val session: EditSession) {

    val location = session.entity.location.clone().add(1.45, 0.1, 0.0)

    val entities = mutableSetOf<Entity>()
    val dynamicText = mutableMapOf<UUID, () -> String>()
    val buttons = mutableSetOf<EditMenuButton>()

    private val BG_WIDTH = 1.53
    private val BG_HEIGHT = 2.24
    private val RIGHT_ARROW = '→'
    private val LEFT_ARROW = '←'

    private val topLeft = location.clone().add(-1 * (BG_WIDTH / 2), BG_HEIGHT, 0.0)

    var selectedGroup = 1
    val selectedLayer: Int get() = session.currentLayers.firstOrNull { it.group == selectedGroup }?.layer ?: -1
    val selectedSwatch: Int get() = session.currentLayers.firstOrNull { it.group == selectedGroup }?.swatch ?: -1

    val isValidLayer get() =
        selectedLayer > 0 && selectedLayer <= SkinLayerRegistry.data[selectedGroup-1].layers.size
    val isValidSwatch get() =
        isValidLayer && selectedSwatch > 0 && selectedSwatch <= SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches.size

    init {
        // background
        (location.world.spawnEntity(location, EntityType.TEXT_DISPLAY) as TextDisplay).apply {
            text("               <br><br><br><br><br><br><br><br>".toMini())
        }.also { entities.add(it) }

        // title
        addStaticText(0.336, 0.035, "<dark_grey>create-a-skin by @slohth", 0.2f)
        addStaticText(BG_WIDTH - 0.078, 0.035, "<dark_grey>v-dev", 0.2f)

        // group
        addStaticText(BG_WIDTH / 2, 0.45, "<gold><b>Layer", 0.45f)
        addDynamicText(BG_WIDTH / 2, 0.56, { "<yellow>${SkinLayerRegistry.data[selectedGroup-1].name}" }, 0.45f)
        addButton(
            0.3, 0.58, {
                "<gray>$LEFT_ARROW"
            }, 0.6f,
            0.3, 0.6, 0.2f
        ) { player ->
            selectedGroup--
            if (selectedGroup <= 0) {
                selectedGroup = SkinLayerRegistry.data.size
            }
        }
        addButton(
            BG_WIDTH - 0.3, 0.58, {
                "<gray>$RIGHT_ARROW"
            }, 0.6f,
            BG_WIDTH - 0.3, 0.6, 0.2f
        ) { player ->
            selectedGroup++
            if (selectedGroup > SkinLayerRegistry.data.size) {
                selectedGroup = 1
            }
        }

        // layer
        addStaticText(BG_WIDTH / 2, 0.95, "<gold><b>Type", 0.45f)
        addDynamicText(
            BG_WIDTH / 2,
            1.06,
            {
                if (!isValidLayer) {
                    "<yellow>None"
                } else {
                    "<yellow>${SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].name}"
                }
            },
            0.45f
        )
        addButton(
            0.3, 0.95 + 0.13, {
                if (SkinLayerRegistry.data[selectedGroup-1].layers.isEmpty()) {
                    ""
                } else {
                    "<gray>$LEFT_ARROW"
                }
            }, 0.6f,
            0.3, 0.95 + 0.15, 0.2f
        ) { player ->
            var layer = selectedLayer
            layer--
            if (layer < 0) {
                session.set(selectedGroup, SkinLayerRegistry.data[selectedGroup-1].layers.size, 1)
            } else {
                session.set(selectedGroup, layer, 1)
            }
            session.updateEntity()
        }
        addButton(
            BG_WIDTH - 0.3, 0.95 + 0.13, {
                if (SkinLayerRegistry.data[selectedGroup-1].layers.isEmpty()) {
                    ""
                } else {
                    "<gray>$RIGHT_ARROW"
                }
            }, 0.6f,
            BG_WIDTH - 0.3, 0.95 + 0.15, 0.2f
        ) { player ->
            var layer = selectedLayer
            layer++
            if (layer > SkinLayerRegistry.data[selectedGroup-1].layers.size) {
                session.set(selectedGroup, 0, 0)
            } else {
                session.set(selectedGroup, if (layer == 0) 1 else layer, 1)
            }
            session.updateEntity()
        }

        // swatch
        addStaticText(BG_WIDTH / 2, 1.45, "<gold><b>Colour", 0.45f)
        addDynamicText(
            BG_WIDTH / 2,
            1.56,
            {
                if (!isValidSwatch) {
                    "<yellow>None"
                } else {
                    val swatch = SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches[selectedSwatch-1]
                    "<#${swatch.hex}>${swatch.name}"
                }
            },
            0.45f
        )
        addButton(
            0.3, 1.45 + 0.13, {
                if (!isValidLayer || SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches.isEmpty()) {
                    ""
                } else {
                    "<gray>$LEFT_ARROW"
                }
            }, 0.6f,
            0.3, 1.45 + 0.15, 0.2f
        ) { player ->
            var swatch = selectedSwatch
            swatch--
            if (swatch < 0) {
                session.set(selectedGroup, selectedLayer, SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches.size)
            } else {
                session.set(selectedGroup, selectedLayer, swatch)
            }
            session.updateEntity()
        }
        addButton(
            BG_WIDTH - 0.3, 1.45 + 0.13, {
                if (!isValidLayer || SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches.isEmpty()) {
                    ""
                } else {
                    "<gray>$RIGHT_ARROW"
                }
            }, 0.6f,
            BG_WIDTH - 0.3, 1.45 + 0.15, 0.2f
        ) { player ->
            var swatch = selectedSwatch
            swatch++
            if (swatch > SkinLayerRegistry.data[selectedGroup-1].layers[selectedLayer-1].swatches.size) {
                session.set(selectedGroup, 0, 0)
            } else {
                session.set(selectedGroup, selectedLayer, if (swatch == 0) 1 else swatch)
            }
            session.updateEntity()
        }

    }

    fun update() {
        dynamicText.forEach { (uuid, action) ->
            entities.firstOrNull { it.uniqueId == uuid }?.let {
                (it as TextDisplay).text(action().toMini())
            }
        }
        buttons.forEach { it.update() }
    }

    fun close() {
        entities.forEach { it.remove() }
        entities.clear()
        buttons.clear()
    }

    fun addStaticText(x: Double, y: Double, text: String, scale: Float): Entity {
        val entity = (location.world.spawnEntity(
            topLeft.clone().add(x, -1 * y, 0.0), EntityType.TEXT_DISPLAY
        ) as TextDisplay).apply {
            text(text.toMini())
            backgroundColor = Color.fromARGB(0, 0, 0, 0)
            transformation = transformation.apply { this.scale.add(scale - 1, scale - 1, scale - 1) }
        }.also { entities.add(it) }
        return entity
    }

    fun addDynamicText(x: Double, y: Double, action: () -> String, scale: Float) {
        val entity = addStaticText(x, y, action(), scale)
        dynamicText[entity.uniqueId] = action
    }

    fun addButton(
        disX: Double, disY: Double, disText: () -> String, disScale: Float,
        intX: Double, intY: Double, intScale: Float, onClick: (Player) -> Unit
    ) {
        val textDisplay = (location.world.spawnEntity(
            topLeft.clone().add(disX, -1 * disY, 0.0), EntityType.TEXT_DISPLAY
        ) as TextDisplay).apply {
            text(disText().toMini())
            backgroundColor = Color.fromARGB(0, 0, 0, 0)
            transformation = transformation.apply { scale.add(disScale - 1, disScale - 1, disScale - 1) }
        }.also { entities.add(it) }

        val interaction = (location.world.spawnEntity(
            topLeft.clone().add(intX, -1 * intY, (-1 * intScale.toDouble()) + 0.1), EntityType.INTERACTION
        ) as Interaction).apply {
            interactionWidth = intScale
            interactionHeight = intScale
        }.also { entities.add(it) }

        buttons.add(EditMenuButton(
            this,
            disText,
            onClick,
            textDisplay.uniqueId,
            interaction.uniqueId
        ))
    }

}