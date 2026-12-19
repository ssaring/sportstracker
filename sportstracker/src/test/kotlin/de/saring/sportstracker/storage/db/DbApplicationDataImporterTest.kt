package de.saring.sportstracker.storage.db

import de.saring.sportstracker.data.*
import java.time.LocalDateTime
import javafx.scene.paint.Color
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Basic unit tests of the data application import feature of the DbStorage and DbApplicationDataImporter class.
 *
 * @author Stefan Saring
 */
class DbApplicationDataImporterTest : DbStorageTestBase() {

  private val sportTypes = SportTypeList()
  private val activities = ActivityList()
  private val notes = NoteList()
  private val weights = WeightList()

  override fun setUpTestData() {
    val sportSubType = SportSubType(1)
    sportSubType.setName("MTB")
    sportSubType.fitId = 8

    val equipment = Equipment(1)
    equipment.setName("Bike 1")

    val sportType = SportType(1)
    sportType.setName("Cycling")
    sportType.color = Color.BLUE
    sportType.fitId = 2
    sportType.sportSubTypeList.set(sportSubType)
    sportType.equipmentList.set(equipment)

    val activity = Activity(1)
    activity.dateTime = LocalDateTime.now()
    activity.sportType = sportType
    activity.sportSubType = sportSubType
    activity.intensity = Activity.IntensityType.HIGH
    activity.distance = 42.0
    activity.avgSpeed = 20.0
    activity.duration = 7600
    activity.ascent = 321
    activity.descent = 333
    activity.hrmFile = "FooBar.fit"
    activity.comment = "Foo Bar"

    val note = Note(1)
    note.dateTime = LocalDateTime.now()
    note.comment = "Some comment..."

    val weight = Weight(1)
    weight.value = 123.4
    weight.dateTime = LocalDateTime.now()
    weight.comment = "Some other comment..."

    sportTypes.set(sportType)
    activities.set(activity)
    notes.set(note)
    weights.set(weight)
  }

  /**
   * Test of method importExistingApplicationData(): All specified application data must be imported successfully to the
   * SQLite database storage. The test verifies the import by checking the database content afterwards.
   */
  @Test
  fun testImportApplicationData() {
    dbStorage.importExistingApplicationData(sportTypes, activities, notes, weights)

    val sportTypes = dbStorage.sportTypeRepository.readAll()
    assertEquals(1, sportTypes.size)
    assertEquals("Cycling", sportTypes[0].getName())
    assertEquals(Color.BLUE, sportTypes[0].color)

    assertEquals(1, sportTypes[0].sportSubTypeList.size())
    assertEquals(1, sportTypes[0].sportSubTypeList.getAt(0).id)
    assertEquals("MTB", sportTypes[0].sportSubTypeList.getAt(0).getName())

    assertEquals(1, sportTypes[0].equipmentList.size())
    assertEquals(1, sportTypes[0].equipmentList.getAt(0).id)
    assertEquals("Bike 1", sportTypes[0].equipmentList.getAt(0).getName())

    val activities = dbStorage.activityRepository.readAll(sportTypes)
    assertEquals(1, activities.size)
    assertEquals(1, activities[0].sportType.id)
    assertEquals(1, activities[0].sportSubType.id)
    assertEquals(42.0, activities[0].distance)
    assertEquals(20.0, activities[0].avgSpeed)

    val notes = dbStorage.noteRepository.readAll(sportTypes)
    assertEquals(1, notes.size)
    assertEquals("Some comment...", notes[0].comment)

    val weights = dbStorage.weightRepository.readAll()
    assertEquals(1, weights.size)
    assertEquals(123.4, weights[0].value)
    assertEquals("Some other comment...", weights[0].comment)
  }
}
