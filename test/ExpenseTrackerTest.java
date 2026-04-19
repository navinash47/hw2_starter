

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Window;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.Before;
import org.junit.Test;
import org.knowm.xchart.XChartPanel;

import controller.ExpenseTrackerController;
import model.CSVConstants;
import model.CSVImporter;
import model.ExpenseTrackerModel;
import model.Transaction;
import view.AnalysisPanelView;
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

  /**
   * E2E: empty model + Generate chart leaves the placeholder (no XChart panel).
   * Uses test-only reflection on {@link AnalysisPanelView} and a background helper to dismiss modal error dialogs.
   */
  @Test
  public void e2eAnalysisGenerateWithEmptyModelKeepsPlaceholder() throws Exception {
    Thread dismiss = startDismissErrorDialogs();
    try {
      controller.getView().getAnalysisPanelView().getGenerateChartButton().doClick();
      assertTrue(isChartHostPlaceholder(controller.getView().getAnalysisPanelView()));
    } finally {
      dismiss.interrupt();
    }
  }

  /**
   * E2E: import CSV into the model (test-side), refresh, Analysis tab, Bar chart, Generate — chart host shows an
   * {@link XChartPanel}.
   */
  @Test
  public void e2eImportCsvThenBarChartShowsXChartPanel() throws Exception {
    Path temp = Files.createTempFile("e2e-import-", ".csv");
    try {
      String ts = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + " 12:00";
      String body = CSVConstants.CSV_HEADERS + "\n10.0,food," + ts + "\n";
      Files.writeString(temp, body, StandardCharsets.UTF_8);
      reloadModelFromCsv(controller, temp);

      ExpenseTrackerView v = controller.getView();
      v.getTabbedPanel().setSelectedIndex(ExpenseTrackerView.ANALYSIS_TAB_INDEX);
      selectBarChartType(v.getAnalysisPanelView());

      v.getAnalysisPanelView().getGenerateChartButton().doClick();

      assertTrue(chartHostHasXChartPanel(v.getAnalysisPanelView()));
    } finally {
      Files.deleteIfExists(temp);
    }
  }

  private static void reloadModelFromCsv(ExpenseTrackerController c, Path path) throws IOException {
    ExpenseTrackerModel m = c.getModel();
    while (!m.getTransactions().isEmpty()) {
      m.removeTransaction(0);
    }
    CSVImporter importer = new CSVImporter();
    List<Transaction> imported = importer.importTransactions(path.toString());
    for (Transaction t : imported) {
      m.addTransaction(t);
    }
    c.getView().refresh();
  }

  private static JPanel getChartHost(AnalysisPanelView ap) throws Exception {
    Field f = AnalysisPanelView.class.getDeclaredField("chartHost");
    f.setAccessible(true);
    return (JPanel) f.get(ap);
  }

  private static boolean isChartHostPlaceholder(AnalysisPanelView ap) throws Exception {
    JPanel host = getChartHost(ap);
    if (host.getComponentCount() != 1) {
      return false;
    }
    return !(host.getComponent(0) instanceof XChartPanel);
  }

  private static boolean chartHostHasXChartPanel(AnalysisPanelView ap) throws Exception {
    JPanel host = getChartHost(ap);
    if (host.getComponentCount() < 1) {
      return false;
    }
    return host.getComponent(0) instanceof XChartPanel;
  }

  @SuppressWarnings("unchecked")
  private static void selectBarChartType(AnalysisPanelView ap) throws Exception {
    Field f = AnalysisPanelView.class.getDeclaredField("chartTypeCombo");
    f.setAccessible(true);
    JComboBox<String> combo = (JComboBox<String>) f.get(ap);
    combo.setSelectedIndex(1);
  }

  /** Dismisses JOptionPane error dialogs (title "Error") so modal tests do not block indefinitely. */
  private static Thread startDismissErrorDialogs() {
    Thread t = new Thread(() -> {
      while (!Thread.currentThread().isInterrupted()) {
        try {
          Thread.sleep(30);
          SwingUtilities.invokeLater(() -> {
            for (Window w : Window.getWindows()) {
              if (w instanceof JDialog d && d.isShowing() && "Error".equals(d.getTitle())) {
                d.dispose();
              }
            }
          });
        } catch (InterruptedException e) {
          break;
        }
      }
    }, "dismiss-error-dialogs");
    t.setDaemon(true);
    t.start();
    return t;
  }
}
