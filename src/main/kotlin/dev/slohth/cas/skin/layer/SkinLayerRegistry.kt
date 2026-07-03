package dev.slohth.cas.skin.layer

import dev.slohth.cas.LOGGER
import dev.slohth.cas.PLUGIN
import dev.slohth.cas.util.Messages
import java.io.File

/**
 * Stores all the valid skin layers, such as bases, hair etc
 */
object SkinLayerRegistry {

    private val LAYERS_FOLDER = File(PLUGIN.dataFolder, "layers")
    private val NAME_SEPARATOR = '-'
    private val SPACE_PLACEHOLDER = '_'

    private val SKIN_LAYERS = mutableListOf<SkinLayerGroup>()
    val data: List<SkinLayerGroup> get() = SKIN_LAYERS

    init {
        LAYERS_FOLDER.mkdirs()

        var i = 0
        LAYERS_FOLDER.listFiles { it.isDirectory }.forEach { groupFolder ->
            val groupData = groupFolder.nameWithoutExtension.split(NAME_SEPARATOR)

            val layerItems = mutableListOf<SkinLayerItem>()

            groupFolder.listFiles { it.isDirectory }.forEach { layerItemFolder ->
                val layerItemData = layerItemFolder.nameWithoutExtension.split(NAME_SEPARATOR)
                val swatches = mutableListOf<SkinLayerItemSwatch>()

                layerItemFolder.listFiles { !it.isDirectory }.forEach { swatchFile ->
                    val swatchData = swatchFile.nameWithoutExtension.split(NAME_SEPARATOR)
                    val swatch = SkinLayerItemSwatch(
                        swatchData[0].toInt(),
                        swatchData[1].replace(SPACE_PLACEHOLDER, ' '),
                        swatchData[2],
                        swatchFile
                    )
                    swatches.add(swatch)
                    i++
                }

                val item = SkinLayerItem(
                    layerItemData[0].toInt(),
                    layerItemData[1].replace(SPACE_PLACEHOLDER, ' '),
                    swatches.sortedBy { it.priority }
                )
                layerItems.add(item)
            }

            val group = SkinLayerGroup(
                groupData[0].toInt(),
                groupData[1].replace(SPACE_PLACEHOLDER, ' '),
                layerItems.sortedBy { it.priority }
            )
            SKIN_LAYERS.add(group)
        }

        SKIN_LAYERS.sortBy { it.priority }
        LOGGER.info(Messages.skinLayersRegisterSuccess.replace("<0>", i.toString()))
    }

}