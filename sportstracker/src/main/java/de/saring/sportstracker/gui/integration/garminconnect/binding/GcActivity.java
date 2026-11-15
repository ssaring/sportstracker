package de.saring.sportstracker.gui.integration.garminconnect.binding;

import jakarta.json.bind.annotation.JsonbDateFormat;
import java.time.LocalDateTime;

public record GcActivity(
    // internal Garmin Connect Activity ID
    long activityId,
    // name of the Activity in Garmin Connect
    String activityName,
    @JsonbDateFormat("yyyy-MM-dd HH:mm:ss") LocalDateTime startTimeLocal) {}
