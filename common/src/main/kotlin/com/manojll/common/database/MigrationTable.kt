package com.manojll.common.database

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.timestamp

object MigrationTable : LongIdTable("_db_migrations") {
	val fileName = varchar("file_name", 255).uniqueIndex()
	val hash = varchar("hash", 64)
	val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
}
