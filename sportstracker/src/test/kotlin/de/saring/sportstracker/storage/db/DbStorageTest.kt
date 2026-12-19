package de.saring.sportstracker.storage.db

import de.saring.sportstracker.data.Weight
import java.nio.file.Files
import java.sql.DriverManager
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

/**
 * Basic unit tests of the [DbStorage] class (open and close database, basic access, commit). More detailed tests are
 * done implicitly in the Repository tests.
 *
 * @author Stefan Saring
 */
class DbStorageTest : DbStorageTestBase() {

  /** Test database schema version, which also ensures that all schema update files have been executed properly. */
  @Test
  fun testGetSchemaVersion() {
    Assertions.assertEquals(DbStorage.SCHEMA_VERSION, dbStorage.getSchemaVersion())
  }

  /** Basic storage tests for creating a new Weight entity, commit the change and read from database. */
  @Test
  fun testStorage() {

    val weight = Weight(null)
    weight.dateTime = LocalDateTime.now()
    weight.value = 75.0
    weight.comment = "FooBar"

    dbStorage.weightRepository.create(weight)
    dbStorage.commitChanges()

    val weights = dbStorage.weightRepository.readAll()
    Assertions.assertEquals(1, weights.size)
    Assertions.assertEquals(75.0, weights[0].value)
    Assertions.assertEquals("FooBar", weights[0].comment)
  }

    /** Existing databases must keep their activity data when the schema is upgraded from version 2. */
    @Test
    fun testSchemaUpdateFromVersion2() {
        val databaseFile = Files.createTempFile("sportstracker-schema-v2-", ".sqlite")
        val oldConnection = DriverManager.getConnection("jdbc:sqlite:$databaseFile")

        try {
            oldConnection.createStatement().use { statement ->
                statement.executeUpdate(DbStorage::class.java.getResource("/sql/st-schema-001.sql").readText())
                statement.executeUpdate(DbStorage::class.java.getResource("/sql/st-schema-002.sql").readText())
                statement.executeUpdate(
                    "INSERT INTO SPORT_TYPE (ID, NAME, RECORD_DISTANCE, SPEED_MODE, COLOR) " +
                            "VALUES (1, 'Running', 1, 'SPEED', '#000000')",
                )
                statement.executeUpdate("INSERT INTO SPORT_SUBTYPE (ID, SPORT_TYPE_ID, NAME) VALUES (1, 1, 'Road')")
                statement.executeUpdate(
                    "INSERT INTO EXERCISE (ID, DATE_TIME, SPORT_TYPE_ID, SPORT_SUBTYPE_ID, INTENSITY, DURATION, DISTANCE) " +
                            "VALUES (77, '2020-01-02 03:04:05', 1, 1, 'HIGH', 60, 1.5)",
                )
            }
        } finally {
            oldConnection.close()
        }

        val migratedStorage = DbStorage()
        try {
            migratedStorage.openDatabase(databaseFile.toString())
            Assertions.assertEquals(3, migratedStorage.getSchemaVersion())
            val activity = migratedStorage.activityRepository.readById(77)
            Assertions.assertEquals(77, activity.id)
            Assertions.assertEquals(1.5, activity.distance)
        } finally {
            migratedStorage.closeDatabase()
            Files.deleteIfExists(databaseFile)
        }
    }
}
