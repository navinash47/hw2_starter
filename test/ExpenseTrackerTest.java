

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import controller.ExpenseTrackerController;
import model.ExpenseTrackerModel;
import model.Transaction;
import view.DataPanelView;
import view.ExpenseTrackerView;

public class ExpenseTrackerTest {

  // For unit testing
  private ExpenseTrackerModel model;
  // For end-to-end testing
  private ExpenseTrackerController controller;

  @Before
  public void setup() {
	model = new ExpenseTrackerModel();
	controller = new ExpenseTrackerController();
  }
  
  /*
   * Test case: testInitialConfiguration
   * Preconditions: setup() constructed a fresh ExpenseTrackerModel.
   * Input / action: read model.getTransactions().size().
   * Expected result: 0 transactions.
   */
  @Test
  public void testInitialConfiguration() {
    assertEquals(0, model.getTransactions().size());
  }

  private void testAddTransactionHelper(double amount, String category) {
	    // Check the pre-conditions
	    assertEquals(0, model.getTransactions().size());
		
	    // Create a new transaction and add it
	    Transaction transaction = new Transaction(amount, category);
	    model.addTransaction(transaction);

	    // Check the post-conditions: 
	    // Verify that the transaction was added appropriately
	    java.util.List<Transaction> transactions = model.getTransactions();
	    assertEquals(1, transactions.size());
	    assertEquals(amount, transactions.get(0).getAmount(), 0.001);
	    assertEquals(category, transactions.get(0).getCategory());
	    assertEquals(amount, model.computeTransactionsTotalCost(), 0.001);
  }
  
  /*
   * Test case: testAddTransaction
   * Preconditions: empty model (setup).
   * Input / action: add Transaction(100.0, "Food").
   * Expected result: one transaction; amount, category, and total match.
   */
  @Test
  public void testAddTransaction() {
	  double amount = 100.0;
	  String category = "Food";
	  this.testAddTransactionHelper(amount, category);
  }
  
  /*
   * Test case: testRemoveTransaction
   * Preconditions: one transaction added via helper.
   * Input / action: removeTransaction(0).
   * Expected result: empty list; total cost 0.
   */
  @Test
  public void testRemoveTransaction() {
	  double amount = 100.0;
	  String category = "Food";
	  this.testAddTransactionHelper(amount, category);
	  model.removeTransaction(0);
	  assertEquals(0, model.getTransactions().size());
	  assertEquals(0, model.computeTransactionsTotalCost(), 0.001);
  }
  
  /*
   * Test case: testAddTransactionE2E
   * Preconditions: fresh controller and view; table initially has 0 data rows (plus total row after refresh — 0 before click).
   * Input / action: set amount/category on DataPanelView; simulate Add button click.
   * Expected result: table shows new row; total row reflects amount (row count includes total row per view).
   */
  @Test
  public void testAddTransactionE2E() {
	  double newAmount = 44.0;
	  String newCategory = "Other";
	  DataPanelView view = controller.getView().getDataPanelView();
	  view.setAmount("" + newAmount);
	  view.setCategory(newCategory);
	  assertEquals(0, view.getTransactionsTableRowCount());
	  view.getAddTransactionBtn().doClick();
	  assertEquals(2, view.getTransactionsTableRowCount());
	  assertEquals(newAmount, view.getTransactionsTableValueAt(0, 1));
	  assertEquals(newCategory, view.getTransactionsTableValueAt(0, 2));
	  assertEquals(newAmount, view.getTransactionsTableValueAt(1, 3));
  }
}