package guiCuratorSearchTerms;

import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import lessons.LessonsEvaluator;

/*******
 * <p> Title: ViewCuratorSearchTerms Class. </p>
 *
 * <p> Description: The JavaFX-based Curator Search Terms page, built the same way as the
 * Curator page (a singleton View with static widgets, driven by
 * ControllerCuratorSearchTerms). A curator reaches it by selecting a lesson on the Curator
 * page and pressing "Add Search Terms". The lesson is shown read-only in the box at the top,
 * and the search terms box below it is filled by the AI tool when the page opens. The curator
 * can edit the terms and press "Accept" to store them, or press "Suggest Again" to ask the AI
 * tool for another set.</p>
 *
 * @author Edis Jakupovic
 */
public class ViewCuratorSearchTerms {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    protected static final String SEARCH_TERMS_LABEL = "Search terms (comma separated, up to "
            + LessonsEvaluator.SEARCH_TERMS_COUNT + "):";

    protected static Label label_PageTitle = new Label();
    protected static Label label_UserDetails = new Label();
    protected static Button button_UpdateThisUser = new Button("Account Update");
    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

    protected static Label label_Lesson = new Label("Lesson:");
    protected static TextArea text_Lesson = new TextArea();

    protected static Label label_SearchTerms = new Label(SEARCH_TERMS_LABEL);
    protected static TextArea text_SearchTerms = new TextArea();

    protected static Button button_Accept = new Button("Accept");
    protected static Button button_SuggestAgain = new Button("Suggest Again");

    protected static Label label_Message = new Label();
    protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

    protected static Button button_Return = new Button("Return");
    protected static Button button_Logout = new Button("Logout");
    protected static Button button_Quit = new Button("Quit");

    private static ViewCuratorSearchTerms theView;

    protected static Stage theStage;
    protected static Pane theRootPane;
    protected static User theUser;
    protected static int theLessonId;
    protected static Scene theCuratorSearchTermsScene;

    /**********
     * <p> Method: displayCuratorSearchTerms(Stage ps, User user, int lessonId) </p>
     *
     * <p> Description: The single entry point that displays the Curator Search Terms page.
     * Stores the current stage, logged-in curator and selected lesson, creates the View if it
     * has not already been created, and reloads the page information on every visit.</p>
     *
     * @param ps the JavaFX Stage to use
     * @param user the logged-in Curator
     * @param lessonId the database id of the lesson the terms are for
     */
    public static void displayCuratorSearchTerms(Stage ps, User user, int lessonId) {
        theStage = ps;
        theUser = user;
        theLessonId = lessonId;
        if (theView == null)
            theView = new ViewCuratorSearchTerms();
        ControllerCuratorSearchTerms.repaintTheWindow();
    }

