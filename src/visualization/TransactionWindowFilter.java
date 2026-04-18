package visualization;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import model.Transaction;
import model.TransactionTimestamp;

/**
 * Filters transactions whose timestamps fall inside a chosen window (testable in isolation).
 */
public final class TransactionWindowFilter {

  private TransactionWindowFilter() {
  }

  /**
   * @param all all model transactions (may be empty)
   * @param preset how the window is derived
   * @param customStart inclusive start when preset is {@link TimeWindowPreset#CUSTOM_RANGE}; otherwise ignored
   * @param customEnd inclusive end when preset is {@link TimeWindowPreset#CUSTOM_RANGE}; otherwise ignored
   * @return transactions with parseable timestamps inside {@code [windowStart, windowEndExclusive)}
   */
  public static List<Transaction> filter(List<Transaction> all, TimeWindowPreset preset,
      LocalDate customStart, LocalDate customEnd) {
    if (all == null) {
      throw new IllegalArgumentException("Transaction list must not be null.");
    }
    LocalDateTime windowStart;
    LocalDateTime windowEndExclusive;
    LocalDate today = LocalDate.now();
    switch (preset) {
      case LAST_30_DAYS:
        windowStart = today.minusDays(29).atStartOfDay();
        windowEndExclusive = today.plusDays(1).atStartOfDay();
        break;
      case PREVIOUS_CALENDAR_MONTH:
        YearMonth ym = YearMonth.from(today).minusMonths(1);
        windowStart = ym.atDay(1).atStartOfDay();
        windowEndExclusive = ym.plusMonths(1).atDay(1).atStartOfDay();
        break;
      case CUSTOM_RANGE:
        if (customStart == null || customEnd == null) {
          throw new IllegalArgumentException("Custom range requires both start and end dates.");
        }
        if (customEnd.isBefore(customStart)) {
          throw new IllegalArgumentException("End date cannot be before start date.");
        }
        windowStart = customStart.atStartOfDay();
        windowEndExclusive = customEnd.plusDays(1).atStartOfDay();
        break;
      default:
        throw new IllegalArgumentException("Unsupported preset: " + preset);
    }
    List<Transaction> out = new ArrayList<>();
    for (Transaction t : all) {
      try {
        LocalDateTime txTime = TransactionTimestamp.parse(t.getTimestamp());
        if (!txTime.isBefore(windowStart) && txTime.isBefore(windowEndExclusive)) {
          out.add(t);
        }
      } catch (DateTimeParseException ignored) {
        // skip rows with unexpected timestamp format
      }
    }
    return out;
  }
}
