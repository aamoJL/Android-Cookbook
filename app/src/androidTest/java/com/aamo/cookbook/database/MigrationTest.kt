@file:Suppress("HardCodedStringLiteral")

package com.aamo.cookbook.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.room3.testing.MigrationTestHelper
import androidx.room3.useReaderConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class MigrationTest {
  private val testDB = "migration-test"

  private val instrumentation = InstrumentationRegistry.getInstrumentation()
  private val migrations: Array<Migration> = emptyArray()

  @get:Rule val helper: MigrationTestHelper = MigrationTestHelper(
    instrumentation = InstrumentationRegistry.getInstrumentation(),
    databaseClass = RecipeDatabase::class,
    driver = AndroidSQLiteDriver(),
    file = instrumentation.targetContext.getDatabasePath(testDB)
  )

  @Test
  @Throws(IOException::class)
  fun migrateAll() = runTest {
    val context: Context = ApplicationProvider.getApplicationContext()
    context.deleteDatabase(testDB)

    // Create earliest version of the database.
    helper.createDatabase(1).apply {
      close()
    }

    val db = Room.databaseBuilder<RecipeDatabase>(instrumentation.targetContext, testDB)
      .setDriver(AndroidSQLiteDriver()).addMigrations(*migrations).build()

    db.useReaderConnection { _ ->
      // Perform additional validation
    }

    db.close()
  }
}