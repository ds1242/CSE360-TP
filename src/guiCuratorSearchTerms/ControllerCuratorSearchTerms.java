package guiCuratorSearchTerms;

import java.sql.SQLException;

import entityClasses.LessonRecord;
import javafx.application.Platform;

/*******
 * <p> Title: ControllerCuratorSearchTerms Class. </p>
 *
 * <p> Description: The JavaFX-based Curator Search Terms page controller. It loads the selected
 * lesson into the read-only box, fills the search terms box when the page opens, and stores the
 * terms the curator accepts. A lesson with terms accepted earlier shows those terms; a lesson
 * with none asks the AI tool for five suggestions instead.</p>
 *
 * @author Edis Jakupovic
 */
public class ControllerCuratorSearchTerms {

    /**
     * Error message displayed when a database operation cannot be completed.
     */
    public static final String DATABASE_ERROR = ModelCuratorSearchTerms.DATABASE_ERROR;

    /**
     * Shown while an AI request is running, so the curator knows why the page is waiting.
     */
    public static final String WORKING_MESSAGE = "Asking the AI tool for search terms...";

    /**
     * Shown when the lesson selected on the Curator page is no longer in the database.
     */
    public static final String LESSON_NOT_FOUND_ERROR =
            "This lesson could not be found. Is it in the database?";

    private static LessonRecord theLesson;

    /**********
     * <p> Method: ControllerCuratorSearchTerms() </p>
     *
     * <p> Description: Default constructor for the ControllerCuratorSearchTerms class.
     * It is not directly used.</p>
     */
    public ControllerCuratorSearchTerms() {
    }

    /**********
     * <p> Method: repaintTheWindow() </p>
     *
     * <p> Description: Loads the selected lesson, shows it in the read-only box, and displays
     * the page. When the lesson already has accepted search terms those terms are shown;
     * otherwise the AI tool is asked for five suggestions. The request is started only after
     * the page has been displayed, so the curator sees the lesson while it is running.</p>
     */
    protected static void repaintTheWindow() {
        ViewCuratorSearchTerms.label_UserDetails.setText("User: " + ViewCuratorSearchTerms.theUser.getUserName());
        ViewCuratorSearchTerms.label_Message.setText("");
        ViewCuratorSearchTerms.text_Lesson.setText("");
        ViewCuratorSearchTerms.text_SearchTerms.setText("");
        ViewCuratorSearchTerms.setBusy(false);

        theLesson = null;
        String acceptedTerms = "";
        try {
            theLesson = ModelCuratorSearchTerms.loadLesson(
                    ViewCuratorSearchTerms.theLessonId);
            if (theLesson != null)
                acceptedTerms = ModelCuratorSearchTerms.loadSearchTerms(
                        ViewCuratorSearchTerms.theLessonId);
        }
        catch (SQLException e) {
            e.printStackTrace();
            ViewCuratorSearchTerms.showError(DATABASE_ERROR);
        }

        ViewCuratorSearchTerms.theStage.setTitle("CSE 360 Foundations: Lesson Search Terms");
        ViewCuratorSearchTerms.theStage.setScene(ViewCuratorSearchTerms.theCuratorSearchTermsScene);
        ViewCuratorSearchTerms.theStage.show();

        if (theLesson == null) {
            ViewCuratorSearchTerms.setBusy(true);
            if (ViewCuratorSearchTerms.label_Message.getText().isEmpty())
                ViewCuratorSearchTerms.showError(LESSON_NOT_FOUND_ERROR);
            return;
        }

        ViewCuratorSearchTerms.text_Lesson.setText(
                ModelCuratorSearchTerms.buildLessonDisplay(theLesson));

        if (!acceptedTerms.isEmpty()) {
            ViewCuratorSearchTerms.text_SearchTerms.setText(acceptedTerms);
            ViewCuratorSearchTerms.showSuccess("Showing the search terms accepted for this "
                    + "lesson. Edit them and press Accept to replace them.");
            return;
        }

        requestSuggestion();
    }

