plugins {
	id("kotlin-conventions")
	`java-library`
	`java-test-fixtures`
}

dependencies {
	api(libs.exposed.spring.boot.starter)
	api(libs.exposed.jdbc)
	api(libs.exposed.java.time)
	implementation(libs.exposed.migration.jdbc)
	runtimeOnly("com.mysql:mysql-connector-j")

	testFixturesApi("org.springframework.boot:spring-boot-starter-test")
	testFixturesApi("org.springframework.boot:spring-boot-testcontainers")
	testFixturesApi("org.testcontainers:testcontainers-mysql")
}
