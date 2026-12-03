rootProject.name = "WetSchematics"

buildscript {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
    dependencies {
        classpath("io.papermc.paperweight.userdev:io.papermc.paperweight.userdev.gradle.plugin:2.0.0-SNAPSHOT")
    }
}


include("WetSchematicsPaper")
project(":WetSchematicsPaper").projectDir = file("paper")

val versions = listOf("v1_21_1", "v1_21_3", "v1_21_4", "v1_21_6", "v26_2", "v26_3")
include("WetSchematicsPaper:versioned")
project(":WetSchematicsPaper:versioned").projectDir = file("paper/versioned")

versions.forEach {
    include("WetSchematicsPaper:versioned:$it")
    project(":WetSchematicsPaper:versioned:$it").projectDir = file("paper/versioned/$it")
}