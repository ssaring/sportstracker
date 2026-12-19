package de.saring.sportstracker.integration.garminconnect;

import de.saring.sportstracker.core.STException;
import de.saring.sportstracker.core.STExceptionID;
import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.integration.garminconnect.binding.GcActivity;
import de.saring.util.crypto.SecretHandler;
import jakarta.json.bind.JsonbBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/// Connector service for providing activity data from the users Garmin Connect account using the Garmin Connect
/// Personal API.
public class GarminConnectProvider {

  private static final Logger LOGGER = LoggerFactory.getLogger(GarminConnectProvider.class);
  private static final String API_BASE_URL = "https://personal.connectapi.garmin.com/";
  private static final DateTimeFormatter FILENAME_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");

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

  /// Fetches the latest Activities of the user from Garmin Connect.
  ///
  /// @return List of activities in Garmin Connect (empty when no activities available)
  public List<GcActivity> fetchLatestActivities() throws STException {
    return searchActivities(null);
  }

  /// Searches for the Activity ID of the specified activity in the Garmin Connect account of the user. An activity
  /// matches when the start date and time is exactly the same (date, hour and minute).
  ///
  /// @param activity activity to lookup
  /// @return Activity ID of the specified activity in Garmin Connect, if found
  public Optional<Long> lookupGarminConnectActivityId(Activity activity) throws STException {
    authenticate();

    // query all activities on the same start date (search API does not support date + time)
    var strStartDate = activity.getDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE);
    var pathParams = "startDate=" + strStartDate + "&endDate=" + strStartDate;

    var gcActivities = searchActivities(pathParams);
    var oMatchingGcActivity = lookupActivityByStartDateTime(gcActivities, activity);
    return oMatchingGcActivity.map(GcActivity::activityId);
  }

  /// Downloads the original activity FIT file for the specified activity from the Garmin Connect account of the user.
  ///
  /// @param activity activity in Garmin Connect
  /// @param targetDirectory path of the directory where the downloaded activity file should be stored
  /// @return the downloaded activity file
  public Path downloadActivityFile(GcActivity activity, Path targetDirectory) throws STException {
    authenticate();

    var strUri = API_BASE_URL + "download-service/files/activity/" + activity.activityId();
    var activityFilename = activity.startTimeLocal().format(FILENAME_DATE_FORMATTER) + ".fit";
    var targetActivityFile = targetDirectory.resolve(activityFilename);

    try {
      var request =
          HttpRequest.newBuilder()
              .uri(new URI(strUri))
              .header("Authorization", "Bearer " + accessToken)
              .timeout(Duration.of(10, ChronoUnit.SECONDS))
              .GET()
              .build();

      // response is a ZIP archive containing just the one activity FIT file
      HttpResponse<InputStream> response = httpClient.send(request, BodyHandlers.ofInputStream());
      try (var zipInputStream = new ZipInputStream(response.body())) {
        var status = response.statusCode();
        if (status != 200) {
          throw new IOException("Failed with HTTP status: " + status + "!");
        }

        // extract FIT file from ZIP archive
        ZipEntry entry = zipInputStream.getNextEntry();
        if (entry == null || !entry.getName().toLowerCase(Locale.ROOT).endsWith(".fit")) {
          throw new IOException("Downloaded archive does not contain a FIT file!");
        }

        try {
          // make sure the target directory exists and delete target activity file if it already exists
          Files.createDirectories(targetDirectory);
          Files.deleteIfExists(targetActivityFile);
          Files.copy(zipInputStream, targetActivityFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
          // delete target file on any errors to avoid problems with invalid files
          Files.deleteIfExists(targetActivityFile);
          throw ex;
        }
        return targetActivityFile;
      }
    } catch (Exception e) {
      throw new STException(STExceptionID.GARMIN_CONNECT_DOWNLOAD_ACTIVITY, "Failed to download activity file!", e);
    }
  }

  /// Searches for the latest matching activities in the Garmin Connect account of the user.
  ///
  /// @param searchParams the path parameter with the search query (optional)
  /// @return List of found activities in Garmin Connect (might be empty)
  private List<GcActivity> searchActivities(String searchParams) throws STException {
    authenticate();

    var strUri = API_BASE_URL + "activitylist-service/activities/search/activities";
    if (searchParams != null && !searchParams.isEmpty()) {
      strUri += "?" + searchParams;
    }

    try {
      var request =
          HttpRequest.newBuilder()
              .uri(new URI(strUri))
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
      return gcActivities;
    } catch (Exception e) {
      throw new STException(STExceptionID.GARMIN_CONNECT_SEARCH_ACTIVITY, "Activity search failed!", e);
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
    } catch (Exception e) {
      throw new STException(STExceptionID.GARMIN_CONNECT_AUTHENTICATE, "Authentication failed!", e);
    }
  }

  private Optional<GcActivity> lookupActivityByStartDateTime(List<GcActivity> gcActivities, Activity activity) {
    // compare only the date, hours and minutes (the seconds portion is not entered by the user in ST Activities)
    return gcActivities.stream()
        .filter(gcActivity ->
            gcActivity
                .startTimeLocal()
                .truncatedTo(ChronoUnit.MINUTES)
                .equals(activity.getDateTime().truncatedTo(ChronoUnit.MINUTES)))
        .findAny();
  }
}
