package com.taeheum.riftarchive.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RiftDatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        RiftDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test fun migrateOneToTwoCreatesPlayersTable() {
        helper.createDatabase("migration-test", 1).close()
        helper.runMigrationsAndValidate(
            "migration-test",
            2,
            true,
            RiftDatabase.MIGRATION_1_2,
        ).query("SELECT * FROM players").close()
    }
}
