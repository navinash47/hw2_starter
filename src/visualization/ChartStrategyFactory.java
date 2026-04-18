package visualization;

/**
 * Resolves {@link ChartType} to a concrete {@link ChartBuildingStrategy} (simple factory).
 */
public final class ChartStrategyFactory {

  private ChartStrategyFactory() {
  }

  public static ChartBuildingStrategy create(ChartType type) {
    if (type == null) {
      throw new IllegalArgumentException("Chart type is required.");
    }
    switch (type) {
      case LINE:
        return new LineAmountsOverTimeChartStrategy();
      case BAR:
        return new BarCategoryTotalsChartStrategy();
      case PIE:
        return new PieCategoryTotalsChartStrategy();
      default:
        throw new IllegalArgumentException("Unsupported chart type: " + type);
    }
  }
}
