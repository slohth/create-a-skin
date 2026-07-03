package dev.slohth.cas.skin

import com.destroystokyo.paper.profile.ProfileProperty
import dev.slohth.cas.util.SkinUtil
import dev.slohth.cas.util.SkinUtil.toUUID
import dev.slohth.cas.util.SkinUtil.toUUIDorThrow
import io.papermc.paper.datacomponent.item.ResolvableProfile
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import org.bukkit.profile.PlayerTextures
import java.util.UUID

class Skin(
    val texture: String,
    val signature: String?
) {

    companion object {

        val CAS_BASE = Skin(
            "ewogICJ0aW1lc3RhbXAiIDogMTY4MzE0MjIyMzYwOSwKICAicHJvZmlsZUlkIiA6ICJjNDdiNWNmNDBkNTU0MWNjYjFiNTE1ZjRiNjA3ZWQzOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJ0YXZvb29oIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzhmYzNhYzk5ZjQzNzRjZDhmZmE0NDU5Mzk2ZmNmMjc2YmE5OTcxM2ZlYWExOWY5MjkwZGY5NTQzZjY3YTQ1MWIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
            "PLIiiL/ivXQV7gQNQeYgy9aJKRdC0c7UsxNKtuxftnUsVbt9caFvbfHfKjrxBlmYyZiT3sNJsILo4M8gbirM7UWd8xG45yMtGJhetc2HXK7PmNW+ZyPBRJIduUWxT5R95ydIf0C7OBIv0u/eU3h5MGyUlzCVgawoSYivfvTak5+C19HukWnnx2nrbAxLbCIsiN3Uf34CN68qhpCkGOPEVlbJHLSlXM5bopJQ7hGeGI8BazXZ1giQ5gLgOivBJv3VWODSE9qL1Cxvdgr2jArOMYpZsEMLlcR9qj7NB91OvfJ7PpXJESLIMZl0Kn9WvjrMOrGh+/cLfj6LY59h74uVGuwvPUv4sAUxd8Dh36YUs7o8gT+ndqEBWp0ozRblMYBIrN2FyzBM6DMmtsLbYYYybRnMOk8XMD6E5p7aqF9QFJwSssKKBjrLJhWVpAjbGseYbrJ527heSWugAa4IgU6Cq9fkyDusKsrkShHha/nEMqHv9yejhTN4mYMghLaQyhqSGjD5mGEFoPXWBj18c4uMGPGTINf7GX0ErpbF5ZJsaboafm6o7UvOcd2tOlJyu6h8QQDqqBFTFkwx2n6Fx4YAqaYh1z3Eg1nIW1bgzsH5Fqb2+FDk6HO+ub6DuQ7A58xTzWjgG3qn2LpLppfLBo9dZudSUxvqQHuyPQ5O5J5QONc="
        )

        fun of(input: String): Skin {
            if (input.length <= 16) return SkinUtil.querySkinData(input)
            return of(input.toUUIDorThrow())
        }

        fun of(uuid: UUID): Skin {
            return SkinUtil.querySkinData(uuid)
        }

        fun Player.getSkin(): Skin {
            val profile = (this as CraftPlayer).profile
            val property = profile.properties.get("textures").first()
            return Skin(property.value, property.signature)
        }

    }

    val originalPlayerUUID: UUID
    val isSignatureRequired: Boolean

    var url: String? = null
        private set
    var skinModel = PlayerTextures.SkinModel.CLASSIC
        private set
    var cape = Cape.NONE
        private set

    init {
        val json = SkinUtil.getSkinDataFromTexture(texture)
        originalPlayerUUID = json.get("profileId").asString.toUUID()
        isSignatureRequired = json.get("signatureRequired").asBoolean

        val metadata = json.getAsJsonObject("textures")
        val skinData = metadata.getAsJsonObject("SKIN")
        val capeData = metadata.getAsJsonObject("CAPE")

        skinData?.let {
            url = it.get("url").asString
            skinModel = if (it.getAsJsonObject("metadata")?.get("model")?.asString == "slim") {
                PlayerTextures.SkinModel.SLIM
            } else PlayerTextures.SkinModel.CLASSIC
        }

        capeData?.let {
            val capeUrl = it.get("url").asString
            cape = Cape.entries.firstOrNull { cape -> cape.url == capeUrl } ?: Cape.NONE
        }
    }

    fun toResolvableProfile(): ResolvableProfile {
        val property = ProfileProperty("textures", texture, signature)
        return ResolvableProfile.resolvableProfile().addProperty(property).build()
    }

}