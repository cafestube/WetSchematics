import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import io.papermc.paperweight.userdev.attribute.Obfuscation

plugins {
    id("java-library")
    id("com.gradleup.shadow") version "9.5.1"
    id("maven-publish")
}


group = "eu.cafestube"
version = "2.1.0-SNAPSHOT"

val versions = listOf("v1_21_1", "v1_21_3", "v1_21_4", "v1_21_6", "v26_2", "v26_3")

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")

    compileOnly(project(":"))
    implementation(project(":WetSchematicsPaper:versioned"))

}

tasks.named<ShadowJar>("shadowJar") {
    dependsOn(versions.map { ":WetSchematicsPaper:versioned:${it}:build" })
    dependencies {
        versions.forEach {
            include(project(":WetSchematicsPaper:versioned:$it"))
        }
    }
}


java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    withSourcesJar()
}

base {
    archivesName.set("WetSchematicsPaper")
}

configurations {
    apiElements {
        outgoing.artifacts.clear()
        outgoing.artifact(tasks.named("shadowJar"))
    }
    runtimeElements {
        outgoing.artifacts.clear()
        outgoing.artifact(tasks.named("shadowJar"))
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "$group"
            artifactId = "WetSchematicsPaper"
            version = "${project.version}"

            artifact(tasks["shadowJar"])
            artifact(tasks["sourcesJar"])
        }
        repositories {
            maven {
                name = "cafestubeRepository"
                credentials(PasswordCredentials::class)
                url = uri("https://repo.cafestube.net/repository/maven-snapshots/")
            }
        }
    }
}

tasks {
    shadowJar {
        archiveClassifier.set("")
    }
    jar {
        archiveClassifier.set("api-only")
    }
    build {
        dependsOn(shadowJar)
    }
}

tasks.test {
    useJUnitPlatform()
}