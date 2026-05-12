plugins {
    kotlin("jvm") version "2.3.20"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21" apply false
    id("de.eldoria.plugin-yml.paper") version "0.9.0"
    id("com.gradleup.shadow") version "9.4.1"
}

group = "com.github.mrjimin.kpacket"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    api(project(":api"))
    api(project(":nms:v_26_1"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}

kotlin {
    jvmToolchain(25)
}

subprojects {
    apply {
        plugin("org.jetbrains.kotlin.jvm")
    }

    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    kotlin {
        jvmToolchain(25)
    }
}

paper {
    main = "com.github.mrjimin.kpacket.BukkitKPacketPlugin"
    loader = "com.github.mrjimin.kpacket.BukkitLoader"
    version = project.version.toString()
    name = "naro"
    apiVersion = "1.20"
    authors = listOf("mrjimin")
}

tasks.named("build") {
    dependsOn(shadowJarPlugin)
}

val shadowJarPlugin = tasks.register<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJarPlugin") {
    archiveFileName = "kpacket-${project.version}.jar"
    destinationDirectory.set(file("${project.rootDir}/target"))

    from(sourceSets.main.get().output)
    configurations = listOf(project.configurations.runtimeClasspath.get())

    exclude("kotlin/**", "kotlinx/**")
}