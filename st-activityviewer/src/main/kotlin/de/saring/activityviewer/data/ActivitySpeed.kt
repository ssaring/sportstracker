package de.saring.activityviewer.data

/**
 * This class stores the speed summary of a recorded activity.
 *
 * @property speedAvg Average speed of activity (in km/h).
 * @property speedMax Maximum speed of activity (in km/h).
 * @property distance Distance of activity (in meters).
 * @author Stefan Saring
 */
data class ActivitySpeed(
    var speedAvg: Float,
    var speedMax: Float,
    var distance: Int,
)
