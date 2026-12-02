package lessons.guiLessonDetails;

import java.time.format.DateTimeFormatter;

import entityClasses.LessonRecord;
import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.User.Role;
import lessons.LessonsEvaluator;


/*******
 * <p> Title: ViewRoleViewer Class. </p>
 *
 * <p> Description: The Java/FX-based Lesson Details page. A contributor reaches it by selecting
 * a lesson on the My Lessons page and pressing "View Lesson". It shows all of the lesson's core
 * information (Story 3), lets the contributor change the fields that are not locked and save
 * them (Story 4), and delete the lesson (Story 5).</p>
 *
 * <p> A locked field is disabled (grayed out) and carries a closed padlock, so the
 * contributor can tell at a glance which fields can be managed. When any field is locked, the
 * Delete button is grayed out as well.</p>
 *
 * <p> The page follows the same three-area layout as the other Foundations pages, and the form
 * uses the same positions as the Create Lesson page so the two look alike.</p>
 *
 * @author Shane McPhillips
 *
 * @version 1.00	2026-10-07 Initial version for HW2
 */

public class ViewLessonDetails {

	/*-*******************************************************************************************

	Attributes

	 */

	// These are the application values required by the user interface
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// The date format used for the creation date, matching the My Lessons table
	protected static final DateTimeFormatter DATE_FORMAT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // The field labels. A field's lock state is shown by the padlock beside it, not in the label
	protected static final String TITLE_LABEL = "Title (" + LessonsEvaluator.TITLE_MIN + "-"
			+ LessonsEvaluator.TITLE_MAX + " characters):";
	protected static final String DESCRIPTION_LABEL = "Description ("
			+ LessonsEvaluator.DESCRIPTION_MIN + "-2,000 characters):";
	protected static final String CATEGORY_LABEL = "Category:";
	protected static final String EFFORT_LABEL = "Effort (hours):";

	/** Shown beside a field whose value is locked */
    protected static final String LOCKED_ICON = "\uf023";
	/** Shown beside a field a curator may still lock */
	protected static final String UNLOCKED_ICON = "\uf09c";

	// GUI Area 1: It informs the user about the purpose of this page, whose account is being used,
	// and a button to allow this user to update the account settings
	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");

	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator1 = new Line(20, 95, width-20, 95);

	// GUI Area 2: the lesson's creation date, a note explaining locks, and the lesson form
	protected static Label label_Created = new Label();
	protected static Label label_LockNote = new Label();

    protected static Label label_TitleLocked = new Label();
    protected static Label label_DescLocked = new Label();
    protected static Label label_CategoryLocked = new Label();
    protected static Label label_EffortLocked = new Label();

	protected static Label label_Title = new Label(TITLE_LABEL);
	protected static TextField text_Title = new TextField();

	protected static Label label_Description = new Label(DESCRIPTION_LABEL);
	protected static TextArea text_Description = new TextArea();
	protected static Label label_DescriptionCount = new Label();

	protected static Label label_Category = new Label(CATEGORY_LABEL);
	protected static ComboBox <String> combobox_Category = new ComboBox <String>();

	protected static Label label_Effort = new Label(EFFORT_LABEL);
	protected static TextField text_Effort = new TextField();

	protected static Button button_Save = new Button("Save Changes");
	protected static Button button_Delete = new Button("Delete Lesson");
	protected static Button button_AddExperience = new Button("Add Experience");
	protected static Alert alert_DeleteLesson = new Alert(AlertType.CONFIRMATION);

	// The message area shows either the errors (red) or a confirmation (green)
	protected static Label label_Message = new Label();

	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator4 = new Line(20, 525, width-20,525);

	// GUI Area 3: This is last of the GUI areas.  It is used for returning to the My Lessons
	// page, quitting the application, and logging out.
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	// This is the end of the GUI objects for the page.

	// These attributes are used to configure the page and populate it with this user's information
	private static ViewLessonDetails theView;		// Used to determine if instantiation of the
													// class is needed

	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets
	protected static User theUser;				// The current logged in User
	protected static int theLessonId;			// The database id of the lesson being shown

	protected static Scene theLessonDetailsScene;	// The shared Scene each invocation populates
    protected static Role theReturnRole;		// Which page Return goes back to


	/*-*******************************************************************************************

	Constructors

	 */

	/**********
	 * <p> Method: displayLessonDetails(Stage ps, User user, int lessonId) </p>
	 *
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the Lesson Details page to be displayed.
	 *
	 * It first sets up every shared attribute so we don't have to pass parameters.  It then
	 * checks to see if the page has been set up.  If not, it instantiates the class and
	 * initializes all the static aspects of the GUI widgets.
	 *
	 * Finally, it asks the Controller to load the lesson and show the page.  Only the lesson's id
	 * is passed in, not the lesson itself, so the page always shows the lesson as it is in the
	 * database now.</p>
	 *
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 *
	 * @param user specifies the User (the contributor) viewing the lesson
	 *
	 * @param lessonId specifies the database id of the lesson to show
	 *
	 */
 	public static void displayLessonDetails(Stage ps, User user, int lessonId) {
		displayLessonDetails(ps, user, lessonId, Role.CONTRIBUTOR);
	}

