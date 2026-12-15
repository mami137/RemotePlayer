import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    id("java")
}

val mcVersion = stonecutter.current.version
val projectName = stonecutter.current.project
val isUniversal = projectName.endsWith("-fabric-neoforge")
val loader = if (isUniversal) "fabric-neoforge" else projectName.substringAfterLast("-")

val isFabric = loader == "fabric" || isUniversal
val isNeoForge = loader == "neoforge" || isUniversal
val isForge = loader == "forge"
val isUnobfuscated = stonecutter.eval(mcVersion, ">=26.1")

apply(plugin = if (isUnobfuscated) "dev.architectury.loom-no-remap" else "dev.architectury.loom")

val loom = extensions.getByType<LoomGradleExtensionAPI>()

if (isForge) {
    loom.forge {
        mixinConfig("${property("mod_id")}.mixins.json")
    }
}

fun prop(name: String): String = project.property(name).toString()

val modId = prop("mod_id")
val modName = prop("mod_name")
val modVersion = prop("mod_version")
val modGroup = prop("mod_group")
val modDescription = prop("mod_description")
val modAuthors = prop("mod_authors")
val modLicense = prop("mod_license")

val mcVersionRange = prop("mcVersionRange")
val neoforgeMcVersionRange = if (project.hasProperty("neoforgeMcVersionRange")) prop("neoforgeMcVersionRange") else mcVersionRange
val mcLabel = if (project.hasProperty("mcLabel")) prop("mcLabel") else mcVersion
val architecturyVersion = prop("architecturyVersion")
val architecturyMinVersion = if (project.hasProperty("architecturyMinVersion")) {
    prop("architecturyMinVersion")
} else {
    "${architecturyVersion.substringBefore('.')}.0.0"
}

version = "$mcLabel-$loader"
group = modGroup

base {
    archivesName.set(modId)
}

val javaVersion = when {
    isUnobfuscated -> 25
    stonecutter.eval(mcVersion, ">=1.20.5") -> 21
    else -> 17
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

stonecutter {
    constants["fabric"] = isFabric
    constants["neoforge"] = isNeoForge
    constants["forge"] = isForge
}

repositories {
    mavenCentral()
    maven("https://maven.architectury.dev/")
    maven("https://maven.fabricmc.net/")
    maven("https://maven.neoforged.net/releases/")
    maven("https://maven.minecraftforge.net/")
    maven("https://api.modrinth.com/maven") {
        content {
            includeGroup("maven.modrinth")
        }
    }
}

dependencies {
    "minecraft"("com.mojang:minecraft:$mcVersion")
    if (!isUnobfuscated) {
        "mappings"(loom.officialMojangMappings())
    }

    val modDepCfg = if (isUnobfuscated) "implementation" else "modImplementation"

    if (isUniversal) {
        "neoForge"("net.neoforged:neoforge:${prop("neoforgeVersion")}")
        add(modDepCfg, "dev.architectury:architectury-neoforge:$architecturyVersion")
        "compileOnly"("net.fabricmc:fabric-loader:${prop("fabricLoaderVersion")}")
    } else if (isFabric) {
        add(modDepCfg, "net.fabricmc:fabric-loader:${prop("fabricLoaderVersion")}")
        add(modDepCfg, "net.fabricmc.fabric-api:fabric-api:${prop("fabricApiVersion")}")
        add(modDepCfg, "dev.architectury:architectury-fabric:$architecturyVersion")
    } else if (isNeoForge) {
        "neoForge"("net.neoforged:neoforge:${prop("neoforgeVersion")}")
        add(modDepCfg, "dev.architectury:architectury-neoforge:$architecturyVersion")
    } else if (isForge) {
        "forge"("net.minecraftforge:forge:${prop("forgeVersion")}")
        add(modDepCfg, "dev.architectury:architectury-forge:$architecturyVersion")
    }
}

val usesLegacyModsToml = isForge || (isNeoForge && !isUniversal && stonecutter.eval(mcVersion, "<1.20.5"))
val usesModernNeoForgeToml = isNeoForge && stonecutter.eval(mcVersion, ">=1.20.5")

tasks.processResources {
    val props = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to modVersion,
        "mod_description" to modDescription,
        "mod_authors" to modAuthors,
        "mod_license" to modLicense,
        "mc_version" to mcVersion,
        "mc_version_range" to mcVersionRange,
        "neoforge_mc_version_range" to neoforgeMcVersionRange,
        "architectury_version" to architecturyMinVersion,
        "java_version" to javaVersion.toString(),
        "forge_like_mod_id" to if (isNeoForge) "neoforge" else "forge"
    )
    inputs.properties(props)

    val hasChunkSenderMixins = stonecutter.eval(mcVersion, ">=1.20.2")
    val hasItemStackMixin = stonecutter.eval(mcVersion, "<1.20.5")
    val hasInterpolationMixin = stonecutter.eval(mcVersion, ">=1.21.5")
    inputs.property("hasChunkSenderMixins", hasChunkSenderMixins)
    inputs.property("hasItemStackMixin", hasItemStackMixin)
    inputs.property("hasInterpolationMixin", hasInterpolationMixin)

    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "pack.mcmeta")) {
        expand(props)
    }

    filesMatching("remoteplayer.mixins.json") {
        filter { line ->
            val trimmed = line.trim()
            when {
                !hasChunkSenderMixins && (trimmed.startsWith("\"ChunkMapAccessor\"") || trimmed.startsWith("\"PlayerChunkSenderMixin\"")) -> null
                !hasItemStackMixin && trimmed.startsWith("\"ItemStackMixin\"") -> null
                !hasInterpolationMixin && trimmed.startsWith("\"InterpolationHandlerMixin\"") -> null
                else -> line
            }
        }
    }

    if (!isFabric) exclude("fabric.mod.json")
    if (!usesLegacyModsToml) exclude("META-INF/mods.toml")
    if (!usesModernNeoForgeToml) exclude("META-INF/neoforge.mods.toml")

    when {
        stonecutter.eval(mcVersion, ">=1.21.2") -> {
            exclude("data/$modId/recipes/**")
            exclude("data/$modId/recipe/**")
            filesMatching("data/$modId/recipe_modern/**") {
                path = path.replace("recipe_modern", "recipe")
            }
        }
        stonecutter.eval(mcVersion, ">=1.21") -> {
            exclude("data/$modId/recipes/**")
            exclude("data/$modId/recipe_modern/**")
        }
        stonecutter.eval(mcVersion, ">=1.20.5") -> {
            exclude("data/$modId/recipes/**")
            exclude("data/$modId/recipe_modern/**")
            filesMatching("data/$modId/recipe/**") {
                path = path.replace("data/$modId/recipe/", "data/$modId/recipes/")
            }
        }
        else -> {
            exclude("data/$modId/recipe/**")
            exclude("data/$modId/recipe_modern/**")
        }
    }

    if (stonecutter.eval(mcVersion, "<1.21.4")) {
        exclude("assets/$modId/items/**")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (JavaVersion.current().majorVersion.toInt() >= javaVersion) {
        options.release.set(javaVersion)
    }
}

tasks.withType<Jar>().configureEach {
    exclude("com/terraformersmc/**")
    if (usesLegacyModsToml) {
        manifest {
            attributes("MixinConfigs" to "$modId.mixins.json")
        }
    }
}
