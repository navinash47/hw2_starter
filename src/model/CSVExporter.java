package model;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Comma-separated-values implementation of the {@link TransactionExporter} strategy.
 * <p>
 * Writes a header row ({@link CSVConstants#CSV_HEADERS}), then one row per
 * {@link Transaction}, using {@link CSVConstants#COMMA_SEPARATOR} between fields.
 * Invalid filenames or I/O failures yield a non-null error string instead of throwing
 * to the caller.
 * </p>
 */
public class CSVExporter implements TransactionExporter, CSVConstants {

  /** Creates a new exporter with no persistent state. */
  public CSVExporter() {
  }

  /**
   * Serializes the given transactions to a CSV file on disk.
   *
   * @param txns transactions to write; must not be {@code null} for success
   * @param filename destination path; must satisfy {@link InputValidation#isValidFilename(String)}
   * @return {@code null} if the file was written successfully; otherwise a short error message
   */
  @Override
  public String exportTransactions(List<Transaction> txns, String filename) {
    if (txns == null) return TRANSACTION_LIST_ERROR_MESSAGE;
    if (!InputValidation.isValidFilename(filename)) return FILENAME_ERROR_MESSAGE;

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
      bw.write(CSV_HEADERS);
      bw.newLine();
      for (Transaction t : txns) {
        String line = String.format("%s" + COMMA_SEPARATOR + "%s" + COMMA_SEPARATOR + "%s", Double.toString(t.getAmount()), t.getCategory(), t.getTimestamp());
        bw.write(line);
        bw.newLine();
      }
      bw.flush();
      return null;
    } catch (IOException e) {
      return e.getMessage();
    }
  }

}
