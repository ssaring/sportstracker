package de.saring.activityviewer.data

/**
 * This class stores the cadence summary of a recorded activity.
 *
 * @property cadenceAvg Average cadence of activity (rpm)
 * @property cadenceMax Maximum cadence of activity (rpm)
 * @property cadenceTotal Total cycles of activity recorded (optional).
 * @author Stefan Saring
 */
data class ActivityCadence(
    var cadenceAvg: Short,
    var cadenceMax: Short,
    var cyclesTotal: Long? = null,
)
