plugins {
    id("java")
    id("io.papermc.paperweight.userdev")
}

dependencies {
    paperweight.foliaDevBundle("26.3.build.+")
    compileOnly(project(":api"))
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

configurations.all {
    exclude(group = "net.kyori", module = "adventure-text-serializer-ansi")
}
