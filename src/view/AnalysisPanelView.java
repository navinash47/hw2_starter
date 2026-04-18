package view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import visualization.ChartType;
import visualization.TimeWindowPreset;

/**
 * Analysis tab: time window controls, chart type selection, and host area for an XChart panel.
 */
public class AnalysisPanelView extends JPanel {

  private static final String PLACEHOLDER = "Choose options and click \"Generate chart\".";

  private final JComboBox<String> presetCombo = new JComboBox<>(new String[] {
      "Last 30 days",
      "Previous calendar month",
      "Custom range (start / end date)"
  });
  private final JTextField startDateField = new JTextField("dd-MM-yyyy", 12);
  private final JTextField endDateField = new JTextField("dd-MM-yyyy", 12);
  private final JComboBox<String> chartTypeCombo = new JComboBox<>(new String[] {
      "Line chart",
      "Bar chart",
      "Pie chart"
  });
  private final JButton generateChartBtn = new JButton("Generate chart");
  private final JPanel chartHost = new JPanel(new BorderLayout());
  private final JLabel chartPlaceholder = new JLabel(PLACEHOLDER, JLabel.CENTER);

  public AnalysisPanelView() {
    super(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

    JPanel controls = new JPanel(new GridBagLayout());
    controls.setBorder(BorderFactory.createTitledBorder("Time window and chart"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(4, 4, 4, 4);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.gridx = 0;
    gbc.gridy = 0;
    controls.add(new JLabel("Window:"), gbc);
    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    controls.add(presetCombo, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    controls.add(new JLabel("Start (dd-MM-yyyy):"), gbc);
    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    controls.add(startDateField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    controls.add(new JLabel("End (dd-MM-yyyy):"), gbc);
    gbc.gridx = 1;
    controls.add(endDateField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 3;
    controls.add(new JLabel("Chart type:"), gbc);
    gbc.gridx = 1;
    controls.add(chartTypeCombo, gbc);

    gbc.gridx = 0;
    gbc.gridy = 4;
    gbc.gridwidth = 2;
    gbc.anchor = GridBagConstraints.CENTER;
    controls.add(generateChartBtn, gbc);

    presetCombo.addActionListener(e -> updateCustomFieldsEnabled());
    updateCustomFieldsEnabled();

    chartHost.setBorder(BorderFactory.createTitledBorder("Chart"));
    chartHost.add(chartPlaceholder, BorderLayout.CENTER);

    add(controls, BorderLayout.NORTH);
    add(chartHost, BorderLayout.CENTER);
  }

  private void updateCustomFieldsEnabled() {
    boolean custom = presetCombo.getSelectedIndex() == TimeWindowPreset.CUSTOM_RANGE.ordinal();
    startDateField.setEnabled(custom);
    endDateField.setEnabled(custom);
  }

  public JButton getGenerateChartButton() {
    return generateChartBtn;
  }

  public TimeWindowPreset getSelectedPreset() {
    int i = presetCombo.getSelectedIndex();
    for (TimeWindowPreset p : TimeWindowPreset.values()) {
      if (p.ordinal() == i) {
        return p;
      }
    }
    return TimeWindowPreset.LAST_30_DAYS;
  }

  public String getCustomStartText() {
    return startDateField.getText();
  }

  public String getCustomEndText() {
    return endDateField.getText();
  }

  public ChartType getSelectedChartType() {
    switch (chartTypeCombo.getSelectedIndex()) {
      case 0:
        return ChartType.LINE;
      case 1:
        return ChartType.BAR;
      case 2:
        return ChartType.PIE;
      default:
        return ChartType.BAR;
    }
  }

  /** Replaces the chart area with the given panel (typically an {@code XChartPanel}). */
  public void showChart(JPanel chartPanel) {
    chartHost.removeAll();
    chartHost.add(chartPanel, BorderLayout.CENTER);
    chartHost.revalidate();
    chartHost.repaint();
  }

  /** Clears any chart and shows the placeholder (e.g. after model refresh). */
  public void clearChart() {
    chartHost.removeAll();
    chartPlaceholder.setText(PLACEHOLDER);
    chartHost.add(chartPlaceholder, BorderLayout.CENTER);
    chartHost.revalidate();
    chartHost.repaint();
  }
}
