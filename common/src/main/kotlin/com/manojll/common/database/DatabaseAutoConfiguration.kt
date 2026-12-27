package com.manojll.common.database

import org.jetbrains.exposed.v1.spring.boot4.autoconfigure.ExposedAutoConfiguration
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.transaction.PlatformTransactionManager

@AutoConfiguration(
	after = [DataSourceAutoConfiguration::class],
	before = [DataSourceTransactionManagerAutoConfiguration::class],
)
@Import(ExposedAutoConfiguration::class)
class DatabaseAutoConfiguration {

	@Bean
	fun migrationRunner(
		transactionManager: PlatformTransactionManager,
		@Value("\${app.db.migration.enabled:true}") enabled: Boolean,
		@Value("\${app.db.migration.scripts:classpath:/db/migrations/*.sql}") scripts: String,
	) = MigrationRunner(transactionManager, enabled, scripts)

}
