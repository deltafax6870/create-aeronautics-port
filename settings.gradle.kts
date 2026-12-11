pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        exclusiveContent {
            forRepository {
                maven("https://repo.spongepowered.org/repository/maven-public")
            }
            filter {
                includeGroupAndSubgroups("org.spongepowered")
            }
        }
    }
}



rootProject.name = "simulated-project"

include("all-neoforge")
include("simulated:common")
include("simulated:neoforge")
include("aeronautics:common")
include("aeronautics:neoforge")
include("offroad:common")
include("offroad:neoforge")

include("aeronautics-bundled")
