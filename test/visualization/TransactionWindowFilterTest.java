package visualization;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import model.Transaction;

public class TransactionWindowFilterTest {

  /*
   * Test case: customRangeIncludesBoundaryDays
   * Preconditions: three transactions with known timestamps.
   * Input / action: CUSTOM_RANGE Jan 1–31, 2024.
   * Expected result: two transactions inside window.
   */
  @Test
  public void customRangeIncludesBoundaryDays() {
    Transaction a = Transaction.withTimestamp(10, "food", "05-01-2024 10:00");
    Transaction b = Transaction.withTimestamp(20, "travel", "10-01-2024 12:00");
    Transaction c = Transaction.withTimestamp(5, "food", "15-02-2024 08:00");
    List<Transaction> all = Arrays.asList(a, b, c);
    LocalDate start = LocalDate.of(2024, 1, 1);
    LocalDate end = LocalDate.of(2024, 1, 31);
    List<Transaction> out = TransactionWindowFilter.filter(all, TimeWindowPreset.CUSTOM_RANGE, start, end);
    assertEquals(2, out.size());
    assertTrue(out.contains(a));
    assertTrue(out.contains(b));
  }

  /*
   * Test case: customRangeExcludesOutside
   * Preconditions: one transaction in March.
   * Input / action: filter to January 2024 only.
   * Expected result: empty list.
   */
  @Test
  public void customRangeExcludesOutside() {
    Transaction x = Transaction.withTimestamp(1, "other", "01-03-2024 00:00");
    List<Transaction> out = TransactionWindowFilter.filter(
        Collections.singletonList(x),
        TimeWindowPreset.CUSTOM_RANGE,
        LocalDate.of(2024, 1, 1),
        LocalDate.of(2024, 1, 31));
    assertTrue(out.isEmpty());
  }

  /*
   * Test case: emptyInputYieldsEmptyOutput
   * Preconditions: empty transaction list.
   * Input / action: LAST_30_DAYS filter.
   * Expected result: empty list.
   */
  @Test
  public void emptyInputYieldsEmptyOutput() {
    assertTrue(TransactionWindowFilter.filter(
        Collections.emptyList(),
        TimeWindowPreset.LAST_30_DAYS,
        null,
        null).isEmpty());
  }
}
