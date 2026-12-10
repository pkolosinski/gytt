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

rootProject.name = "gyst"

include(":contract")
include(":server:app")
include(":server:modules:ping")
include(":android:app")
include(":android:modules:ping")
include(":sync-test")
