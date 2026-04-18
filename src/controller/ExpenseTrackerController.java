package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import model.CSVExporter;
import model.CSVImporter;
import model.ExpenseTrackerModel;
import model.Transaction;
import view.ExpenseTrackerView;
import visualization.ChartBuildingStrategy;
import visualization.ChartStrategyFactory;
import visualization.ChartType;
import visualization.TimeWindowPreset;
import visualization.TransactionWindowFilter;

/**
 * Provides the application programming layer to support the
 * following interface: addTransaction, delete, import, export.
 * 
 * NOTE) Represents the Controller in the MVC architecture pattern.
 */
public class ExpenseTrackerController {
	private ExpenseTrackerModel model = new ExpenseTrackerModel();    
    private ExpenseTrackerView view = new ExpenseTrackerView(model);

    private static final DateTimeFormatter CUSTOM_DAY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    
    public ExpenseTrackerController() {
    	super();
    	
    	// Hook up the view and controller
    	
        // Handle add transaction button clicks
        view.getDataPanelView().getAddTransactionBtn().addActionListener(e -> {
        	addTransaction();
        });
        
        // Handle "Delete" menu item clicks
        view.getDeleteMenuItem().addActionListener(e -> {
        	delete();
        });
        
        // Handle "Open File..." menu item clicks
        view.getOpenFileMenuItem().addActionListener(e -> {
        	openFile();
        });
        
        // Handle "Save" menu item clicks
        view.getSaveAsMenuItem().addActionListener(e -> {	  
        	saveAs();
        });

        view.getTabbedPanel().addChangeListener(e -> onTabChanged());

        view.getAnalysisPanelView().getGenerateChartButton().addActionListener(e -> generateAnalysisChart());
        
        // Initialize view
        view.setVisible(true);
    }

    private void onTabChanged() {
      if (view.getTabbedPanel().getSelectedIndex() != ExpenseTrackerView.ANALYSIS_TAB_INDEX) {
        return;
      }
      if (model.getTransactions().isEmpty()) {
        view.displayErrorMessage(
            "No transactions to analyze. Add or import transactions on the Data tab first.");
      }
    }
    
    public ExpenseTrackerModel getModel() {
    	// For testing purposes
    	return this.model;
    }
    
    public ExpenseTrackerView getView() {
    	// For testing purposes
    	return this.view;
    }
    
    public void addTransaction() { 
    	try {
    		// Get transaction data from view
    		double amount = view.getDataPanelView().getAmount(); 
    		String category = view.getDataPanelView().getCategory();

    		// Create transaction object
    		Transaction t = new Transaction(amount, category);

    		// Call controller to add transaction
    		model.addTransaction(t);
    		view.refresh();
    	}
    	catch (NumberFormatException nfe) {
    		view.displayErrorMessage("The amount cannot be parsed as a double number.");
    	}
    	catch (IllegalArgumentException iae) {
    		view.displayErrorMessage(iae.getMessage());
    	}
    }
    
    public void delete() {
        int selectedTransactionID = view.getDataPanelView().getSelectedTransactionID();
    	boolean removed = model.removeTransaction(selectedTransactionID);
    	if (! removed) {
    		view.displayErrorMessage("A valid transaction was not selected to be removed.");
    	}
    	else {
    		view.refresh();
    	}
    }
    
    public void openFile() {
    	String inputFileName = view.showFileChooser(true);
    	if (inputFileName != null) {  	    
    		int transactionCount = model.getTransactions().size();
    		for (int i = 0; i < transactionCount; i++) {
    			model.removeTransaction(0);
    		}

    		try {
    			CSVImporter csvImporter = new CSVImporter();
    			List<Transaction> importedTransactionsList = csvImporter.importTransactions(inputFileName);
    			for (Transaction importedTransaction : importedTransactionsList) {				
    				model.addTransaction(importedTransaction);
    			}
    		}
    		catch (IOException ioe) {
    			view.displayErrorMessage(ioe.getMessage());
    		}
    		view.refresh();
    	}
    }
    
    public void saveAs() {
    	String outputFileName = view.showFileChooser(false);
    	if (outputFileName != null) {
    		CSVExporter csvExporter = new CSVExporter();
    		String errorMessage = csvExporter.exportTransactions(model.getTransactions(), outputFileName);
    		if (errorMessage != null) {
    			view.displayErrorMessage(errorMessage);
    		}
    	}
    }

    /**
     * Builds the analysis chart from the current model and analysis tab inputs.
     */
    public void generateAnalysisChart() {
      if (model.getTransactions().isEmpty()) {
        view.displayErrorMessage(
            "No transactions to analyze. Add or import transactions on the Data tab first.");
        return;
      }
      TimeWindowPreset preset = view.getAnalysisPanelView().getSelectedPreset();
      LocalDate customStart = null;
      LocalDate customEnd = null;
      if (preset == TimeWindowPreset.CUSTOM_RANGE) {
        String startText = view.getAnalysisPanelView().getCustomStartText().trim();
        String endText = view.getAnalysisPanelView().getCustomEndText().trim();
        if (startText.isEmpty() || endText.isEmpty()) {
          view.displayErrorMessage("Please enter both start and end dates (dd-MM-yyyy).");
          return;
        }
        try {
          customStart = LocalDate.parse(startText, CUSTOM_DAY);
          customEnd = LocalDate.parse(endText, CUSTOM_DAY);
        } catch (DateTimeParseException ex) {
          view.displayErrorMessage("Invalid date format. Use dd-MM-yyyy for both fields.");
          return;
        }
        if (customEnd.isBefore(customStart)) {
          view.displayErrorMessage("End date cannot be before start date.");
          return;
        }
      }
      List<Transaction> filtered;
      try {
        filtered = TransactionWindowFilter.filter(model.getTransactions(), preset, customStart, customEnd);
      } catch (IllegalArgumentException ex) {
        view.displayErrorMessage(ex.getMessage());
        return;
      }
      if (filtered.isEmpty()) {
        view.displayErrorMessage("No transactions fall within the selected time window.");
        return;
      }
      ChartType chartType = view.getAnalysisPanelView().getSelectedChartType();
      ChartBuildingStrategy strategy = ChartStrategyFactory.create(chartType);
      view.getAnalysisPanelView().showChart(strategy.buildChartPanel(filtered));
    }
}
