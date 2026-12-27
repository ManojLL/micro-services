package com.manojll.common.database

import com.manojll.common.test.TestcontainersConfiguration
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Import(TestcontainersConfiguration::class)
@SpringBootTest(properties = ["app.db.migration.scripts=classpath:/db/test-migrations/*.sql"])
@Transactional
class MigrationRunnerTests(@Autowired private val runner: MigrationRunner) {

	@Test
	fun `applies each migration only once`() {
		val afterStartup = appliedFiles()

		runner.run(DefaultApplicationArguments())

		assertEquals(listOf("1_migration.sql"), afterStartup)
		assertEquals(afterStartup, appliedFiles())
	}

	@Test
	fun `refuses a migration that was edited after it was applied`() {
		MigrationTable.update { it[hash] = "different" }

		assertFailsWith<IllegalStateException> { runner.run(DefaultApplicationArguments()) }
	}

	private fun appliedFiles() = MigrationTable.selectAll().map { it[MigrationTable.fileName] }

	@SpringBootApplication
	class TestApplication

}
