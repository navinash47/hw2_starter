package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;

import org.junit.Test;

/**
 * Unit tests for {@link CSVExporter} error handling and happy path.
 */
public class CSVExporterTest {

  /*
   * Test case: exportNullListReturnsErrorMessage
   * Preconditions: none.
   * Input / action: exportTransactions(null, "out.csv").
   * Expected result: TRANSACTION_LIST_ERROR_MESSAGE (non-null).
   */
  @Test
  public void exportNullListReturnsErrorMessage() {
    CSVExporter exporter = new CSVExporter();
    String err = exporter.exportTransactions(null, "/tmp/x.csv");
    assertEquals(CSVConstants.TRANSACTION_LIST_ERROR_MESSAGE, err);
  }

  /*
   * Test case: exportInvalidFilenameReturnsErrorMessage
   * Preconditions: non-empty transaction list.
   * Input / action: exportTransactions(list, "nocsv").
   * Expected result: FILENAME_ERROR_MESSAGE.
   */
  @Test
  public void exportInvalidFilenameReturnsErrorMessage() {
    CSVExporter exporter = new CSVExporter();
    String err = exporter.exportTransactions(
        Collections.singletonList(Transaction.withTimestamp(1, "food", "01-01-2024 12:00")),
        "badname");
    assertEquals(CSVConstants.FILENAME_ERROR_MESSAGE, err);
  }

  /*
   * Test case: exportWritesHeaderAndRow
   * Preconditions: temp writable .csv path.
   * Input / action: export one transaction.
   * Expected result: null (success); file contains header and one data line.
   */
  @Test
  public void exportWritesHeaderAndRow() throws IOException {
    File f = File.createTempFile("exp_test_", ".csv");
    f.deleteOnExit();
    CSVExporter exporter = new CSVExporter();
    String err = exporter.exportTransactions(
        Collections.singletonList(Transaction.withTimestamp(42.5, "bills", "02-02-2024 08:00")),
        f.getAbsolutePath());
    assertNull(err);
    String content = Files.readString(f.toPath());
    org.junit.Assert.assertTrue(content.contains(CSVConstants.CSV_HEADERS));
    org.junit.Assert.assertTrue(content.contains("42.5"));
    org.junit.Assert.assertTrue(content.contains("bills"));
  }
}
