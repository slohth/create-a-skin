package dev.slohth.cas.util

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.slohth.cas.LOGGER
import dev.slohth.cas.cache.SkinCacheRegistry
import dev.slohth.cas.skin.Skin
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.net.URI
import java.util.*
import javax.imageio.ImageIO

object SkinUtil {

    private const val SESSION_API = "https://sessionserver.mojang.com/session/minecraft/profile/<uuid>?unsigned=false"
    private const val PROFILE_API = "https://api.mojang.com/users/profiles/minecraft/<name>"

    private const val MINESKIN_API = "https://api.mineskin.org/v2/generate"

    private val GSON = Gson()

    fun getSkinDataFromTexture(texture: String): JsonObject {
        return JsonParser.parseString(
            String(Base64.getDecoder().decode(texture), Charsets.UTF_8)
        ).asJsonObject
    }

    fun querySkinData(name: String): Skin {
        val json = queryJsonResponse(PROFILE_API.replace("<name>", name))
        val id = json.get("id").asString ?: throw IllegalArgumentException("No profile with that name found!")
        return querySkinData(id.toUUIDorThrow())
    }

    fun querySkinData(uuid: UUID): Skin {
        val json = queryJsonResponse(SESSION_API.replace("<uuid>", uuid.toShortString()))
        val properties = json.getAsJsonArray("properties").map { it.asJsonObject }
        val property = properties.firstOrNull { it.get("name").asString == "textures" } ?: throw IllegalArgumentException("No skin data found!")
        return Skin(property.get("value").asString, property.get("signature").asString)
    }

    private fun queryJsonResponse(urlString: String): JsonObject {
        val url = URI.create(urlString).toURL()
        val req = url.openConnection().apply { connect() }
        return JsonParser.parseReader(InputStreamReader(req.content as InputStream)).asJsonObject
    }

    fun queryMineskin(image: BufferedImage): Skin? {
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        val src = "data:image/png;base64,${Base64.getEncoder().encodeToString(out.toByteArray())}"

        val body = """
            {
                "variant": "slim",
                "name": "${UUID.randomUUID().toShortString().take(20)}",
                "visibility": "unlisted",
                "url": "$src"
            }
        """.trimIndent()

        val client = OkHttpClient().newBuilder().build()
        val mediaType = "application/json".toMediaTypeOrNull() ?: return null
        val requestBody = body.toRequestBody(mediaType)
        val request = Request.Builder()
            .url(MINESKIN_API)
            .method("POST", requestBody)
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .addHeader("MineSkin-User-Agent", "GitHub:slohth/create-a-skin")
            .addHeader("Authorization", "Bearer ${SkinCacheRegistry.MINESKIN_API_KEY}")
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body.string()
        LOGGER.info("Response body from mineskin: $responseBody")
        val json = GSON.fromJson(responseBody, JsonObject::class.java)

        val skinData = json.getAsJsonObject("skin").getAsJsonObject("texture").getAsJsonObject("data")
        return Skin(
            skinData.get("value").asString,
            skinData.get("signature").asString
        )
    }

    fun String.toUUIDorNull(): UUID? {
        runCatching {
            if (this.length == 36) return UUID.fromString(this)
            if (this.length == 32) return UUID.fromString(this.replaceFirst(
                "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)".toRegex(),
                "$1-$2-$3-$4-$5"
            ))
        }
        return null
    }

    fun String.toUUIDorThrow(): UUID {
        return this.toUUIDorNull() ?: throw IllegalArgumentException("Invalid UUID format!: $this")
    }

    fun String.toUUID(): UUID {
        return this.toUUIDorNull() ?: UUID.fromString("00000000-0000-0000-0000-000000000000")
    }

    fun UUID.toShortString(): String {
        return toString().replace("-", "")
    }

}