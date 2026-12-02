package guiViewerHome;

import java.sql.SQLException;

import database.Database;
import entityClasses.LessonsLearnedList;

/*******
 * <p> Title: ModelViewerHome Class. </p>
 *
 * <p> Description: The My Lessons Page Model.  This class gets the logged-in contributor's
 * lessons from the application's Database, and decides whether the lesson selected in the table
 * may be viewed (Story 3), given experience (Story 6), or deleted (Story 5).</p>
 *
 * <p> Only the contributor's own lessons are requested. The filtering is done by the database
 * query rather than by hiding rows in the GUI, so another contributor's lessons are never loaded
 * into this page at all (Story 2).</p>
 *
 * <p> Every check reloads the selected lesson from the database first. The table may have been
 * filled some time ago, and the lesson may since have been deleted or locked; checking the row
 * in the table would miss that.</p>
 *
 * @author Shane McPhillips
 *
 * @version 1.00	2026-10-07 Initial version for HW2
 * @version 1.01	2026-10-07 View, Add Experience, and Delete checks for Stories 3, 5, and 6
 */

public class ModelViewerHome {

	/** Shown when the lessons cannot be read from the database (worded as in Story 2) */
	protected static final String DATABASE_ERROR = "Unable to connect to database at this time...";

	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/**
	 * Default constructor is not used.
	 */
	public ModelViewerHome() {
	}

	/**********
	 * <p> Method: loadMyLessons(String) </p>
	 *
	 * <p> Description: Loads every lesson created by the given contributor, newest first.</p>
	 *
	 * @param username	the logged-in contributor
	 * @return a LessonsLearnedList holding that contributor's lessons (possibly empty)
	 * @throws SQLException if the database cannot be read; the Controller turns this into
	 * 			the DATABASE_ERROR message
	 */
	protected static LessonsLearnedList loadAllLessons() throws SQLException {
		return theDatabase.getAllLessons();
	}
	
	/**
	 * Searches the database for lessons that match the given search terms.
	 * The search itself is done by the database; this method passes it along.
	 *
	 * @param searchterms the text to search for in each lesson's title,
	 *                    description, and category
	 * @return the matching lessons; empty if no lessons match or the search
	 *         text is blank, never {@code null}
	 * @throws SQLException if the lessons cannot be read from the database
	 * @see Database#searchLessons(String)
	 */
	protected static LessonsLearnedList loadSearchedLessons(String searchterms) throws SQLException {
		return theDatabase.searchLessons(searchterms);
	}
}
