package guiViewerHome;

import java.sql.SQLException;

import applicationMain.Logger;
import entityClasses.LessonRecord;
import entityClasses.LessonsLearnedList;
import entityClasses.User.Role;
import guiUserLogin.ViewUserLogin;
import guiUserUpdate.ViewUserUpdate;
import javafx.collections.FXCollections;
import lessons.guiLessonDetails.ViewLessonDetails;


/*******
 * <p> Title: ControllerViewerHome Class. </p>
 *
 * <p> Description: The Java/FX-based My Lessons page.  This class provides the controller
 * actions based on the user's use of the JavaFX GUI widgets defined by the View class, and it
 * fills the View's table with the lessons the Model loads from the database.</p>
 *
 * <p> The class has been written assuming that the View or the Model are the only class methods
 * that can invoke these methods.  This is why each has been declared at "protected".  Do not
 * change any of these methods to public.</p>
 *
 * @author Shane McPhillips
 *
 * @version 1.00	2026-10-07 Initial version for HW2
 * @version 1.01	2026-10-07 View Lesson, Add Experience, and Delete Lesson actions
 */

public class ControllerViewerHome {

	/*-*******************************************************************************************

	User Interface Actions for this page

	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object).

	 */

	/**
	 * Default constructor is not used.
	 */
	public ControllerViewerHome() {
	}

	/**********
	 * <p> Method: repaintTheWindow() </p>
	 *
	 * <p> Description: Loads this contributor's lessons from the database, fills the table,
	 * and shows the page. It is called every time the page is displayed, so the table always
	 * reflects the current contents of the database (Story 2).</p>
	 *
	 * <p> If the database cannot be read, the table is emptied and the Story 2 error message is
	 * shown instead, so the contributor is never shown an out-of-date list as if it were current.
	 * </p>
	 */
	protected static void repaintTheWindow() {
		ViewViewerHome.label_UserDetails.setText("User: " + ViewViewerHome.theUser.getUserName());
		LessonsLearnedList lessons = null;
		try {
			String keywordTextString = ViewViewerHome.text_KeywordSearch.getText().trim();
			if (keywordTextString != null && !keywordTextString.isEmpty()) {
				lessons = ModelViewerHome.loadSearchedLessons(keywordTextString);
				if (lessons.isEmpty()) {
					lessons = ModelViewerHome.loadAllLessons();
				}
			} else {
				lessons = ModelViewerHome.loadAllLessons();
			}
			setTableWithLessons(lessons);
		}
		catch (SQLException e) {
			e.printStackTrace();
			ViewViewerHome.table_Lessons.setItems(FXCollections.observableArrayList());
			ViewViewerHome.label_LessonCount.setText("");
			ViewViewerHome.showError(ModelViewerHome.DATABASE_ERROR);
		}

		// Set the title for the window, display the page, and wait for the user to do something
		ViewViewerHome.theStage.setTitle("CSE 360 Foundations: View All Lessons Learned");
		ViewViewerHome.theStage.setScene(ViewViewerHome.theContributorLessonsScene);
		ViewViewerHome.theStage.show();
	}

	/**********
	 * <p> Method: performViewLesson() </p>
	 *
	 * <p> Description: Opens the lesson selected in the table on the Lesson Details page
	 * (Story 3). If nothing is selected, the lesson is gone, or it belongs to someone else, the
	 * contributor stays on this page and the reason is shown.</p>
	 */
	protected static void performViewLesson() {
		LessonRecord selected = ViewViewerHome.table_Lessons.getSelectionModel().getSelectedItem();
		if (selected != null) {
			ViewLessonDetails.displayLessonDetails(ViewViewerHome.theStage, ViewViewerHome.theUser, selected.getId(), Role.VIEWER);
		} else {
			//Display alert pop-up.
		}
	}
	
	/**
	 * Updates the lesson count label with a sentence giving the number of lessons
	 * shown in the table. The wording is singular for exactly one lesson
	 * ("There is 1 lesson to view.") and plural for any other count, including
	 * zero ("There are 0 lessons to view.").
	 *
	 * @param size the number of lessons currently shown in the table
	 */
	private static void setLessonCountLabel(int size) {
		String tempString = "There ";
		if (size == 1) {
			tempString += "is " + size + " lesson to view.";
		} else {
			tempString += "are " + size + " lessons to view.";
		}
		ViewViewerHome.label_LessonCount.setText(tempString);
	}
	
