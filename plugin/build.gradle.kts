plugins {
    id("java")
    id("maven-publish")
}
group = "fr.euphyllia.skyllia"


dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.6-R0.1-SNAPSHOT") { isTransitive = false }
    compileOnly("net.kyori:adventure-text-minimessage:4.26.1")
    compileOnly("net.kyori:adventure-text-serializer-legacy:4.26.1")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("dev.faststats.metrics:bukkit:0.27.0")
    compileOnly(project(":api"))
    compileOnly(project(":database"))
    compileOnly(project(":hook:worldedit"))
    compileOnly(project(":hook:fastasyncworldedit"))
    compileOnly(project(":hook:internalworld"))
    compileOnly(project(":hook:canvas"))
    compileOnly(project(":hook:luminol"))
    compileOnly(project(":hook:essentialsx"))
    compileOnly(project(":hook:luckperms"))
    compileOnly(project(":hook:quickshop"))
    compileOnly(project(":hook:cmi"))
    compileOnly(project(":hook:insights"))

    // NMS Version
    compileOnly(project(":nms:v1_20_R4"))
    compileOnly(project(":nms:v1_21_R1"))
    compileOnly(project(":nms:v1_21_R2"))
    compileOnly(project(":nms:v1_21_R3"))
    compileOnly(project(":nms:v1_21_R4"))
    compileOnly(project(":nms:v1_21_R5"))
    compileOnly(project(":nms:v1_21_R6"))
    compileOnly(project(":nms:v1_21_R7"))
    compileOnly(project(":nms:v26_1"))
    compileOnly(project(":nms:v26_2"))
    compileOnly(project(":nms:v26_3"))
    compileOnly(project(":nms:v26_4"))
}
java.disableAutoTargetJvm()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

publishing {
    publications {
        create<MavenPublication>("gpr") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "Euphyllia-Repo"
            url = uri("https://repo.euphyllia.moe/repository/maven-releases/")
            credentials {
                username = System.getenv("NEXUS_USERNAME") ?: ""
                password = System.getenv("NEXUS_PASSWORD") ?: ""
            }
        }
    }
}