import java.util.Properties

plugins {
	id("kotlin-conventions")
	id("org.springframework.boot")
}

val servicePackage = "com.manojll.${project.name}"
val dotEnv = Properties().apply {
	rootProject.file(".env").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

dependencies {
	implementation(project(":common"))
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("tools.jackson.module:jackson-module-kotlin")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation(testFixtures(project(":common")))
}

springBoot {
	mainClass = "$servicePackage.${project.name.replaceFirstChar { it.uppercase() }}ApplicationKt"
}

tasks.register<JavaExec>("generateMigrations") {
	group = "database"
	description = "Generates a migration script from the Exposed table definitions."
	classpath = sourceSets.main.get().runtimeClasspath
	mainClass = "$servicePackage.db.MigrationGeneratorKt"
	environment("MIGRATIONS_DIRECTORY", "$projectDir/src/main/resources/db/migrations")
	environment("SERVICE_NAME", project.name)
	dotEnv.stringPropertyNames()
		.filter { System.getenv(it) == null }
		.forEach { environment(it, dotEnv.getProperty(it)) }
}
