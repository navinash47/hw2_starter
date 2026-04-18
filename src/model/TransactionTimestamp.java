package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Parses transaction timestamp strings produced by {@link Transaction} and CSV I/O.
 */
public final class TransactionTimestamp {

  /** Format aligned with {@link Transaction} display timestamps. */
  public static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

  private TransactionTimestamp() {
  }

  /**
   * @param timestamp value from {@link Transaction#getTimestamp()}
   * @return parsed instant
   * @throws DateTimeParseException if the string does not match the expected pattern
   */
  public static LocalDateTime parse(String timestamp) {
    return LocalDateTime.parse(timestamp.trim(), FORMATTER);
  }
}
