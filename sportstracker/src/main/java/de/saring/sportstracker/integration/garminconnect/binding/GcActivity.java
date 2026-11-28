package de.saring.sportstracker.integration.garminconnect.binding;

import jakarta.json.bind.annotation.JsonbDateFormat;
import java.time.LocalDateTime;

public record GcActivity(
    // internal Garmin Connect Activity ID
    long activityId,
    // name of the Activity in Garmin Connect
    String activityName,
    // local start date and time without any time zone
    @JsonbDateFormat("yyyy-MM-dd HH:mm:ss") LocalDateTime startTimeLocal,
    // Garmin sport type ID, see [com.garmin.fit.Sport]
    int sportTypeId,
    // distance in meters
    double distance,
    // duration in seconds
    double duration,
    // average speed in m/sec (meters per second)
    double averageSpeed,
    // total burned calories
    double calories,
    // average heart rate (bpm)
    double averageHR,
    // ascent in meters
    double elevationGain,
    // descent in meters
    double elevationLoss) {}
