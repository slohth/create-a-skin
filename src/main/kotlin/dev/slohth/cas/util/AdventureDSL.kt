package dev.slohth.cas.util

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

val miniMesssage = MiniMessage.builder().build()

fun String.toComponent(): TextComponent = Component.text(this)
fun String.toMini(): Component = miniMesssage.deserialize(this)
fun String.fromLegacy(): TextComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(this)

fun String.toMini(vararg placeholders: Component): Component {
    val components = placeholders.mapIndexed { i, it -> Placeholder.component(i.toString(), it) }.toTypedArray()
    return miniMesssage.deserialize(this, *components)
}

fun Audience.sendMini(msg: String) = this.sendMessage(msg.toMini())
fun Audience.sendMini(msg: String, vararg placeholders: Component) = this.sendMessage(msg.toMini(*placeholders))

fun Component.toPlain(): String = PlainTextComponentSerializer.plainText().serialize(this)