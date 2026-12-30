// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

pluginManagement {
    // Convention plugins shared by :app and the :core modules (quality gates, SDK levels).
    includeBuild("build-logic")
    repositories {
        // Google's mirror of Maven Central goes first: Maven Central limits how much one address downloads
        // and the CI starts empty every time. Every file is checked against verification-metadata.xml.
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        google()
        mavenCentral()
    }
}

rootProject.name = "UltimateTunes"
include(":app")
include(":core:api")
include(":core:library")
include(":core:player")