    /**********
     * <p> Method: ViewCuratorSearchTerms() </p>
     *
     * <p> Description: Constructs the Curator Search Terms page interface. Creates the JavaFX
     * scene, configures the labels, the read-only lesson box, the editable search terms box,
     * the buttons and the message area, and connects the interface controls to their
     * corresponding ControllerCuratorSearchTerms methods.</p>
     */
    private ViewCuratorSearchTerms() {

        theRootPane = new Pane();
        theCuratorSearchTermsScene = new Scene(theRootPane, width, height);

        label_PageTitle.setText("Curator: Lesson Search Terms");
        setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

        label_UserDetails.setText("User: " + theUser.getUserName());
        setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

        setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
        button_UpdateThisUser.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performUpdate();
        });

        setupLabelUI(label_Lesson, "Arial", 18, 400, Pos.BASELINE_LEFT, 20, 108);

        text_Lesson.setLayoutX(20);
        text_Lesson.setLayoutY(136);
        text_Lesson.setPrefSize(width - 40, 190);
        text_Lesson.setFont(Font.font("Arial", 14));
        text_Lesson.setWrapText(true);
        text_Lesson.setEditable(false);
        text_Lesson.setFocusTraversable(false);

        setupLabelUI(label_SearchTerms, "Arial", 18, 400, Pos.BASELINE_LEFT, 20, 336);

        text_SearchTerms.setLayoutX(20);
        text_SearchTerms.setLayoutY(364);
        text_SearchTerms.setPrefSize(width - 40, 66);
        text_SearchTerms.setFont(Font.font("Arial", 14));
        text_SearchTerms.setWrapText(true);
        text_SearchTerms.setPromptText("The AI tool fills these in when the page opens.");

        setupButtonUI(button_Accept, "Dialog", 16, 170, Pos.CENTER, 20, 442);
        button_Accept.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performAccept();
        });

        setupButtonUI(button_SuggestAgain, "Dialog", 16, 190, Pos.CENTER, 210, 442);
        button_SuggestAgain.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performSuggestAgain();
        });

        setupLabelUI(label_Message, "Arial", 16, width - 40, Pos.TOP_LEFT, 20, 482);
        label_Message.setMaxWidth(width - 40);
        label_Message.setWrapText(true);

        setupButtonUI(button_Return, "Dialog", 18, 210, Pos.CENTER, 20, 540);
        button_Return.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performReturn();
        });

        setupButtonUI(button_Logout, "Dialog", 18, 210, Pos.CENTER, 300, 540);
        button_Logout.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performLogout();
        });

        setupButtonUI(button_Quit, "Dialog", 18, 210, Pos.CENTER, 570, 540);
        button_Quit.setOnAction((_) -> {
            ControllerCuratorSearchTerms.performQuit();
        });

        theRootPane.getChildren().addAll(label_PageTitle, label_UserDetails, button_UpdateThisUser,
                line_Separator1, label_Lesson, text_Lesson, label_SearchTerms, text_SearchTerms,
                button_Accept, button_SuggestAgain, label_Message, line_Separator4, button_Return,
                button_Logout, button_Quit);
    }

    /**********
     * <p> Method: setBusy(boolean busy) </p>
     *
     * <p> Description: Disables or re-enables the controls that start an AI request while one
     * is already running, so a second request cannot be started on top of the first.</p>
     *
     * @param busy true while an AI request is running, false once it has finished
     */
    protected static void setBusy(boolean busy) {
        button_Accept.setDisable(busy);
        button_SuggestAgain.setDisable(busy);
        text_SearchTerms.setDisable(busy);
    }

    /**********
     * <p> Method: showError(String message) </p>
     *
     * <p> Description: Displays an error message in the message label.
     * Changes the message text color to red and displays the provided text.</p>
     *
     * @param message the error message
     */
    protected static void showError(String message) {
        label_Message.setTextFill(Color.RED);
        label_Message.setText(message);
    }

    /**********
     * <p> Method: showSuccess(String message) </p>
     *
     * <p> Description: Displays a confirmation message to the user by changing
     * the message label text color to green and setting its displayed text to
     * the provided confirmation message.</p>
     *
     * @param message the confirmation message to display
     */
    protected static void showSuccess(String message) {
        label_Message.setTextFill(Color.GREEN);
        label_Message.setText(message);
    }

    /**********
     * <p> Method: setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) </p>
     *
     * <p> Description: Configures the visual appearance and positioning of a
     * JavaFX label. Sets the label's font, minimum width, alignment, and layout
     * coordinates based on the provided parameters.</p>
     *
     * @param l the JavaFX label to configure
     * @param ff the font family to apply
     * @param f the font size
     * @param w the minimum width of the label
     * @param p the alignment of the label
     * @param x the horizontal layout position
     * @param y the vertical layout position
     */
    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    /**********
     * <p> Method: setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) </p>
     *
     * <p> Description: Configures the visual appearance and positioning of a
     * JavaFX button. Sets the button's font, minimum width, alignment, and layout
     * coordinates based on the provided parameters.</p>
     *
     * @param b the JavaFX button to configure
     * @param ff the font family to apply
     * @param f the font size
     * @param w the minimum width of the button
     * @param p the alignment of the button
     * @param x the horizontal layout position
     * @param y the vertical layout position
     */
    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}
