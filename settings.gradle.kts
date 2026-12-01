pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "wildcard-prompt"

include(":wildcard-core")
include(":wildcard-jinja")
include(":wildcard-attention")
include(":wildcard-cli")
