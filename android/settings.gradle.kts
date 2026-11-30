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

rootProject.name = "LocalMusic"

include(
    ":app",
    ":core:model",
    ":core:designsystem",
    ":core:database",
    ":core:datastore",
    ":core:media",
    ":core:player",
    ":feature:library",
    ":feature:player",
)

