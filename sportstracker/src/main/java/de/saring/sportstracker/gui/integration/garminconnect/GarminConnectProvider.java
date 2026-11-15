package de.saring.sportstracker.gui.integration.garminconnect;

import de.saring.sportstracker.core.STException;
import de.saring.sportstracker.core.STExceptionID;
import de.saring.sportstracker.data.Exercise;
import de.saring.sportstracker.gui.integration.garminconnect.binding.GcActivity;
import de.saring.util.crypto.SecretHandler;
import jakarta.json.bind.JsonbBuilder;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/// Connector service for providing activity data from the users Garmin Connect account using the Garmin Connect
/// Personal API.
public class GarminConnectProvider {

  private static final Logger LOGGER = LoggerFactory.getLogger(GarminConnectProvider.class);
  private static final String API_BASE_URL = "https://personal.connectapi.garmin.com/";

  private final String personalApiKeyEncrypted;
  private String accessToken;
  private LocalDateTime accessTokenExpires;

  private final HttpClient httpClient;

  public GarminConnectProvider(String personalApiKeyEncrypted) {
    this.personalApiKeyEncrypted = personalApiKeyEncrypted;
    this.httpClient = HttpClient.newHttpClient();
  }

  public String getPersonalApiKeyEncrypted() {
    return personalApiKeyEncrypted;
  }

  /// Searches for the Activity ID of the specified exercise in the Garmin Connect account of the user. An activity
  /// matches when the start date and time is exactly the same (date, hour and minute).
  ///
  /// @param exercise exercise to lookup
  /// @return Activity ID of the specified exercise in Garmin Connect, if found
  public Optional<Long> lookupGarminConnectActivityId(Exercise exercise) throws STException {
    LOGGER.info("Looking up activity for Exercise {}", exercise.getId());
    authenticate();

    // query all activities on the same start date (search API does not support date + time)
    var strStartDate = exercise.getDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE);
    // Garmin API returns dateTime values in format "yyyy-MM-dd HH:mm:ss" => seconds needs to be ignored
    var strStartDateTime = exercise.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    var pathParams = "?startDate=" + strStartDate + "&endDate=" + strStartDate;

    try {
      var request =
          HttpRequest.newBuilder()
              .uri(new URI(API_BASE_URL + "activitylist-service/activities/search/activities" + pathParams))
              .header("Authorization", "Bearer " + accessToken)
              .timeout(Duration.of(10, ChronoUnit.SECONDS))
              .GET()
              .build();

      HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
      var status = response.statusCode();
      if (status != 200) {
        throw new Exception("Failed with HTTP status: " + status + "!");
      }

      var jsonResponse = response.body();
      var jsonb = JsonbBuilder.create();
      List<GcActivity> gcActivities =
          jsonb.fromJson(jsonResponse, new ArrayList<GcActivity>() {}.getClass().getGenericSuperclass());

      var oMatchingGcActivity = lookupActivityByStartDateTime(gcActivities, exercise);
      return oMatchingGcActivity.map(GcActivity::activityId);
    } catch (Exception e) {
      throw new STException(STExceptionID.GARMIN_CONNECT_LOOKUP_ACTIVITY, "Activity lookup failed!", e);
    }
  }

  private void authenticate() throws STException {
    // no new authentication needed when access token is given and not expired
    if (accessToken != null && accessTokenExpires != null && accessTokenExpires.isAfter(LocalDateTime.now())) {
      LOGGER.info("Already authenticated");
      return;
    }

    try {
      LOGGER.info("Getting authentication access token");
      var personalApiKey = SecretHandler.decrypt(personalApiKeyEncrypted);
      var request =
          HttpRequest.newBuilder()
              .uri(new URI(API_BASE_URL + "personalapitoken-service/personal-api/personal-api-key/token"))
              .header("Authorization", "ApiKey " + personalApiKey)
              .timeout(Duration.of(10, ChronoUnit.SECONDS))
              .POST(HttpRequest.BodyPublishers.noBody())
              .build();

      HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
      var status = response.statusCode();
      if (status != 200) {
        throw new Exception("Failed with HTTP status: " + status + "!");
      }

      // access token is valid for 24 hours => compute safe expiration date for renewal
      this.accessToken = response.body();
      this.accessTokenExpires = LocalDateTime.now().plus(Duration.of(23, ChronoUnit.HOURS));
      LOGGER.info("Successfully authenticated");
    } catch (Exception e) {
      throw new STException(STExceptionID.GARMIN_CONNECT_AUTHENTICATE, "Authentication failed!", e);
    }
  }

  private Optional<GcActivity> lookupActivityByStartDateTime(List<GcActivity> gcActivities, Exercise exercise) {
    // compare only the date, hours and minutes (the seconds portion is not entered by the user in ST Exercises)
    return gcActivities.stream()
        .filter(gcActivity ->
            gcActivity
                .startTimeLocal()
                .truncatedTo(ChronoUnit.MINUTES)
                .equals(exercise.getDateTime().truncatedTo(ChronoUnit.MINUTES)))
        .findAny();
  }
}
