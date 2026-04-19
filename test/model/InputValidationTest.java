package model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for {@link InputValidation} (pure predicates; no GUI).
 */
public class InputValidationTest {

  /*
   * Test case: validAmountAcceptsTypicalExpense
   * Preconditions: none (static API).
   * Input / action: call isValidAmount(50.5).
   * Expected result: true.
   */
  @Test
  public void validAmountAcceptsTypicalExpense() {
    assertTrue(InputValidation.isValidAmount(50.5));
  }

  /*
   * Test case: invalidAmountRejectsZero
   * Preconditions: none.
   * Input / action: call isValidAmount(0).
   * Expected result: false.
   */
  @Test
  public void invalidAmountRejectsZero() {
    assertFalse(InputValidation.isValidAmount(0));
  }

  /*
   * Test case: invalidAmountRejectsAboveLimit
   * Preconditions: none.
   * Input / action: call isValidAmount(1000.01).
   * Expected result: false.
   */
  @Test
  public void invalidAmountRejectsAboveLimit() {
    assertFalse(InputValidation.isValidAmount(1000.01));
  }

  /*
   * Test case: validCategoryAcceptsLowercaseFood
   * Preconditions: none.
   * Input / action: call isValidCategory("food").
   * Expected result: true.
   */
  @Test
  public void validCategoryAcceptsLowercaseFood() {
    assertTrue(InputValidation.isValidCategory("food"));
  }

  /*
   * Test case: validCategoryAcceptsMixedCaseMatchingWhitelist
   * Preconditions: none.
   * Input / action: call isValidCategory("Travel").
   * Expected result: true (normalized to lower case internally).
   */
  @Test
  public void validCategoryAcceptsMixedCaseMatchingWhitelist() {
    assertTrue(InputValidation.isValidCategory("Travel"));
  }

  /*
   * Test case: invalidCategoryRejectsNull
   * Preconditions: none.
   * Input / action: call isValidCategory(null).
   * Expected result: false.
   */
  @Test
  public void invalidCategoryRejectsNull() {
    assertFalse(InputValidation.isValidCategory(null));
  }

  /*
   * Test case: invalidCategoryRejectsNonAlphabetic
   * Preconditions: none.
   * Input / action: call isValidCategory("food2").
   * Expected result: false.
   */
  @Test
  public void invalidCategoryRejectsNonAlphabetic() {
    assertFalse(InputValidation.isValidCategory("food2"));
  }

  /*
   * Test case: validFilenameAcceptsCsvPath
   * Preconditions: none.
   * Input / action: call isValidFilename("/tmp/out.csv").
   * Expected result: true (basename ends with .csv and length OK).
   */
  @Test
  public void validFilenameAcceptsCsvPath() {
    assertTrue(InputValidation.isValidFilename("/tmp/out.csv"));
  }

  /*
   * Test case: invalidFilenameRejectsPathTraversal
   * Preconditions: none.
   * Input / action: call isValidFilename("../secrets.csv").
   * Expected result: false.
   */
  @Test
  public void invalidFilenameRejectsPathTraversal() {
    assertFalse(InputValidation.isValidFilename("../secrets.csv"));
  }
}