    /**********
     * <p> Method: requestSuggestion() </p>
     *
     * <p> Description: Asks the AI tool for search terms for the lesson being shown and puts
     * the reply in the search terms box. The request is handed to Platform.runLater so the
     * page finishes painting first, because the request blocks until the AI tool answers. The
     * buttons are disabled while it runs and re-enabled when it finishes, whether it
     * succeeded or failed.</p>
     */
    private static void requestSuggestion() {
        ViewCuratorSearchTerms.setBusy(true);
        ViewCuratorSearchTerms.showSuccess(WORKING_MESSAGE);

        Platform.runLater(() -> {
            try {
                String suggested = ModelCuratorSearchTerms.suggestSearchTerms(theLesson);

                if (suggested.isEmpty()) {
                    ViewCuratorSearchTerms.showError("The AI tool did not return any search "
                            + "terms. Press Suggest Again, or type the terms yourself.");
                }
                else {
                    ViewCuratorSearchTerms.text_SearchTerms.setText(suggested);
                    ViewCuratorSearchTerms.showSuccess("The AI tool suggested these search "
                            + "terms. Edit them if needed, then press Accept.");
                }
            }
            catch (Exception e) {
                ViewCuratorSearchTerms.showError("Error communicating with AI: "
                        + e.getMessage());
            }
            finally {
                ViewCuratorSearchTerms.setBusy(false);
            }
        });
    }

    /**********
     * <p> Method: performSuggestAgain() </p>
     *
     * <p> Description: Called when the curator presses "Suggest Again". Replaces whatever is
     * in the search terms box with a fresh set of suggestions from the AI tool.</p>
     */
    protected static void performSuggestAgain() {
        if (theLesson == null) {
            ViewCuratorSearchTerms.showError(LESSON_NOT_FOUND_ERROR);
            return;
        }
        requestSuggestion();
    }

    /**********
     * <p> Method: performAccept() </p>
     *
     * <p> Description: Called when the curator presses "Accept". Validates the terms in the
     * search terms box, stores them for this lesson, and shows the cleaned list that was
     * stored. The box is left as typed when the terms are rejected or the save fails, so the
     * curator can correct them and try again.</p>
     */
    protected static void performAccept() {
        if (theLesson == null) {
            ViewCuratorSearchTerms.showError(LESSON_NOT_FOUND_ERROR);
            return;
        }

        String typedTerms = ViewCuratorSearchTerms.text_SearchTerms.getText();

        String validationError = ModelCuratorSearchTerms.validateSearchTerms(typedTerms);
        if (!validationError.isEmpty()) {
            ViewCuratorSearchTerms.showError(validationError);
            return;
        }

        try {
            ModelCuratorSearchTerms.saveSearchTerms(theLesson.getId(), typedTerms,
                    ViewCuratorSearchTerms.theUser.getUserName());

            String storedTerms = ModelCuratorSearchTerms.loadSearchTerms(theLesson.getId());
            ViewCuratorSearchTerms.text_SearchTerms.setText(storedTerms);
            ViewCuratorSearchTerms.showSuccess("Search terms accepted for \""
                    + theLesson.getTitle() + "\".");
        }
        catch (SQLException e) {
            e.printStackTrace();
            ViewCuratorSearchTerms.showError(DATABASE_ERROR);
        }
    }

    /**********
     * <p> Method: performUpdate() </p>
     *
     * <p> Description: Directs the currently logged-in curator to the User Update page.</p>
     */
    protected static void performUpdate() {
        guiUserUpdate.ViewUserUpdate.displayUserUpdate(
                ViewCuratorSearchTerms.theStage, ViewCuratorSearchTerms.theUser);
    }

    /**********
     * <p> Method: performReturn() </p>
     *
     * <p> Description: Returns the curator to the Curator page, where the lesson table is
     * reloaded so any newly accepted terms are picked up on the next visit.</p>
     */
    protected static void performReturn() {
        guiCurator.ViewCurator.displayCurator(
                ViewCuratorSearchTerms.theStage, ViewCuratorSearchTerms.theUser);
    }

    /**********
     * <p> Method: performLogout() </p>
     *
     * <p> Description: Logs the current user out and returns to the login page.</p>
     */
    protected static void performLogout() {
        guiUserLogin.ViewUserLogin.displayUserLogin(ViewCuratorSearchTerms.theStage);
    }

    /**********
     * <p> Method: performQuit() </p>
     *
     * <p> Description: Terminates the application when the curator chooses to quit.</p>
     */
    protected static void performQuit() {
        System.exit(0);
    }
}
