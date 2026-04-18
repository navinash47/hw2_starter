package visualization;

/**
 * Preset ranges for analysis; {@link #CUSTOM_RANGE} uses explicit open/close dates from the UI.
 */
public enum TimeWindowPreset {
  /** Rolling window: today and the prior 29 days (30 calendar days inclusive). */
  LAST_30_DAYS,
  /** Full previous calendar month in the system default locale/timezone context. */
  PREVIOUS_CALENDAR_MONTH,
  /** User-supplied inclusive start/end dates ({@code dd-MM-yyyy}). */
  CUSTOM_RANGE
}
