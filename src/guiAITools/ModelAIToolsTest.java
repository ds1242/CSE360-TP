package guiAITools;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;

/**********
 * <p>
 * Title: ModelAIToolsTest Class
 * </p>
 *
 * <p>
 * Description: JUnit 5 tests for the AI Tools page. These tests check that the
 * tool category ComboBox holds the selected value and that the controller's
 * performAsk() method reports an error when no category has been chosen.
 * </p>
 *
 * <p>
 * The controls used here are never attached to a Scene, so the tests run them
 * directly on the test thread. No database or logged-in user is needed.
 * </p>
 */
public class ModelAIToolsTest {

	/**********
	 * <p>
	 * Method: initJavaFX()
	 * </p>
	 *
	 * <p>
	 * Description: Runs once before all tests. Starts the JavaFX runtime so
	 * controls can be created.
	 * </p>
	 */
	@BeforeAll
	public static void initJavaFX() {
		try {
			Platform.startup(() -> {
			});
		} catch (IllegalStateException e) {
			// Toolkit already running from another test class; that's fine
		}
	}

	/**********
	 * <p>
	 * Method: clearComboBox()
	 * </p>
	 *
	 * <p>
	 * Description: Runs before each test. Replaces the page's ComboBox with a new
	 * one populated from ViewAITools.CATEGORIES with nothing selected and clears
	 * the message label, so no test sees state left behind by another.
	 * </p>
	 */
	@BeforeEach
	public void clearComboBox() {
		ViewAITools.combobox_ToolSelect = new ComboBox<String>(
				FXCollections.observableArrayList(ViewAITools.CATEGORIES));
		ViewAITools.label_Message.setText("");

		ViewAITools.text_Description.setText("");
	}

	// *******************************************************
	// Controller Tests
	// *******************************************************

	/**********
	 * <p>
	 * Method: testCategorySelected()
	 * </p>
	 *
	 * <p>
	 * Description: Selects Write in the ComboBox and verifies that getValue()
	 * returns that same category.
	 * </p>
	 */
	@Test
	public void testCategorySelected() {
		ViewAITools.combobox_ToolSelect.getSelectionModel().select("Write");

		assertEquals("Write", ViewAITools.combobox_ToolSelect.getValue());
	}

	/**********
	 * <p>
	 * Method: testCategoryNotSelected()
	 * </p>
	 *
	 * <p>
	 * Description: Calls performAsk() with no category selected and verifies that
	 * the ComboBox is still empty and that the message label shows the error.
	 * </p>
	 */
	@Test
	public void testCategoryNotSelected() {
		ControllerAITools.performAsk();

		assertNull(ViewAITools.combobox_ToolSelect.getValue());
		assertEquals("Please select a tool category.", ViewAITools.label_Message.getText());
	}

	/**********
	 * <p>
	 * Method: testDescriptionEntered()
	 * </p>
	 *
	 * <p>
	 * Description: Selects Write, enters a description of valid length, calls
	 * performAsk() and verifies that the message label does not show the draft
	 * error.
	 * </p>
	 */
	@Test
	public void testDescriptionEntered() {
		ViewAITools.combobox_ToolSelect.getSelectionModel().select("Write");
		ViewAITools.text_Description.setText("A test description goes here that is valid in length");
		ControllerAITools.performAsk();
		
		assertNotEquals("Please enter a draft of the lesson you want to write.", ViewAITools.label_Message.getText());
	}

	/**********
	 * <p>
	 * Method: testDescriptionNull()
	 * </p>
	 *
	 * <p>
	 * Description: Selects Write, sets the description to null, calls
	 * performAsk() and verifies that the message label shows the minimum length
	 * error.
	 * </p>
	 */
	@Test
	public void testDescriptionNull() {
		ViewAITools.combobox_ToolSelect.getSelectionModel().select("Write");
		ViewAITools.text_Description.setText(null);
		ControllerAITools.performAsk();
		
		assertEquals("Description must be at least " + ModelAITools.DESCRIPTION_MIN + " characters.", ViewAITools.label_Message.getText());
	}

