package de.saring.activityviewer.parser.impl;

import de.saring.activityviewer.core.AVException;
import de.saring.activityviewer.data.AVActivity;
import de.saring.activityviewer.data.ActivityAltitude;
import de.saring.activityviewer.data.ActivityCadence;
import de.saring.activityviewer.data.ActivitySample;
import de.saring.activityviewer.data.ActivitySpeed;
import de.saring.activityviewer.data.ActivityTemperature;
import de.saring.activityviewer.data.HeartRateLimit;
import de.saring.activityviewer.data.Lap;
import de.saring.activityviewer.data.LapAltitude;
import de.saring.activityviewer.data.LapSpeed;
import de.saring.activityviewer.data.LapTemperature;
import de.saring.activityviewer.data.RecordingMode;
import de.saring.activityviewer.parser.AbstractActivityParser;
import de.saring.activityviewer.parser.ActivityParserInfo;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This class implements a parser for the .TUR files which are created with CicloSport HACTronic software.
 *
 * @author Stefan Saring (the C# version was done by Ilja Booij)
 */
public class HAC4TURParser extends AbstractActivityParser {

  /** Informations about this parser. */
  private final ActivityParserInfo info = new ActivityParserInfo("HACTronic", List.of("tur", "TUR"));

  /** String that's always on top of TUR files. */
  private static final String VERSION_HEADER_STRING = "HACtronic - Tour";

  /** Most interesting values can be found on fixed lines (counting from 0.) */
  private interface FilePosition {

    public static final int VERSION_HEADER = 0;
    public static final int START_DATE = 7;
    public static final int START_TIME = 8;
    public static final int NR_OF_LINES_IN_NOTE = 9;
    public static final int DURATION = 11;
    public static final int AVERAGE_SPEED = 15;
    public static final int AVERAGE_HEART_RATE = 19;
    public static final int HR_LIMIT_UPPER = 35;
    public static final int HR_LIMIT_LOWER = 36;
    public static final int ODOMETER = 39;
    public static final int TOTAL_ACTIVITY_TIME = 40;
    public static final int NR_SAMPLES = 53;
    public static final int BEGIN_SAMPLES = 54;
  }

  /** Private inner class which is used for reading samples from the file. */
  private static class Sample {
    private int[] contents = new int[20];
    private int distance = 0;
    private int altitude;
    private int heartRate;
    private int cadence;
    private int temperature;
    private long time;

    /** Construct a new sample with the sample bytes. This will initialize all sample values. */
    public Sample(int[] contents) throws AVException {
      if (contents.length != 20) {
        throw new AVException("Length of a sample should be 20 bytes!");
      }
      this.contents = contents;
      initializeValues();
    }

    /** distance in kilometers */
    public int getDistance() {
      return distance;
    }

    /** altitude in meters */
    public int getAltitude() {
      return altitude;
    }

    /** heart rate */
    public int getHeartRate() {
      return heartRate;
    }

    /** cadence */
    public int getCadence() {
      return cadence;
    }

    /** time */
    public long getTime() {
      return time;
    }

    /** temperature in degrees celcius */
    public int getTemperature() {
      return temperature;
    }

    private void initializeValues() {
      this.distance = calculateDistance();
      this.altitude = calculateAltitude();
      this.heartRate = calculateHeartRate();
      this.cadence = calculateCadence();
      this.temperature = calculateTemperature();
      this.time = calculateTime();
    }

    private long calculateTime() {
      int[] timeBytes = Arrays.copyOfRange(contents, 0, 0 + 4);
      return (timeBytes[0] & 0xff)
          + ((timeBytes[1] << 8) & 0xff00)
          + ((timeBytes[2] << 16) & 0xff0000)
          + ((timeBytes[3] << 24) & 0xff000000);
    }

    private int calculateDistance() {
      int[] distanceBytes = Arrays.copyOfRange(contents, 8, 8 + 4);
      int distance = 0;
      for (int theByte = 0; theByte < distanceBytes.length; theByte++) {
        distance += distanceBytes[theByte] * (int) Math.pow(2, theByte * 8);
      }
      return distance;
    }

    private int calculateAltitude() {
      int[] altitudeBytes = Arrays.copyOfRange(contents, 12, 12 + 2);
      int altitude = 0;
      for (int theByte = 0; theByte < altitudeBytes.length; theByte++) {
        altitude += altitudeBytes[theByte] * (int) Math.pow(2, theByte * 8);
      }
      return altitude;
    }

    private int calculateHeartRate() {
      return contents[14];
    }

    private int calculateCadence() {
      return contents[15];
    }

    private int calculateTemperature() {
      return contents[16];
    }

    @Override
    public String toString() {
      StringBuilder builder = new StringBuilder();
      builder.append("distance = ").append(distance).append(", ");
      builder.append("altitude = ").append(altitude).append(", ");
      builder.append("HR = ").append(heartRate).append(", ");
      builder.append("Cadence = ").append(cadence).append(", ");
      builder.append("Temp = ").append(temperature).append(", ");
      builder.append("Time (seconds) = ").append(time).append(", ");
      return builder.toString();
    }
  }

  private List<String> fileContent;
  private int[] fileContentsBytes;
  private int nrOfLinesInNote;
  private int sampleInterval;

  @Override
  public ActivityParserInfo getInfo() {
    return info;
  }

  @Override
  public AVActivity parseActivity(String filename) throws AVException {

    // read file to array of strings and to array of bytes.
    // we'll need both as the tur file contains both text (header)
    // and binary (samples) information.
    fileContent = readFileToStringList(filename);
    fileContentsBytes = readFileToByteArray(filename);

    // Create a new activity file and give it the right type
    AVActivity activity = new AVActivity(AVActivity.ActivityFileType.HAC4TUR);

    // check the first line to see if we're really dealing with a HAC4 TUR file
    String strVersion = fileContent.get(FilePosition.VERSION_HEADER);
    if (strVersion == null || !strVersion.equals(VERSION_HEADER_STRING)) {
      throw new AVException("Failed to read HAC4 TUR File. Can't find correct header in file");
    }
    activity.setDeviceName(strVersion);

    // get the nr of lines there are in the note. This is important,
    // as this decides were all the following data can be found.
    nrOfLinesInNote = readInteger(FilePosition.NR_OF_LINES_IN_NOTE);
    // set recording mode. For now, just set it to always having recorded
    // speed, cadence, altitude, but not Power.
    RecordingMode recMode = new RecordingMode();
    activity.setRecordingMode(recMode);
    recMode.setHeartRate(true);
    recMode.setSpeed(readFloat(FilePosition.AVERAGE_SPEED + nrOfLinesInNote) > 0.0);
    recMode.setAltitude(true);
    recMode.setPower(false);
    recMode.setTemperature(true);

    // get date and time
    String strDateAndTime = fileContent.get(FilePosition.START_DATE) + "-" + fileContent.get(FilePosition.START_TIME);
    try {
      activity.setDateTime(LocalDateTime.parse(strDateAndTime, DateTimeFormatter.ofPattern("dd.MM.yyy-HH:mm")));
    } catch (Exception e) {
      throw new AVException("Failed to read activity date and time from string '" + strDateAndTime + "'...", e);
    }

    // get duration of activity. The duration is recorded in seconds, so this one is easy.
    activity.setDuration(readInteger(FilePosition.DURATION + nrOfLinesInNote) * 10);

    // get average heart rate
    activity.setHeartRateAVG((short) Math.round(readFloat(FilePosition.AVERAGE_HEART_RATE + nrOfLinesInNote)));

    // odometer
    activity.setOdometer(readInteger(FilePosition.ODOMETER + nrOfLinesInNote));
    // total activity time, the total activity time is recorded in seconds, so this needs to be calculated to minutes.
    activity.setSumActivityTime(readInteger(FilePosition.TOTAL_ACTIVITY_TIME + nrOfLinesInNote) / 60);

    // set recording interval
    sampleInterval = readSampleInterval(FilePosition.BEGIN_SAMPLES + nrOfLinesInNote);
    activity.setRecordingInterval((short) sampleInterval);

    // read all samples
    activity.setSampleList(
        readSamples(FilePosition.NR_SAMPLES + nrOfLinesInNote, FilePosition.BEGIN_SAMPLES + nrOfLinesInNote));

    // now that we have the samples, other values can be calculated.
    activity.setAltitude(calculateAltitudes(activity));
    activity.setCadence(calculateCadence(activity));
    recMode.setCadence(activity.getCadence().getCadenceMax() > 0);
    activity.setSpeed(calculateSpeed(activity));
    activity.setTemperature(calculateTemperature(activity));

    // calculate heartrate limits (only one available in HAC files)
    activity.getHeartRateLimits().add(calculateHeartRate(activity));

    // get lap data
    activity.setLapList(getLaps(activity));

    // we're done :-)
    return activity;
  }

  /** Calculate the altitude information. */
  private ActivityAltitude calculateAltitudes(AVActivity activity) {

    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;
    int ascent = 0;
    long total = 0;
    short prevAlt = Short.MAX_VALUE;

    for (ActivitySample sample : activity.getSampleList()) {
      short alt = sample.getAltitude();

      // update values
      min = Math.min(alt, min);
      max = Math.max(alt, max);
      if (alt > prevAlt) {
        ascent += (alt - prevAlt);
      }
      prevAlt = alt;
      total += alt;
    }

    short altitudeAVG = (short) (total / activity.getSampleList().size());
    return new ActivityAltitude((short) min, altitudeAVG, (short) max, ascent, 0);
  }

  /** Calculates the cadence information. */
  private ActivityCadence calculateCadence(AVActivity activity) {
    int cadenceMax = Integer.MIN_VALUE;
    long total = 0;

    for (ActivitySample sample : activity.getSampleList()) {
      short cadence = sample.getCadence();
      cadenceMax = Math.max(cadence, cadenceMax);
      total += cadence;
    }

    short cadenceAvg = (short) (total / activity.getSampleList().size());
    return new ActivityCadence(cadenceAvg, (short) cadenceMax, null);
  }

  /** Calculates the speed information. */
  private ActivitySpeed calculateSpeed(AVActivity activity) {

    float max = Float.MIN_VALUE;
    int nrMovingIntervals = 0; // nr of intervals bike was moving
    float speedAVG = 0.0f;
    int previousDistance = 0;

    for (ActivitySample sample : activity.getSampleList()) {
      if (sample.getDistance() > previousDistance) {
        nrMovingIntervals++;
        speedAVG = speedAVG + ((sample.getSpeed() - speedAVG) / nrMovingIntervals);
      }
      max = Math.max(max, sample.getSpeed());
      previousDistance = sample.getDistance();
    }

    int sampleCount = activity.getSampleList().size();
    int distance = activity.getSampleList().get(sampleCount - 1).getDistance();
    return new ActivitySpeed(speedAVG, max, distance);
  }

  /** Calculates the temperature information. */
  private ActivityTemperature calculateTemperature(AVActivity activity) {
    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;
    long total = 0;

    for (ActivitySample sample : activity.getSampleList()) {
      min = Math.min(min, sample.getTemperature());
      max = Math.max(max, sample.getTemperature());
      total += sample.getTemperature();
    }

    short avg = (short) (total / activity.getSampleList().size());
    return new ActivityTemperature((short) min, avg, (short) max);
  }

  /** Calculates the heartrate range information. */
  private HeartRateLimit calculateHeartRate(AVActivity activity) throws AVException {

    short upper = (short) readInteger(FilePosition.HR_LIMIT_UPPER + nrOfLinesInNote);
    short lower = (short) readInteger(FilePosition.HR_LIMIT_LOWER + nrOfLinesInNote);
    int max = Integer.MIN_VALUE;

    int intervalsBelow = 0;
    int intervalsBetween = 0;
    int intervalsAbove = 0;

    for (ActivitySample sample : activity.getSampleList()) {
      short hr = sample.getHeartRate();
      max = Math.max(max, hr);

      if (hr < lower) {
        intervalsBelow += 1;
      } else if (hr >= lower && hr <= upper) {
        intervalsBetween += 1;
      } else { // above upper
        intervalsAbove += 1;
      }
    }
    activity.setHeartRateMax((short) max);

    return new HeartRateLimit(
        lower,
        upper,
        intervalsBelow * sampleInterval,
        intervalsBetween * sampleInterval,
        intervalsAbove * sampleInterval,
        true);
  }

  /**
   * Gets the laps from the file. As I don't have any tur files with lap info, I cannot do anything with this yet. Maybe
   * later.. For now I'll just fill a Lap object with values from the complete activity.
   */
  private List<Lap> getLaps(AVActivity activity) {
    ActivitySample lastSample = activity.getSampleList().get(activity.getSampleList().size() - 1);

    Lap lap = new Lap();
    lap.setTimeSplit(activity.getDuration());
    lap.setHeartRateSplit(lastSample.getHeartRate());
    lap.setHeartRateMax(activity.getHeartRateMax());
    lap.setHeartRateAVG(activity.getHeartRateAVG());

    lap.setAltitude(new LapAltitude(lastSample.getAltitude(), activity.getAltitude().getAscent(), 0));

    lap.setSpeed(
        new LapSpeed(
            lastSample.getSpeed(),
            activity.getSpeed().getSpeedAvg(),
            activity.getSpeed().getDistance(),
            lastSample.getCadence()));

    lap.setTemperature(new LapTemperature(lastSample.getTemperature()));

    return List.of(lap);
  }

  /**
   * Returns the sample interval in seconds.
   *
   * @param fpBeginSamples file position at which the sample data begins
   */
  private int readSampleInterval(int fpBeginSamples) throws AVException {

    // find length of all strings to this point
    int lengthUntilSamples = 0;
    for (int i = 0; i < fpBeginSamples; i++) lengthUntilSamples += fileContent.get(i).length() + 1;

    // start reading samples
    int[] firstSampleBytes = Arrays.copyOfRange(fileContentsBytes, lengthUntilSamples, lengthUntilSamples + 20);
    int[] secondSampleBytes = Arrays.copyOfRange(fileContentsBytes, lengthUntilSamples + 20, lengthUntilSamples + 40);
    Sample firstSample = new Sample(firstSampleBytes);
    Sample secondSample = new Sample(secondSampleBytes);
    return (int) (secondSample.getTime() - firstSample.getTime());
  }

  /**
   * Reads the raw sample data. This uses the private inner Sample class for temporary storing the samples. It parses
   * the number of samples and the sample data from the specified file positions.
   *
   * @param fpNrSamples file position for the number of samples
   * @param fpBeginSamples file position for the begin of sample data
   * @return the created list of activity samples
   */
  private List<ActivitySample> readSamples(int fpNrSamples, int fpBeginSamples) throws AVException {

    int nrSamples = readInteger(fpNrSamples);
    // find length of all strings to this point
    int lengthUntilSamples = 0;
    for (int i = 0; i < fpBeginSamples; i++) {
      lengthUntilSamples += fileContent.get(i).length() + 1;
    }

    // start reading samples
    List<Sample> samples = new ArrayList<>();
    for (int i = 0; i < nrSamples; i++) {
      int startFrom = lengthUntilSamples + (i * 20);
      int[] sampleBytes = Arrays.copyOfRange(fileContentsBytes, startFrom, startFrom + 20);
      samples.add(new Sample(sampleBytes));
    }

    List<ActivitySample> eSamples = new ArrayList<>();
    int previousDistance = 0;
    long firstTimestamp = nrSamples > 0 ? samples.get(0).getTime() : 0;

    for (int i = 0; i < nrSamples; i++) {
      Sample sample = samples.get(i);
      ActivitySample eSample = new ActivitySample();
      eSamples.add(eSample);
      eSample.setTimestamp((sample.getTime() - firstTimestamp) * 1000L);
      eSample.setHeartRate((short) sample.getHeartRate());
      eSample.setAltitude((short) sample.getAltitude());
      eSample.setCadence((short) sample.getCadence());
      int distanceDiff = sample.getDistance() - previousDistance;
      previousDistance = sample.getDistance();
      eSample.setDistance(sample.getDistance() * 10);
      eSample.setSpeed(((float) distanceDiff / (float) sampleInterval) * (float) 3.6 * 10f);
      eSample.setTemperature((short) sample.getTemperature());
    }

    return eSamples;
  }

  /** Read a float from the file contents. */
  private float readFloat(int pos) throws AVException {
    try {
      return Float.parseFloat(fileContent.get(pos));
    } catch (Exception e) {
      throw new AVException("Invalid value for float at position " + pos, e);
    }
  }

  /** Read an integer from the file contents. */
  private int readInteger(int pos) throws AVException {
    try {
      return Integer.parseInt(fileContent.get(pos));
    } catch (Exception e) {
      throw new AVException("Invalid value for integer at position " + pos, e);
    }
  }
}
