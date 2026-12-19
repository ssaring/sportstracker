package de.saring.sportstracker.storage.db

import de.saring.sportstracker.core.STException
import de.saring.sportstracker.core.STExceptionID
import de.saring.sportstracker.data.Activity
import de.saring.sportstracker.data.SportType
import de.saring.sportstracker.storage.db.RepositoryUtil.getEquipmentById
import de.saring.sportstracker.storage.db.RepositoryUtil.getIntegerOrNull
import de.saring.sportstracker.storage.db.RepositoryUtil.getLongOrNull
import de.saring.sportstracker.storage.db.RepositoryUtil.getSportSubTypeById
import de.saring.sportstracker.storage.db.RepositoryUtil.getSportTypeById
import de.saring.util.Date310Utils.dateToLocalDateTime
import java.lang.UnsupportedOperationException
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Statement
import java.sql.Types
import java.util.logging.Logger

/**
 * Database repository for the Activity data.
 *
 * @property connection database connection
 * @author Stefan Saring
 */
class ActivityRepository(
    connection: Connection,
) : AbstractRepository<Activity>(connection) {

  @Throws(STException::class)
  fun readAll(sportTypes: List<SportType>): List<Activity> {
    logger.info("Reading all Activities")
    val activities = ArrayList<Activity>()

    try {
      connection.prepareStatement("SELECT * FROM ACTIVITY").use { statement ->
        val rs = statement.executeQuery()
        while (rs.next()) {
          val activity = readFromResultSet(rs)

          val sportType = getSportTypeById(sportTypes, rs.getLong("SPORT_TYPE_ID"))
          activity.sportType = sportType
          activity.sportSubType = getSportSubTypeById(sportType, rs.getLong("SPORT_SUBTYPE_ID"))

          val equipmentID = getLongOrNull(rs, "EQUIPMENT_ID")
          activity.equipment = if (equipmentID == null) null else getEquipmentById(sportType, equipmentID)
          activities.add(activity)
        }
      }
    } catch (e: SQLException) {
      throw STException(STExceptionID.DBSTORAGE_READ_ALL, "Failed to read all Activities!", e)
    }
    return activities
  }

  override fun readAll(): List<Activity> {
    throw UnsupportedOperationException("Use readAll(List<SportType>) for reading all Activities!")
  }

  override val entityName = "Activity"

  override val tableName = "ACTIVITY"

  override val logger: Logger = Logger.getLogger(ActivityRepository::class.java.name)

  override fun readFromResultSet(rs: ResultSet): Activity {
    val activity = Activity(rs.getLong("ID"))
    activity.dateTime = dateToLocalDateTime(rs.getDate("DATE_TIME"))
    activity.intensity = Activity.IntensityType.valueOf(rs.getString("INTENSITY"))
    activity.duration = rs.getInt("DURATION")
    activity.distance = rs.getDouble("DISTANCE")
    activity.avgSpeed = rs.getDouble("AVG_SPEED")
    activity.avgHeartRate = getIntegerOrNull(rs, "AVG_HEARTRATE")
    activity.ascent = getIntegerOrNull(rs, "ASCENT")
    activity.descent = getIntegerOrNull(rs, "DESCENT")
    activity.calories = getIntegerOrNull(rs, "CALORIES")
    activity.hrmFile = rs.getString("HRM_FILE")
    activity.comment = rs.getString("COMMENT")
    return activity
  }

  override fun executeCreate(entry: Activity): Activity {
    connection
        .prepareStatement(
            "INSERT INTO ACTIVITY " +
                "(DATE_TIME, SPORT_TYPE_ID, SPORT_SUBTYPE_ID, INTENSITY, DURATION, DISTANCE, AVG_SPEED, " +
                "AVG_HEARTRATE, ASCENT, DESCENT, CALORIES, HRM_FILE, EQUIPMENT_ID, COMMENT) VALUES " +
                "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING ID",
            Statement.RETURN_GENERATED_KEYS,
        )
        .use { statement ->
          statement.setString(1, RepositoryUtil.dateTimeToString(entry.dateTime))
          statement.setLong(2, entry.sportType.id!!)
          statement.setLong(3, entry.sportSubType.id!!)
          statement.setString(4, entry.intensity.name)
          statement.setInt(5, entry.duration)
          statement.setDouble(6, entry.distance)
          statement.setDouble(7, entry.avgSpeed)
          statement.setObject(8, entry.avgHeartRate, Types.INTEGER)
          statement.setObject(9, entry.ascent, Types.INTEGER)
          statement.setObject(10, entry.descent, Types.INTEGER)
          statement.setObject(11, entry.calories, Types.INTEGER)
          statement.setString(12, entry.hrmFile)
          statement.setObject(13, entry.equipment?.id, Types.INTEGER)
          statement.setString(14, entry.comment)
          statement.execute()

          val activityId = statement.resultSet.getLong(1)
          return readById(activityId)
        }
  }

  override fun executeUpdate(entry: Activity) {
    connection
        .prepareStatement(
            "UPDATE ACTIVITY SET " +
                "DATE_TIME = ?, SPORT_TYPE_ID = ?, SPORT_SUBTYPE_ID = ?, INTENSITY = ?, DURATION = ?, " +
                "DISTANCE = ?, AVG_SPEED = ?, AVG_HEARTRATE = ?, ASCENT = ?, DESCENT = ?, " +
                "CALORIES = ?, HRM_FILE = ?, EQUIPMENT_ID = ?, COMMENT = ? WHERE ID = ?",
        )
        .use { statement ->
          statement.setString(1, RepositoryUtil.dateTimeToString(entry.dateTime))
          statement.setLong(2, entry.sportType.id!!)
          statement.setLong(3, entry.sportSubType.id!!)
          statement.setString(4, entry.intensity.name)
          statement.setInt(5, entry.duration)
          statement.setDouble(6, entry.distance)
          statement.setDouble(7, entry.avgSpeed)
          statement.setObject(8, entry.avgHeartRate, Types.INTEGER)
          statement.setObject(9, entry.ascent, Types.INTEGER)
          statement.setObject(10, entry.descent, Types.INTEGER)
          statement.setObject(11, entry.calories, Types.INTEGER)
          statement.setString(12, entry.hrmFile)
          statement.setObject(13, entry.equipment?.id, Types.INTEGER)
          statement.setString(14, entry.comment)
          statement.setLong(15, entry.id!!)
          statement.executeUpdate()
        }
  }
}
