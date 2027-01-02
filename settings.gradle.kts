pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Check"
include(":app")
include(":lib-commont")
include(":lib-database")
include(":lib-pet")
include(":module-base")
include(":module-target")
include(":module-timer")
include(":module-person")
