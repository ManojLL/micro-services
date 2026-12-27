package com.manojll.inventory.db

import com.manojll.common.database.generateMigrations
import org.jetbrains.exposed.v1.core.Table

private val tables = arrayOf<Table>()

fun main() = generateMigrations(*tables)
