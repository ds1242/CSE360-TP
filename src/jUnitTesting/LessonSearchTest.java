package jUnitTesting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import database.Database;
import entityClasses.LessonRecord;
import entityClasses.LessonsLearnedList;

/**
 * JUnit tests for the Viewer keyword search.
 * These tests follow the test cases in "TP3 Testing Details and Rationale.pdf".
 * Each test uses a new database so the real database is not changed.
 */
public class LessonSearchTest {

	private Database db;

	/**
	 * Makes a new in-memory database and adds the 4 lessons from the test design.
	 * @throws SQLException if the database can't be set up
	 */
	@BeforeEach
	public void setUp() throws SQLException {
		db = new Database("jdbc:h2:mem:searchtest" + System.nanoTime());
		db.connectToDatabase();

		// ID-01
		db.createLesson("Database Setup", "Configured the H2 connection for the database",
				"STEM", 2, "tester");
		// ID-02
		db.createLesson("Meetings", "Weekly standup kept us on track",
				"Business", 1, "tester");
		// ID-03
		db.createLesson("City Landfill", "Brookhaven landfills cleanup operation started due to "
				+ "the EPA superfund pressure.", "Infrastructure", 3, "tester");
		// ID-04
		db.createLesson("Snow removal", "Due to the impending snowstorm, officials have offered "
				+ "$30 per hour for cleanup operations around the clock.", "Infrastructure", 2,
				"tester");
	}

	/**
	 * Closes the database after each test.
	 */
	@AfterEach
	public void tearDown() {
		db.closeConnection();
	}

	/**
	 * Helper that checks if a lesson with the given title is in the results.
	 * @param results the search results
	 * @param title the title to look for
	 * @return true if the title was found
	 */
	private boolean hasTitle(LessonsLearnedList results, String title) {
		for (LessonRecord lesson : results.getLessons()) {
			if (lesson.getTitle().equals(title)) {
				return true;
			}
		}
		return false;
	}

	// ---------------- Positive Tests ----------------

	/**
	 * Test1: "setup" should find ID-01 by its title, even though the title is "Setup".
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test1TitleMatch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("setup");
		assertEquals(1, results.size());
		assertTrue(hasTitle(results, "Database Setup"));
	}

	/**
	 * Test2: "weekly" should find ID-02 by its description.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test2DescriptionMatch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("weekly");
		assertEquals(1, results.size());
		assertTrue(hasTitle(results, "Meetings"));
	}

	/**
	 * Test3: "infrastructure" should find ID-03 and ID-04 by their category.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test3CategoryMatch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("infrastructure");
		assertEquals(2, results.size());
		assertTrue(hasTitle(results, "City Landfill"));
		assertTrue(hasTitle(results, "Snow removal"));
	}

	/**
	 * Test4: "cleanup" should find ID-03 and ID-04 by their descriptions.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test4DescriptionMatchTwoLessons() throws SQLException {
		LessonsLearnedList results = db.searchLessons("cleanup");
		assertEquals(2, results.size());
		assertTrue(hasTitle(results, "City Landfill"));
		assertTrue(hasTitle(results, "Snow removal"));
	}

	/**
	 * Test5: "an" is only part of a word, so it should find ID-02, ID-03, and ID-04.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test5PartialWordMatch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("an");
		assertEquals(3, results.size());
		assertTrue(hasTitle(results, "Meetings"));
		assertTrue(hasTitle(results, "City Landfill"));
		assertTrue(hasTitle(results, "Snow removal"));
	}

	/**
	 * Test6: "set" with extra spaces should still find ID-01 (spaces are removed).
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test6SpacesRemoved() throws SQLException {
		LessonsLearnedList results = db.searchLessons("set     ");
		assertEquals(1, results.size());
		assertTrue(hasTitle(results, "Database Setup"));
	}

	// ---------------- Negative Tests ----------------

	/**
	 * Test7: "xy" is not in any lesson, so nothing should be found.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test7NoMatch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("xy");
		assertTrue(results.isEmpty());
	}

	/**
	 * Test8: a search of only spaces should not be processed.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test8OnlySpaces() throws SQLException {
		LessonsLearnedList results = db.searchLessons(" ");
		assertTrue(results.isEmpty());
	}

	/**
	 * Test9: an empty search should not be processed.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test9EmptySearch() throws SQLException {
		LessonsLearnedList results = db.searchLessons("");
		assertTrue(results.isEmpty());
	}

	/**
	 * Test10: "1" is ID-02's effort, but effort is not searched, so nothing should be found.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test10EffortNotSearched() throws SQLException {
		LessonsLearnedList results = db.searchLessons("1");
		assertTrue(results.isEmpty());
	}

	/**
	 * Test11: searching an empty database should find nothing.
	 * @throws SQLException if the search fails
	 */
	@Test
	public void test11EmptyDatabase() throws SQLException {
		Database emptyDb = new Database("jdbc:h2:mem:emptytest" + System.nanoTime());
		emptyDb.connectToDatabase();

		LessonsLearnedList results = emptyDb.searchLessons("City");
		assertTrue(results.isEmpty());

		emptyDb.closeConnection();
	}
}
