package visualization;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JPanel;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.CategorySeries;
import org.knowm.xchart.CategorySeries.CategorySeriesRenderStyle;
import org.knowm.xchart.XChartPanel;

import model.Transaction;
import model.TransactionTimestamp;

/**
 * Line chart strategy: each transaction is one point ordered by time on the x-axis.
 */
public class LineAmountsOverTimeChartStrategy implements ChartBuildingStrategy {

  private static final DateTimeFormatter AXIS_LABEL =
      DateTimeFormatter.ofPattern("dd/MM HH:mm");

  @Override
  public JPanel buildChartPanel(List<Transaction> transactionsInWindow) {
    if (transactionsInWindow == null || transactionsInWindow.isEmpty()) {
      throw new IllegalArgumentException("Need at least one transaction to build a chart.");
    }
    List<Transaction> sorted = new ArrayList<>(transactionsInWindow);
    sorted.sort(Comparator.comparing(t -> TransactionTimestamp.parse(t.getTimestamp())));
    List<String> xLabels = new ArrayList<>();
    List<Double> amounts = new ArrayList<>();
    for (Transaction t : sorted) {
      xLabels.add(TransactionTimestamp.parse(t.getTimestamp()).format(AXIS_LABEL));
      amounts.add(t.getAmount());
    }
    CategoryChart chart = new CategoryChartBuilder()
        .width(720)
        .height(420)
        .title("Amounts over time (line)")
        .xAxisTitle("Transaction time")
        .yAxisTitle("Amount")
        .build();
    CategorySeries series = chart.addSeries("Amount", xLabels, amounts);
    series.setChartCategorySeriesRenderStyle(CategorySeriesRenderStyle.Line);
    chart.getStyler().setLegendVisible(true);
    chart.getStyler().setXAxisLabelRotation(45);
    return new XChartPanel<>(chart);
  }
}
