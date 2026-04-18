package visualization;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XChartPanel;

import model.Transaction;

/**
 * Bar chart strategy: total amount per category for the in-window transactions.
 */
public class BarCategoryTotalsChartStrategy implements ChartBuildingStrategy {

  @Override
  public JPanel buildChartPanel(List<Transaction> transactionsInWindow) {
    if (transactionsInWindow == null || transactionsInWindow.isEmpty()) {
      throw new IllegalArgumentException("Need at least one transaction to build a chart.");
    }
    Map<String, Double> totals = new LinkedHashMap<>();
    for (Transaction t : transactionsInWindow) {
      totals.merge(t.getCategory(), t.getAmount(), Double::sum);
    }
    List<String> categories = new ArrayList<>(totals.keySet());
    List<Double> values = new ArrayList<>();
    for (String c : categories) {
      values.add(totals.get(c));
    }
    CategoryChart chart = new CategoryChartBuilder()
        .width(720)
        .height(420)
        .title("Spending by category (bar)")
        .xAxisTitle("Category")
        .yAxisTitle("Total amount")
        .build();
    chart.addSeries("Amount", categories, values);
    chart.getStyler().setLegendVisible(false);
    return new XChartPanel<>(chart);
  }
}
