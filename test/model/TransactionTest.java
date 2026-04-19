package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

/**
 * Unit tests for {@link Transaction} construction and accessors.
 */
public class TransactionTest {

  /*
   * Test case: constructorStoresAmountCategoryAndTimestamp
   * Preconditions: none.
   * Input / action: new Transaction(10.5, "bills").
   * Expected result: getters return amount and category; timestamp non-null.
   */
  @Test
  public void constructorStoresAmountCategoryAndTimestamp() {
    Transaction t = new Transaction(10.5, "bills");
    assertEquals(10.5, t.getAmount(), 0.001);
    assertEquals("bills", t.getCategory());
    assertNotNull(t.getTimestamp());
  }

  /*
   * Test case: constructorRejectsInvalidAmount
   * Preconditions: none.
   * Input / action: new Transaction(0, "food").
   * Expected result: IllegalArgumentException.
   */
  @Test(expected = IllegalArgumentException.class)
  public void constructorRejectsInvalidAmount() {
    new Transaction(0, "food");
  }

  /*
   * Test case: constructorRejectsAmountAboveMaximum
   * Preconditions: none.
   * Input / action: new Transaction(1000.01, "food").
   * Expected result: IllegalArgumentException (amount validation).
   */
  @Test(expected = IllegalArgumentException.class)
  public void constructorRejectsAmountAboveMaximum() {
    new Transaction(1000.01, "food");
  }

  /*
   * Test case: constructorRejectsNegativeAmount
   * Preconditions: none.
   * Input / action: new Transaction(-1, "food").
   * Expected result: IllegalArgumentException.
   */
  @Test(expected = IllegalArgumentException.class)
  public void constructorRejectsNegativeAmount() {
    new Transaction(-1, "food");
  }

  /*
   * Test case: constructorRejectsInvalidCategory
   * Preconditions: none.
   * Input / action: new Transaction(10, "not-a-category").
   * Expected result: IllegalArgumentException.
   */
  @Test(expected = IllegalArgumentException.class)
  public void constructorRejectsInvalidCategory() {
    new Transaction(10, "not-a-category");
  }

  /*
   * Test case: withTimestampPreservesProvidedTime
   * Preconditions: none.
   * Input / action: Transaction.withTimestamp(5, "other", "01-06-2024 15:30").
   * Expected result: getters match inputs (CSV/rehydrate path).
   */
  @Test
  public void withTimestampPreservesProvidedTime() {
    Transaction t = Transaction.withTimestamp(5, "other", "01-06-2024 15:30");
    assertEquals(5, t.getAmount(), 0.001);
    assertEquals("other", t.getCategory());
    assertEquals("01-06-2024 15:30", t.getTimestamp());
  }
}
