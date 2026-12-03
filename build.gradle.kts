plugins {
    kotlin("jvm") version "2.4.20"
    application
    jacoco
    id("org.jetbrains.dokka") version "2.2.0"
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
}

group = "ie.setu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("tools.jackson.core:jackson-databind:3.1.4")
    implementation("tools.jackson.module:jackson-module-kotlin:3.1.4")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("ie.setu.MainKt")
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}
tasks.jar {
    manifest {
        attributes["Main-Class"] = "ie.setu.MainKt"
    }

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(
        configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        },
    )
}
tasks.register<Copy>("generateProjectReport") {
    group = "documentation"
    description = "Collects project reports and executable JAR"

    dependsOn("build", "jacocoTestReport", "dokkaGenerate")

    from(layout.buildDirectory.dir("reports")) {
        into("reports")
    }

    from(layout.buildDirectory.dir("dokka")) {
        into("documentation")
    }

    from(layout.buildDirectory.dir("libs")) {
        into("application")
    }

    into(layout.buildDirectory.dir("project-report"))
}
