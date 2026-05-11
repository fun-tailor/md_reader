pluginManagement {
    repositories {
        // 阿里云 Gradle 插件镜像
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        // 阿里云 Google 仓库镜像
        maven("https://maven.aliyun.com/repository/google")
        // 阿里云 Maven Central 镜像
        maven("https://maven.aliyun.com/repository/central")
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 优先使用阿里云镜像
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        maven("https://maven.aliyun.com/repository/public")

        google()
        mavenCentral()
    }
}

rootProject.name = "md_render"
include(":app")
 