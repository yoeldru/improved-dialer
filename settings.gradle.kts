// נכתב: 2026-11-01 10:40 (שעון ישראל) — חייגן משופר
pluginManagement {
    repositories {
        // נכתב: 2026-12-22 08:45 — מראה של Maven Central (גוגל), כי Maven Central חוסם לפעמים את שרתי GitHub (שגיאה 429)
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // נכתב: 2026-12-22 08:45 — מראה של Maven Central (גוגל), כי Maven Central חוסם לפעמים את שרתי GitHub (שגיאה 429)
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        mavenCentral()
    }
}
rootProject.name = "ImprovedDialer"
include(":app")
