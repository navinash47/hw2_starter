package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Loads transactions from a CSV file that uses {@link CSVConstants#COMMA_SEPARATOR}
 * and the header format defined by {@link CSVConstants#CSV_HEADERS}.
 */
public class CSVImporter implements CSVConstants {

  /** Creates a new importer with no persistent state. */
  public CSVImporter() {
  }

  /**
   * Reads a CSV file, skips the header row, and parses each subsequent line into a
   * {@link Transaction} via {@link Transaction#withTimestamp(double, String, String)} for the date column.
   *
   * @param inputFileName path to the CSV file
   * @return list of imported transactions, or {@code null} if {@code inputFileName} was {@code null}
   * @throws IOException if the file cannot be read or a line is malformed
   */
  public List<Transaction> importTransactions(String inputFileName) throws IOException {
		List<Transaction> importedTransactionsList = null;
		if (inputFileName != null) {	
			BufferedReader reader = new BufferedReader(new FileReader(inputFileName));
			importedTransactionsList = new ArrayList<Transaction>();
			
			String currentLine = null;
			int currentLineNumber = 1;
			while ((currentLine = reader.readLine()) != null) {
				// Skip the headers
				if (currentLineNumber > 1) {
					StringTokenizer tokenizer = new StringTokenizer(currentLine, COMMA_SEPARATOR);
					String currentAmountString = tokenizer.nextToken();
					double currentAmount = Double.parseDouble(currentAmountString);
					String currentCategory = tokenizer.nextToken();
					String currentDate = tokenizer.nextToken();

					importedTransactionsList.add(
					    Transaction.withTimestamp(currentAmount, currentCategory, currentDate));
				}
				currentLineNumber++;
			}

			reader.close();
		}
		
		return importedTransactionsList;
	}
}
