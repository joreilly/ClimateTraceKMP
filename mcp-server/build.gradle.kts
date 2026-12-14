plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.shadowPlugin)
    alias(libs.plugins.jib)
    application
}

dependencies {
    implementation(libs.ktor.client.java)
    implementation(libs.mcp.kotlin)
    implementation(libs.koin.core)
    implementation(libs.ktor.server.cio)
    implementation(libs.ktor.server.sse)
//    implementation("ch.qos.logback:logback-classic:1.5.8")
    implementation(projects.composeApp)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

application {
    mainClass = "McpServerKt"
}

// lifecycle desktop jars appear twice (identical files) on the runtime classpath with lifecycle 2.11.0
tasks.distTar { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
tasks.distZip { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
tasks.installDist { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }

tasks.shadowJar {
    archiveFileName.set("serverAll.jar")
    archiveClassifier.set("")
    manifest {
        attributes["Main-Class"] = "McpServerKt"
    }
}

jib {
    // Must be at least composeApp's jvmToolchain version, or the server fails to start
    from.image = "docker.io/library/eclipse-temurin:25"

    to {
        image = "gcr.io/climatetrace-mcp/climatetrace-mcp-server"
    }
    container {
        ports = listOf("8080")
        mainClass = "McpServerKt"
    }
}
