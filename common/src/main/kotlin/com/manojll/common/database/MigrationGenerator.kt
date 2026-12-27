package com.manojll.common.database

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.migration.jdbc.MigrationUtils
import java.io.File

fun generateMigrations(vararg tables: Table) {
	val prefix = "${env("SERVICE_NAME").uppercase()}_DB"
	val database = Database.connect(
		url = "jdbc:mysql://${env("${prefix}_HOST")}:${env("${prefix}_PORT")}/${env("${prefix}_NAME")}",
		user = env("${prefix}_USERNAME"),
		password = env("${prefix}_PASSWORD"),
	)
	val statements = transaction(database) {
		MigrationUtils.statementsRequiredForDatabaseMigration(*tables, withLogs = false)
	}
	if (statements.isEmpty()) {
		println("No schema changes found.")
		return
	}

	val file = File(env("MIGRATIONS_DIRECTORY"), "${System.currentTimeMillis()}_migration.sql")
	file.parentFile.mkdirs()
	file.writeText(statements.joinToString(separator = "\n", postfix = "\n") { "${it.trimEnd(';')};" })
	println("Generated ${file.path}")
}

private fun env(name: String) = System.getenv(name) ?: error("Missing env variable $name")
