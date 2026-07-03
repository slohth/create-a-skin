package dev.slohth.cas.session.menu

import dev.slohth.cas.util.toMini
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import java.util.*

class EditMenuButton(
    val menu: EditMenu,
    val display: () -> String,
    val clickAction: (Player) -> Unit,
    val displayEntity: UUID,
    val interactionEntity: UUID
) {

    val shouldBeVisible: Boolean get() = display().isNotBlank()

    fun update() {
        menu.entities.firstOrNull { it.uniqueId == displayEntity }?.let {
            (it as TextDisplay).text(if (shouldBeVisible) display().toMini() else "".toMini())
        }
    }

    fun onClick(player: Player) {
        if (shouldBeVisible) clickAction.invoke(player)
    }

}