	/**
	 * Fills the lessons table with the lessons in the given list, updates the
	 * lesson count label to match, and clears any message on screen.
	 *
	 * @param list the lessons to show in the table; must not be {@code null}
	 */
	protected static void setTableWithLessons(LessonsLearnedList list) {
		ViewViewerHome.table_Lessons.setItems(FXCollections.observableArrayList(list.getLessons()));
		setLessonCountLabel(list.size());
		ViewViewerHome.label_Message.setText("");
	}
	
	/**
	 * Resets the viewer home page to its default state: clears the keyword search
	 * field and loads every lesson from the database into the table.
	 * <p>
	 * If the database cannot be read, this method handles the error itself and
	 * throws nothing. It prints the stack trace, empties the table, sets the
	 * lesson count to zero, and shows {@link ModelViewerHome#DATABASE_ERROR} to
	 * the user.
	 *
	 * @see ModelViewerHome#loadAllLessons()
	 * @see #setTableWithLessons(LessonsLearnedList)
	 */
	
	protected static void setDefaultLessonTable() {
		ViewViewerHome.text_KeywordSearch.clear();
		try {
			LessonsLearnedList learnedList = ModelViewerHome.loadAllLessons();
			setTableWithLessons(learnedList);
		} catch (SQLException e) {
			e.printStackTrace();
			ViewViewerHome.table_Lessons.setItems(FXCollections.observableArrayList());
			setLessonCountLabel(0);
			ViewViewerHome.showError(ModelViewerHome.DATABASE_ERROR);
		}
	}
	
	/**
	 * Searches for lessons that match the text in the keyword search field and
	 * shows the results in the lessons table. Spaces at the start and end of the
	 * search text are removed before searching.
	 * <p>
	 * What happens depends on the search text and the result:
	 * <ul>
	 *   <li><b>Matches found:</b> the table is filled with the matching lessons
	 *       and the lesson count label is updated.</li>
	 *   <li><b>No matches:</b> an alert tells the user that no lessons matched
	 *       the search terms and shows the terms they searched for. The table
	 *       keeps what it was showing before.</li>
	 *   <li><b>Blank search:</b> an alert tells the user to type in a category
	 *       or keyword. The database is not searched.</li>
	 *   <li><b>Database error:</b> the error is written to the {@link Logger}
	 *       and the stack trace is printed. The user sees no message, and the
	 *       table is not changed.</li>
	 * </ul>
	 *
	 * @see ModelViewerHome#loadSearchedLessons(String)
	 * @see #setTableWithLessons(LessonsLearnedList)
	 */
	
	protected static void performkeywordLessonSearch() {
		String searchTerms = ViewViewerHome.text_KeywordSearch.getText().trim();
		if (searchTerms != null  && !searchTerms.isEmpty()) { //valid search-able text.
			try {
				LessonsLearnedList learnedList = ModelViewerHome.loadSearchedLessons(searchTerms);
				if (learnedList != null && !learnedList.isEmpty()) {
					setTableWithLessons(learnedList);
				} else {
					//Spawn alert box...
					ViewViewerHome.alert_NoLessonsFound.setTitle("No Lessons Found");
					ViewViewerHome.alert_NoLessonsFound.setHeaderText("There were no lessons found "
							+ "with the search terms:");
					ViewViewerHome.alert_NoLessonsFound.setContentText("[ " + searchTerms + " ]");
					ViewViewerHome.alert_NoLessonsFound.show();
				}
			} catch (SQLException e) {
				Logger.getLogger().logError("Issue with loading a list of lessons "
						+ "by a search term! See below...");
				Logger.getLogger().logError(e.getMessage());
				e.printStackTrace();
			}
		} else { //invalid or blank text. Need to throw alert.
			ViewViewerHome.alert_NoLessonsFound.setTitle("Can't process a blank search!!!");
			ViewViewerHome.alert_NoLessonsFound.setHeaderText("To search for a specific lesson, "
					+ "try typing in a category or a word you may be looking for!");
			ViewViewerHome.alert_NoLessonsFound.setContentText("");
			ViewViewerHome.alert_NoLessonsFound.show();
		}
	}

	/**********
	 * <p> Method: performUpdate() </p>
	 *
	 * <p> Description: This method directs the user to the User Update Page so the user can change
	 * the user account attributes. </p>
	 */
	protected static void performUpdate () {
		ViewUserUpdate.displayUserUpdate(ViewViewerHome.theStage,
				ViewViewerHome.theUser);
	}

	/**********
	 * <p> Method: performLogout() </p>
	 *
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 */
	protected static void performLogout() {
		ViewUserLogin.displayUserLogin(ViewViewerHome.theStage);
	}

	/**********
	 * <p> Method: performQuit() </p>
	 *
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}
