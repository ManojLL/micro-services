package com.manojll.common.database

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.core.io.Resource
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import org.springframework.jdbc.datasource.init.ScriptUtils
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.security.MessageDigest
import java.sql.Connection

// MySQL commits after every DDL statement, so a script that fails halfway is not rolled back.
@Order(1)
class MigrationRunner(
	transactionManager: PlatformTransactionManager,
	private val enabled: Boolean,
	private val scripts: String,
) : ApplicationRunner {

	private val log = LoggerFactory.getLogger(javaClass)
	private val transaction = TransactionTemplate(transactionManager)

	override fun run(args: ApplicationArguments) {
		if (!enabled) {
			log.info("Database migration is disabled")
			return
		}
		transaction.executeWithoutResult { SchemaUtils.create(MigrationTable) }
		PathMatchingResourcePatternResolver().getResources(scripts)
			.sortedBy { it.filename }
			.forEach { script -> transaction.executeWithoutResult { apply(script) } }
	}

	private fun apply(script: Resource) {
		val name = checkNotNull(script.filename)
		val hash = sha256(script.contentAsByteArray)
		val previous = MigrationTable.selectAll().where { MigrationTable.fileName eq name }.singleOrNull()

		if (previous != null) {
			check(previous[MigrationTable.hash] == hash) {
				"Migration '$name' was changed after it was applied. Restore it and generate a new migration instead."
			}
			return
		}

		ScriptUtils.executeSqlScript(TransactionManager.current().connection.connection as Connection, script)
		MigrationTable.insert {
			it[fileName] = name
			it[this.hash] = hash
		}
		log.info("Applied migration {}", name)
	}

	private fun sha256(content: ByteArray) =
		MessageDigest.getInstance("SHA-256").digest(content).joinToString("") { "%02x".format(it) }

}