	/**********
	 * <p>
	 * Method: testDescriptionEmptyString()
	 * </p>
	 *
	 * <p>
	 * Description: Selects Write, sets the description to an empty string, calls
	 * performAsk() and verifies that the message label shows the minimum length
	 * error.
	 * </p>
	 */
	@Test
	public void testDescriptionEmptyString() {
		ViewAITools.combobox_ToolSelect.getSelectionModel().select("Write");
		ViewAITools.text_Description.setText("");
		ControllerAITools.performAsk();
		
		assertEquals("Description must be at least " + ModelAITools.DESCRIPTION_MIN + " characters.", ViewAITools.label_Message.getText());
	}

	// *******************************************************
	// Model Tests
	// *******************************************************

	/**********
	 * <p>
	 * Method: testModelValidateInput()
	 * </p>
	 *
	 * <p>
	 * Description: Calls validateInput() with a valid category and a null
	 * description and verifies that the message is not the category error.
	 * </p>
	 */
	@Test
	public void testModelValidateInput() {
		String category = "Write";
		String msg = "";

		msg = ModelAITools.validateInput(category, null);

		assertNotEquals(msg, "Please select a tool category.");
	}

	/**********
	 * <p>
	 * Method: testModelValidateInputNull()
	 * </p>
	 *
	 * <p>
	 * Description: Calls validateInput() with a null category and verifies that
	 * the message is the category error.
	 * </p>
	 */
	@Test
	public void testModelValidateInputNull() {
		String category = null;
		String msg = "";

		msg = ModelAITools.validateInput(category, null);

		assertEquals(msg, "Please select a tool category.");
	}

	/**********
	 * <p>
	 * Method: testModelValidateInputEmptyString()
	 * </p>
	 *
	 * <p>
	 * Description: Calls validateInput() with an empty category and verifies that
	 * the message is the category error.
	 * </p>
	 */
	@Test
	public void testModelValidateInputEmptyString() {
		String category = "";
		String msg = "";

		msg = ModelAITools.validateInput(category, null);

		assertEquals(msg, "Please select a tool category.");
	}

	/**********
	 * <p>
	 * Method: testModelValidateDescription()
	 * </p>
	 *
	 * <p>
	 * Description: Boundary test for a description within the allowed length.
	 * Verifies that validateInput() returns an empty message.
	 * </p>
	 */
	@Test
	public void testModelValidateDescription() {
		String category = "Write";
		String description = "Validating user input description";
		String msg = "";

		msg = ModelAITools.validateInput(category, description);
		assertEquals(msg, "");
	}

	/**********
	 * <p>
	 * Method: testModelValidateDescription_TooLong()
	 * </p>
	 *
	 * <p>
	 * Description: Boundary test for a description one character over the
	 * maximum. Verifies that validateInput() returns the maximum length error.
	 * </p>
	 */
	@Test
	public void testModelValidateDescription_TooLong() {
		String category = "Write";
		String description = "a".repeat(2001);
		String msg = "";

		msg = ModelAITools.validateInput(category, description);
		assertEquals(msg, "Description cannot exceed " + ModelAITools.DESCRIPTION_MAX + " characters.");
	}

	/**********
	 * <p>
	 * Method: testModelValidateDescription_ExactMax()
	 * </p>
	 *
	 * <p>
	 * Description: Boundary test for a description exactly at the maximum length.
	 * Verifies that validateInput() returns an empty message.
	 * </p>
	 */
	@Test
	public void testModelValidateDescription_ExactMax() {
		String category = "Write";
		String description = "a".repeat(2000);
		String msg = "";

		msg = ModelAITools.validateInput(category, description);
		assertEquals(msg, "");
	}

	/**********
	 * <p>
	 * Method: testModelValidateDescription_TooShort()
	 * </p>
	 *
	 * <p>
	 * Description: Boundary test for a description one character under the
	 * minimum. Verifies that validateInput() returns the minimum length error.
	 * </p>
	 */
	@Test
	public void testModelValidateDescription_TooShort() {
		String category = "Write";
		String description = "a".repeat(19);
		String msg = "";

		msg = ModelAITools.validateInput(category, description);
		assertEquals(msg, "Description must be at least " + ModelAITools.DESCRIPTION_MIN + " characters.");
	}

