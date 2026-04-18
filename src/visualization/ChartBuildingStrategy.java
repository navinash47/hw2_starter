package visualization;

import java.util.List;

import javax.swing.JPanel;

import model.Transaction;

/**
 * Strategy for turning a (non-empty) in-window transaction list into a Swing chart panel.
 * Different XChart chart types plug in here (open-closed: add new strategies without
 * modifying existing ones beyond registration).
 */
public interface ChartBuildingStrategy {

  /**
   * @param transactionsInWindow transactions whose timestamps fall inside the chosen window; not empty
   * @return panel embedding an XChart visualization
   */
  JPanel buildChartPanel(List<Transaction> transactionsInWindow);
}
