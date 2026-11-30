package guiViewerHome;

import java.sql.SQLException;

import entityClasses.LessonRecord;
import entityClasses.LessonsLearnedList;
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

		try {
			LessonsLearnedList lessons = ModelViewerHome.loadAllLessons();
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
		ViewLessonDetails.displayLessonDetails(ViewViewerHome.theStage,
				ViewViewerHome.theUser, selected.getId());
	}
	
	private static void setLessonCountLabel(int size) {
		String tempString = "There ";
		if (size == 1) {
			tempString += "is " + size + " lesson to view.";
		} else {
			tempString += "are " + size + " lessons to view.";
		}
		ViewViewerHome.label_LessonCount.setText(tempString);
	}
	
	protected static void setTableWithLessons(LessonsLearnedList list) {
		ViewViewerHome.table_Lessons.setItems(FXCollections.observableArrayList(list.getLessons()));
		setLessonCountLabel(list.size());
		ViewViewerHome.label_Message.setText("");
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