	/**********
	 * <p>
	 * Method: testModelValidateDescription_Exact()
	 * </p>
	 *
	 * <p>
	 * Description: Boundary test for a description exactly at the minimum length.
	 * Verifies that validateInput() returns an empty message.
	 * </p>
	 */
	@Test
	public void testModelValidateDescription_Exact() {
		String category = "Write";
		String description = "a".repeat(20);
		String msg = "";

		msg = ModelAITools.validateInput(category, description);
		assertEquals(msg, "");
	}
	
	/**********
	 * <p>
	 * Method: testAskAIUnsupportedCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls askAI() with a category other than Write and verifies
	 * that a RuntimeException naming the unsupported category is thrown before
	 * any request is sent.
	 * </p>
	 */
	@Test
	public void testAskAIUnsupportedCategory() throws Exception {
		try {
			ModelAITools.askAI("Brainstorm", "A valid description of a lesson learned");
			fail("Expected a RuntimeException for an unsupported category");
		} catch (RuntimeException e) {
			assertTrue(e.getMessage().contains("Unsupported or null category: Brainstorm"));
		}
	}

	/**********
	 * <p>
	 * Method: testAskAINullCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls askAI() with a null category and verifies that a
	 * RuntimeException is thrown.
	 * </p>
	 */
	@Test
	public void testAskAINullCategory() throws Exception {
		try {
			ModelAITools.askAI(null, "A valid description of a lesson learned");
			fail("Expected a RuntimeException for a null category");
		} catch (RuntimeException e) {
			assertNotNull(e);
		}
	}

	/**********
	 * <p>
	 * Method: testBrainstormLessonUnsupportedCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls brainstormLesson() with a category other than Brainstorm
	 * and verifies that a RuntimeException naming the unsupported category is
	 * thrown before any request is sent.
	 * </p>
	 */
	@Test
	public void testBrainstormLessonUnsupportedCategory() throws Exception {
		try {
			ModelAITools.brainstormLesson("Write", "A valid description of a lesson learned");
			fail("Expected a RuntimeException for an unsupported category");
		} catch (RuntimeException e) {
			assertTrue(e.getMessage().contains("Unsupported or null category: Write"));
		}
	}

	/**********
	 * <p>
	 * Method: testBrainstormLessonNullCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls brainstormLesson() with a null category and verifies that
	 * a RuntimeException is thrown.
	 * </p>
	 */
	@Test
	public void testBrainstormLessonNullCategory() throws Exception {
		try {
			ModelAITools.brainstormLesson(null, "A valid description of a lesson learned");
			fail("Expected a RuntimeException for a null category");
		} catch (RuntimeException e) {
			assertNotNull(e);
		}
	}

	/**********
	 * <p>
	 * Method: testSearchLessonsUnsupportedCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls searchLessons() with a category other than Search and
	 * verifies that a RuntimeException naming the unsupported category is thrown
	 * before the lessons are loaded or any request is sent.
	 * </p>
	 */
	@Test
	public void testSearchLessonsUnsupportedCategory() throws Exception {
		try {
			ModelAITools.searchLessons("Write", "database backups");
			fail("Expected a RuntimeException for an unsupported category");
		} catch (RuntimeException e) {
			assertTrue(e.getMessage().contains("Unsupported or null category: Write"));
		}
	}

	/**********
	 * <p>
	 * Method: testSearchLessonsNullCategory()
	 * </p>
	 *
	 * <p>
	 * Description: Calls searchLessons() with a null category and verifies that a
	 * RuntimeException is thrown.
	 * </p>
	 */
	@Test
	public void testSearchLessonsNullCategory() throws Exception {
		try {
			ModelAITools.searchLessons(null, "database backups");
			fail("Expected a RuntimeException for a null category");
		} catch (RuntimeException e) {
			assertNotNull(e);
		}
	}
	
}