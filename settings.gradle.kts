pluginManagement {
	includeBuild("build-logic")
}

dependencyResolutionManagement {
	repositories {
		mavenCentral()
	}
}

rootProject.name = "micro-services"

include("common", "catalog", "inventory")
