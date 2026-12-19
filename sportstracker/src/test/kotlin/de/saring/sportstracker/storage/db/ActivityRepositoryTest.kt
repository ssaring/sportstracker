package de.saring.sportstracker.storage.db

import de.saring.sportstracker.data.Activity
import de.saring.sportstracker.data.Equipment
import de.saring.sportstracker.data.SportSubType
import de.saring.sportstracker.data.SportType
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

/**
 * Unit tests of the [ActivityRepository] class. The tests are using this repository provided by the [DbStorage] class,
 * this handles also the database connection and schema setup. The create() method is tested automatically during the
 * test data setup.
 *
 * @author Stefan Saring
 */
class ActivityRepositoryTest : DbStorageTestBase() {

  private lateinit var activity1: Activity
  private lateinit var activity2: Activity

  private lateinit var sportTypes: List<SportType>
  private lateinit var sportType1: SportType
  private lateinit var sportType2: SportType

  override fun setUpTestData() {
    // create some sport types first (needed for activities)
    creatSportType("Cycling")
    creatSportType("Running")

    // reload of updated sportType must be done via readAll(), otherwise the sport subtypes and equipments are not
    // loaded
    sportTypes = dbStorage.sportTypeRepository.readAll()
    sportType1 = sportTypes[0]
    sportType2 = sportTypes[1]

    createActivity(sportType1, sportType1.sportSubTypeList.first(), sportType1.equipmentList.first(), "Comment 1")
    createActivity(sportType2, sportType2.sportSubTypeList.first(), sportType2.equipmentList.first(), "Comment 2")

    // reload of created activities must be done via readAll(), otherwise the sport type, subtype and equipment are not
    // loaded
    val activities = dbStorage.activityRepository.readAll(sportTypes)
    activity1 = activities[0]
    activity2 = activities[1]
  }

  /** Test of readAll(): needs to provide all existing activities. */
  @Test
  fun testReadAll() {
    val activities = dbStorage.activityRepository.readAll(sportTypes)
    Assertions.assertEquals(2, activities.size)
  }

  /** Test of readById(): needs to provide a existing activity with proper data. */
  @Test
  fun testReadById() {
    val activity = dbStorage.activityRepository.readById(activity1.id!!)

    Assertions.assertEquals(activity1.id, activity.id)
    Assertions.assertEquals(activity1.dateTime, activity.dateTime)
    Assertions.assertNull(activity.sportType)
    Assertions.assertNull(activity.sportSubType)
    Assertions.assertEquals(activity1.intensity, activity.intensity)
    Assertions.assertEquals(activity1.distance, activity.distance)
    Assertions.assertEquals(activity1.avgSpeed, activity.avgSpeed)
    Assertions.assertEquals(activity1.duration, activity.duration)
    Assertions.assertEquals(activity1.ascent, activity.ascent)
    Assertions.assertEquals(activity1.descent, activity.descent)
    Assertions.assertEquals(activity1.avgHeartRate, activity.avgHeartRate)
    Assertions.assertEquals(activity1.calories, activity.calories)
    Assertions.assertEquals(activity1.hrmFile, activity.hrmFile)
    Assertions.assertNull(activity.equipment)
    Assertions.assertEquals(activity1.comment, activity.comment)
  }

  /** Test of update(): needs to update an existing activity, will be verified by reading the activity. */
  @Test
  fun testUpdate() {
    activity1.sportType = sportType2
    activity1.sportSubType = sportType2.sportSubTypeList.first()
    activity1.distance = 75.123
    activity1.comment = "FooBar"
    activity1.equipment = null
    dbStorage.activityRepository.update(activity1)

    // reload of updated activity must be done via readAll(), otherwise the sport type, subtype and equipment are not
    // loaded
    val activity = dbStorage.activityRepository.readAll(sportTypes).first()
    Assertions.assertEquals(activity1.id, activity.id)
    Assertions.assertEquals(sportType2, activity.sportType)
    Assertions.assertEquals(sportType2.sportSubTypeList.first(), activity.sportSubType)
    Assertions.assertEquals(75.123, activity.distance)
    Assertions.assertEquals("FooBar", activity.comment)
    Assertions.assertNull(activity.equipment)
  }

  /** Test of delete(): needs to delete an existing activity, will be verified by reading all activities. */
  @Test
  fun testDelete() {
    dbStorage.activityRepository.delete(activity1.id!!)

    val activities = dbStorage.activityRepository.readAll(sportTypes)
    Assertions.assertEquals(1, activities.size)
    Assertions.assertEquals(activity2.id, activities[0].id)
  }

  private fun createActivity(
      sportType: SportType,
      sportSubType: SportSubType,
      equipment: Equipment?,
      comment: String?,
  ): Activity {
    val activity = Activity(null)
    activity.dateTime = LocalDateTime.now()
    activity.sportType = sportType
    activity.sportSubType = sportSubType
    activity.intensity = Activity.IntensityType.HIGH
    activity.distance = 120.0
    activity.avgSpeed = 30.0
    activity.duration = 4 * 3600
    activity.ascent = 2222
    activity.descent = 2333
    activity.avgHeartRate = 123
    activity.calories = 2345
    activity.hrmFile = "hrm.fit"
    activity.equipment = equipment
    activity.comment = comment
    return dbStorage.activityRepository.create(activity)
  }
}
