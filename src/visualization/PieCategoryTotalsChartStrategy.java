package visualization;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.XChartPanel;

import model.Transaction;

/**
 * Pie chart strategy: slice size is the total amount per category in the window.
 */
public class PieCategoryTotalsChartStrategy implements ChartBuildingStrategy {

  @Override
  public JPanel buildChartPanel(List<Transaction> transactionsInWindow) {
    if (transactionsInWindow == null || transactionsInWindow.isEmpty()) {
      throw new IllegalArgumentException("Need at least one transaction to build a chart.");
    }
    Map<String, Double> totals = new LinkedHashMap<>();
    for (Transaction t : transactionsInWindow) {
      totals.merge(t.getCategory(), t.getAmount(), Double::sum);
    }
    PieChart chart = new PieChartBuilder()
        .width(720)
        .height(420)
        .title("Share by category (pie)")
        .build();
    for (Map.Entry<String, Double> e : totals.entrySet()) {
      chart.addSeries(e.getKey(), e.getValue());
    }
    return new XChartPanel<>(chart);
  }
}
