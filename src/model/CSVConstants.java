package model;

/**
 * Shared constants for CSV-based transaction import and export.
 * <p>
 * Classes that read or write comma-separated transaction files implement this
 * interface so delimiter, header layout, and user-facing error strings stay
 * consistent. The {@value #COMMA_SEPARATOR} delimiter is referenced throughout
 * the CSV pipeline (see {@link CSVImporter}, {@link CSVExporter}).
 * </p>
 */
public interface CSVConstants {

  /**
   * Field delimiter used between amount, category, and date columns in CSV files.
   * References to this constant appear in header construction and line parsing.
   */
  public static final String COMMA_SEPARATOR = ",";

  /**
   * First line written to exported CSV files: column names separated by
   * {@link #COMMA_SEPARATOR}.
   */
  public static final String CSV_HEADERS = "Amount" + COMMA_SEPARATOR + "Category" + COMMA_SEPARATOR + "Date";

  /**
   * Message returned when export is invoked with a null transaction list.
   */
  public static final String TRANSACTION_LIST_ERROR_MESSAGE = "The transaction list must be non-null and not empty.";

  /**
   * Message returned when the output path fails {@link InputValidation#isValidFilename(String)}.
   */
  public static final String FILENAME_ERROR_MESSAGE = "Filename must be non-empty and end with .csv";
}