    /**********
     * <p> Method: displayLessonDetails(Stage ps, User user, int lessonId, Role returnRole) </p>
     *
     * <p> Description: Displays the Lesson Details page and records which role's page the
     * Return button goes back to, so a curator returns to the Curator page and a viewer to the
     * View All Lessons page instead of landing on the contributor's My Lessons page.</p>
     *
     * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
     *
     * @param user specifies the User viewing the lesson
     *
     * @param lessonId specifies the database id of the lesson to show
     *
     * @param returnRole specifies the role whose page the Return button goes back to
     *
     */
    public static void displayLessonDetails(Stage ps, User user, int lessonId, Role returnRole) {
        theStage = ps;
        theUser = user;
        theLessonId = lessonId;
        theReturnRole = returnRole;
        if (theView == null) theView = new ViewLessonDetails();	// Instantiate singleton
        ControllerLessonDetails.repaintTheWindow();
    }

	/**********
	 * <p> Method: ViewRoleViewer() </p>
	 *
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object.</p>
	 *
	 * <p> This is a singleton and is only performed once.  Subsequent uses fill in the changeable
	 * fields using the displayLessonDetails method.</p>
	 *
	 */
	private ViewLessonDetails() {

		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theLessonDetailsScene = new Scene(theRootPane, width, height);

		// GUI Area 1
		label_PageTitle.setText("Lesson Details");
		setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

		setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> {ControllerLessonDetails.performUpdate(); });

		// GUI Area 2: the form. Labels sit in a left column at x = 20 and the inputs in a right
		// column at x = 270, as on the Create Lesson page.
		setupLabelUI(label_Created, "Arial", 14, 240, Pos.BASELINE_LEFT, 20, 105);
		setupLabelUI(label_LockNote, "Arial", 14, 510, Pos.BASELINE_LEFT, 270, 105);
		label_LockNote.setTextFill(Color.DARKORANGE);

		setupLabelUI(label_TitleLocked, "Arial", 14, 15, Pos.BASELINE_LEFT, 5, 142);
		label_TitleLocked.setOnMouseClicked((_) -> {
			ControllerLessonDetails.performToggleFieldLock(LessonRecord.FIELD_TITLE); });
		setupLabelUI(label_Title, "Arial", 16, 240, Pos.BASELINE_LEFT, 20, 142);
		setupTextUI(text_Title, 510, 270, 138);

		setupLabelUI(label_DescLocked, "Arial", 14, 15, Pos.BASELINE_LEFT, 5, 182);
		label_DescLocked.setOnMouseClicked((_) -> {
			ControllerLessonDetails.performToggleFieldLock(LessonRecord.FIELD_DESCRIPTION); });
		setupLabelUI(label_Description, "Arial", 16, 240, Pos.BASELINE_LEFT, 20, 182);
		text_Description.setWrapText(true);
		text_Description.setFont(Font.font("Arial", 14));
		text_Description.setLayoutX(270);
		text_Description.setLayoutY(178);
		text_Description.setPrefSize(510, 100);

		// A live character count helps the contributor stay within the description limits
		setupLabelUI(label_DescriptionCount, "Arial", 12, 240, Pos.BASELINE_LEFT, 20, 208);
		text_Description.textProperty().addListener((_, _, newValue) -> {
			label_DescriptionCount.setText(newValue.trim().length() + " characters");
		});

		setupLabelUI(label_CategoryLocked, "Arial", 14, 15, Pos.BASELINE_LEFT, 5, 295);
		label_CategoryLocked.setOnMouseClicked((_) -> {
			ControllerLessonDetails.performToggleFieldLock(LessonRecord.FIELD_CATEGORY); });
		setupLabelUI(label_Category, "Arial", 16, 240, Pos.BASELINE_LEFT, 20, 295);
		combobox_Category.getItems().setAll(LessonsEvaluator.CATEGORIES);
		combobox_Category.setPromptText("<Select a Category>");
		combobox_Category.setLayoutX(270);
		combobox_Category.setLayoutY(291);
		combobox_Category.setPrefWidth(250);

		setupLabelUI(label_EffortLocked, "Arial", 14, 15, Pos.BASELINE_LEFT, 5, 335);
		label_EffortLocked.setOnMouseClicked((_) -> {
			ControllerLessonDetails.performToggleFieldLock(LessonRecord.FIELD_EFFORT); });
		setupLabelUI(label_Effort, "Arial", 16, 240, Pos.BASELINE_LEFT, 20, 335);
		setupTextUI(text_Effort, 120, 270, 331);

