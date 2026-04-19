package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for {@link ExpenseTrackerModel} list and total behavior.
 */
public class ExpenseTrackerModelTest {

  private ExpenseTrackerModel model;

  @Before
  public void setup() {
    model = new ExpenseTrackerModel();
  }

  /*
   * Test case: getTransactionsReturnsBackingList
   * Preconditions: empty model.
   * Input / action: add one transaction; read getTransactions().
   * Expected result: backing list contains the same transaction reference.
   */
  @Test
  public void getTransactionsReturnsBackingList() {
    assertEquals(0, model.getTransactions().size());
    Transaction t = new Transaction(3, "food");
    model.addTransaction(t);
    assertSame(t, model.getTransactions().get(0));
    assertEquals(1, model.getTransactions().size());
  }

  /*
   * Test case: totalCostEmptyListIsZero
   * Preconditions: no transactions.
   * Input / action: computeTransactionsTotalCost().
   * Expected result: 0.0.
   */
  @Test
  public void totalCostEmptyListIsZero() {
    assertEquals(0.0, model.computeTransactionsTotalCost(), 0.001);
  }

  /*
   * Test case: removeInvalidIndexReturnsFalse
   * Preconditions: empty transaction list.
   * Input / action: removeTransaction(0).
   * Expected result: false; list remains empty.
   */
  @Test
  public void removeInvalidIndexReturnsFalse() {
    assertFalse(model.removeTransaction(0));
    assertEquals(0, model.getTransactions().size());
  }

  /*
   * Test case: removeNegativeIndexReturnsFalse
   * Preconditions: one transaction in list.
   * Input / action: removeTransaction(-1).
   * Expected result: false; list unchanged.
   */
  @Test
  public void removeNegativeIndexReturnsFalse() {
    model.addTransaction(new Transaction(1, "food"));
    assertFalse(model.removeTransaction(-1));
    assertEquals(1, model.getTransactions().size());
  }

  /*
   * Test case: removeIndexEqualToSizeReturnsFalse
   * Preconditions: two transactions.
   * Input / action: removeTransaction(2).
   * Expected result: false (valid indices are 0 and 1).
   */
  @Test
  public void removeIndexEqualToSizeReturnsFalse() {
    model.addTransaction(new Transaction(1, "food"));
    model.addTransaction(new Transaction(2, "food"));
    assertFalse(model.removeTransaction(2));
    assertEquals(2, model.getTransactions().size());
  }

  /*
   * Test case: removeLastElementSucceeds
   * Preconditions: two transactions.
   * Input / action: removeTransaction(1).
   * Expected result: true; one item remains.
   */
  @Test
  public void removeLastElementSucceeds() {
    model.addTransaction(new Transaction(1, "food"));
    model.addTransaction(new Transaction(2, "travel"));
    assertTrue(model.removeTransaction(1));
    assertEquals(1, model.getTransactions().size());
    assertEquals(1.0, model.getTransactions().get(0).getAmount(), 0.001);
  }

  /*
   * Test case: removeOnlyElementSucceeds
   * Preconditions: one transaction.
   * Input / action: removeTransaction(0).
   * Expected result: true; list empty; total 0.
   */
  @Test
  public void removeOnlyElementSucceeds() {
    model.addTransaction(new Transaction(9, "other"));
    assertTrue(model.removeTransaction(0));
    assertEquals(0, model.getTransactions().size());
    assertEquals(0.0, model.computeTransactionsTotalCost(), 0.001);
  }

  /*
   * Test case: totalCostSumsMultipleTransactions
   * Preconditions: empty model.
   * Input / action: add 10 + 20 + 5; call computeTransactionsTotalCost().
   * Expected result: 35.0.
   */
  @Test
  public void totalCostSumsMultipleTransactions() {
    model.addTransaction(new Transaction(10, "food"));
    model.addTransaction(new Transaction(20, "travel"));
    model.addTransaction(new Transaction(5, "other"));
    assertEquals(35.0, model.computeTransactionsTotalCost(), 0.001);
  }

  /*
   * Test case: removeMiddleShiftsIndices
   * Preconditions: three transactions added in order.
   * Input / action: removeTransaction(1).
   * Expected result: two rows; former third item now at index 1.
   */
  @Test
  public void removeMiddleShiftsIndices() {
    model.addTransaction(new Transaction(1, "food"));
    model.addTransaction(new Transaction(2, "food"));
    model.addTransaction(new Transaction(3, "food"));
    assertTrue(model.removeTransaction(1));
    assertEquals(2, model.getTransactions().size());
    assertEquals(3.0, model.getTransactions().get(1).getAmount(), 0.001);
  }
}
