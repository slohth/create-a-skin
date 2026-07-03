plugins {
    id("java")
    kotlin("jvm") version "2.2.20"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.19"
    id("com.gradleup.shadow") version "8.3.7" // ShadowJar
    id("xyz.jpenilla.run-paper") version "3.0.2" // Run Paper Server
}

group = "dev.slohth"
version = "dev"

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")

    implementation("io.github.revxrsal:lamp.common:4.0.0-beta.17")
    implementation("io.github.revxrsal:lamp.bukkit:4.0.0-beta.17")

    implementation("com.squareup.okhttp3:okhttp:5.4.0")
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        javaParameters = true
    }
}

tasks {
    shadowJar {
        //minimize()
    }
    build {
        dependsOn(shadowJar)
    }
    processResources {
        filteringCharset = "UTF-8"
    }
    runServer {
        minecraftVersion("1.21.11")
        downloadPlugins {}
    }
}