		setupButtonUI(button_Save, "Dialog", 16, 150, Pos.CENTER, 270, 375);
		button_Save.setOnAction((_) -> {ControllerLessonDetails.performSave(); });

		setupButtonUI(button_Delete, "Dialog", 16, 150, Pos.CENTER, 430, 375);
		button_Delete.setOnAction((_) -> {ControllerLessonDetails.performDelete(); });

		setupButtonUI(button_AddExperience, "Dialog", 16, 170, Pos.CENTER, 610, 375);
		button_AddExperience.setOnAction((_) -> {ControllerLessonDetails.performAddExperience(); });

		// The delete confirmation follows the Admin Delete User page: Yes deletes, No cancels
		alert_DeleteLesson.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
		alert_DeleteLesson.setTitle("Delete Lesson Confirmation");
		alert_DeleteLesson.setHeaderText("You are about to permanently delete this lesson!");
		alert_DeleteLesson.setContentText("Do you want to delete this lesson?");

		// The message area wraps so several validation errors can be shown at once
		setupLabelUI(label_Message, "Arial", 15, width - 40, Pos.TOP_LEFT, 20, 420);
		label_Message.setMaxWidth(width - 40);
		label_Message.setPrefHeight(100);
		label_Message.setWrapText(true);

		// GUI Area 3
		setupButtonUI(button_Return, "Dialog", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {ControllerLessonDetails.performReturn(); });

		setupButtonUI(button_Logout, "Dialog", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {ControllerLessonDetails.performLogout(); });

		setupButtonUI(button_Quit, "Dialog", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {ControllerLessonDetails.performQuit(); });

		// This is the end of the GUI initialization code

		// Place all of the widget items into the Root Pane's list of children
		theRootPane.getChildren().addAll(
			label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,
			label_Created, label_LockNote,
			label_TitleLocked, label_Title, text_Title,
            label_DescLocked, label_Description, text_Description, label_DescriptionCount,
			label_CategoryLocked, label_Category, combobox_Category,
            label_EffortLocked, label_Effort, text_Effort,
			button_Save, button_Delete, button_AddExperience, label_Message,
			line_Separator4, button_Return, button_Logout, button_Quit);
	}


	/*-********************************************************************************************

	Display helpers used by the Controller

	 */

    /**********
     * Show whether one field is locked. A locked field is disabled (grayed out) and carries a
     * closed padlock. A curator also sees an open padlock beside an unlocked field, because that
     * padlock is what they click to lock it; everyone else sees a padlock only when the field is
     * locked.
     *
     * @param lockIcon	the padlock beside the field
     * @param label		the field's label
     * @param input		the field's input widget
     * @param text		the label text
     * @param isLocked	true if the field is locked
     * @param isCurator	true if the logged-in user may change this lock
     */
    protected static void showLock(
        Label lockLabel,
        Label label,
        Control input,
        String text,
        boolean isLocked,
        boolean isCurator
    ) {
        label.setText(text);
        input.setDisable(isLocked);
        lockLabel.setText(isLocked ? LOCKED_ICON : UNLOCKED_ICON);
        lockLabel.setFont(Font.font("Arial", isLocked ? 14 : 12));
        lockLabel.setTextFill(isLocked ? Color.RED : Color.GREEN);
        lockLabel.setVisible(isLocked || isCurator);
        lockLabel.setCursor(isCurator ? Cursor.HAND : Cursor.DEFAULT);
    }

	/**********
	 * Show one or more error messages in red.
	 *
	 * @param message	the error message(s), one per line
	 */
	protected static void showError(String message) {
		label_Message.setTextFill(Color.RED);
		label_Message.setText(message);
	}

	/**********
	 * Show a confirmation message in green.
	 *
	 * @param message	the confirmation message
	 */
	protected static void showSuccess(String message) {
		label_Message.setTextFill(Color.GREEN);
		label_Message.setText(message);
	}


	/*-********************************************************************************************

	Helper methods to reduce code length

	 */

	/**********
	 * Private local method to initialize the standard fields for a label
	 *
	 * @param l		The Label object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Label
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x,
			double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	/**********
	 * Private local method to initialize the standard fields for a text field
	 *
	 * @param t		The TextField object to be initialized
	 * @param w		The width of the TextField
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupTextUI(TextField t, double w, double x, double y){
		t.setFont(Font.font("Arial", 14));
		t.setPrefWidth(w);
		t.setLayoutX(x);
		t.setLayoutY(y);
	}

	/**********
	 * Private local method to initialize the standard fields for a button
	 *
	 * @param b		The Button object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x,
			double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
}
