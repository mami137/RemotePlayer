pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.architectury.dev/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.kikugie.dev/releases")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
}

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"

    create(rootProject) {
        // 1.20 - 1.20.1 (Java 17)
        version("1.20.1-fabric", "1.20.1")
        version("1.20.1-forge", "1.20.1")

        // 1.20.2 - 1.20.4 (Java 17 — unified 1.20.2-1.20.4 Fabric & Forge; 1.20.3-1.20.4 NeoForge)
        version("1.20.4-fabric", "1.20.4")
        version("1.20.4-forge", "1.20.4")
        version("1.20.4-neoforge", "1.20.4")

        // 1.20.5 - 1.20.6 (Java 21, DataComponents + CustomPacketPayload)
        version("1.20.6-fabric", "1.20.6")
        version("1.20.6-neoforge", "1.20.6")

        // 1.21 - 1.21.1
        version("1.21.1-fabric", "1.21.1")
        version("1.21.1-neoforge", "1.21.1")

        // 1.21.2 - 1.21.4 (Unified 1.21.2-1.21.4 Fabric & NeoForge!)
        version("1.21.4-fabric", "1.21.4")
        version("1.21.4-neoforge", "1.21.4")

        // 1.21.5
        version("1.21.5-fabric", "1.21.5")
        version("1.21.5-neoforge", "1.21.5")

        // 1.21.6 - 1.21.8
        version("1.21.8-fabric", "1.21.8")
        version("1.21.8-neoforge", "1.21.8")

        // 1.21.9 - 1.21.11 (Unified 1.21.9-1.21.11 Fabric; 1.21.9-1.21.10 & 1.21.11 NeoForge)
        version("1.21.10-neoforge", "1.21.10")
        version("1.21.11-fabric", "1.21.11")
        version("1.21.11-neoforge", "1.21.11")

        // 26.1 - 26.3 (Java 25, Universal Fabric + NeoForge JARs!)
        version("26.1.2-fabric-neoforge", "26.1.2")
        version("26.2-fabric-neoforge", "26.2")
        version("26.3-fabric-neoforge", "26.3")

        vcsVersion = "1.21.11-fabric"
    }
}

rootProject.name = "RemotePlayer"
