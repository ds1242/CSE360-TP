package lessons.guiLessonDetails;

import java.sql.SQLException;
import java.util.Optional;

import entityClasses.LessonRecord;
import entityClasses.User.Role;
import guiCurator.ViewCurator;
import guiUserLogin.ViewUserLogin;
import javafx.scene.control.ButtonType;
import lessons.LessonsEvaluator;
import lessons.guiContributorLessons.ViewContributorLessons;
import lessons.guiLessonExperience.ViewLessonExperience;

/*******
 * <p> Title: ControllerRoleViewer Class. </p>
 *
 * <p> Description: The Java/FX-based Lesson Details page.  This class provides the controller
 * actions based on the user's use of the JavaFX GUI widgets defined by the View class, and it
 * fills the View's form with the lesson the Model loads from the database.</p>
 *
 * <p> The class has been written assuming that the View or the Model are the only class methods
 * that can invoke these methods.  This is why each has been declared at "protected".  Do not
 * change any of these methods to public.</p>
 *
 * @author Shane McPhillips
 *
 * @version 1.00	2026-10-07 Initial version for HW2
 */

public class ControllerLessonDetails {

    /*-*******************************************************************************************

    User Interface Actions for this page

    This controller is not a class that gets instantiated.  Rather, it is a collection of protected
    static methods that can be called by the View (which is a singleton instantiated object).

     */

    /**
     * Default constructor is not used.
     */
    public ControllerLessonDetails() {
    }

    /**********
     * <p> Method: repaintTheWindow() </p>
     *
     * <p> Description: Loads the lesson from the database and fills the form with it (Story 3).
     * Each locked field is disabled and carries a closed padlock, and Delete is disabled when
     * the lesson
     * cannot be deleted, so the contributor can see what may be managed before trying.</p>
     *
     * <p> If the lesson cannot be shown (it is gone, it belongs to someone else, or the database
     * cannot be read), the form is emptied and disabled and the reason is shown instead.</p>
     */
    protected static void repaintTheWindow() {
        ViewLessonDetails.label_UserDetails.setText("User: "
            + ViewLessonDetails.theUser.getUserName());

        LessonRecord lesson = null;
        String problem = "";
        try {
            lesson = ModelLessonDetails.loadLesson(ViewLessonDetails.theLessonId);


            problem = LessonsEvaluator.evaluateCanView(lesson, ViewLessonDetails.theUser);
        } catch (SQLException e) {
            e.printStackTrace();
            problem = ModelLessonDetails.DATABASE_ERROR;
        }

        if (problem.isEmpty()) {
            fillForm(lesson);
            ViewLessonDetails.label_Message.setText("");
        }
        else {
            clearForm();
            ViewLessonDetails.showError(problem);
        }

        // Set the title for the window, display the page, and wait for the user to do something
        ViewLessonDetails.theStage.setTitle("CSE 360 Foundations: Lesson Details");
        ViewLessonDetails.theStage.setScene(ViewLessonDetails.theLessonDetailsScene);
        ViewLessonDetails.theStage.show();
    }

    /**********
     * <p> Method: performSave() </p>
     *
     * <p> Description: Called when the contributor presses "Save Changes" (Story 4). On success
     * the form is reloaded from the database, so it shows exactly what was stored. On failure
     * the form is left as typed and every error is shown.</p>
     */
    protected static void performSave() {
        String result = ModelLessonDetails.updateLesson(
            ViewLessonDetails.theLessonId,
            ViewLessonDetails.theUser.getUserName(),
            ViewLessonDetails.text_Title.getText(),
            ViewLessonDetails.text_Description.getText(),
            ViewLessonDetails.combobox_Category.getValue(),
            ViewLessonDetails.text_Effort.getText());

        if (result.isEmpty()) {
            repaintTheWindow();
            ViewLessonDetails.showSuccess("Your changes were saved.");
        }
        else {
            ViewLessonDetails.showError(result);
        }
    }

    /**********
     * <p> Method: performDelete() </p>
     *
     * <p> Description: Deletes this lesson (Story 5). The checks run first, so the contributor
     * is only asked to confirm a delete that is allowed. Choosing "Yes" deletes the lesson and
     * returns to the list; choosing "No", or closing the dialog, cancels the delete.</p>
     */
    protected static void performDelete() {
        String username = ViewLessonDetails.theUser.getUserName();
        String problem = ModelLessonDetails.checkCanDelete(ViewLessonDetails.theLessonId, username);
        if (!problem.isEmpty()) {
            ViewLessonDetails.showError(problem);
            return;
        }

        // NOTE: Optional<ButtonType> is needed to handle cases where dialog is closed abruptly
        Optional<ButtonType> result = ViewLessonDetails.alert_DeleteLesson.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) return;

        String deleteResult = ModelLessonDetails.deleteLesson(ViewLessonDetails.theLessonId,
            username);
        if (deleteResult.isEmpty())
        ViewContributorLessons.displayContributorLessons(ViewLessonDetails.theStage,
            ViewLessonDetails.theUser);
        else
        ViewLessonDetails.showError(deleteResult);
    }

    /**********
     * <p> Method: performAddExperience() </p>
     *
     * <p> Description: Takes the contributor to the Experience page for this lesson (Story 6).
     * </p>
     */
    protected static void performAddExperience() {
        String problem = ModelLessonDetails.checkCanAddExperience(ViewLessonDetails.theLessonId,
            ViewLessonDetails.theUser.getUserName());
        if (!problem.isEmpty()) {
            ViewLessonDetails.showError(problem);
            return;
        }
        ViewLessonExperience.displayLessonExperience(
            ViewLessonDetails.theStage,
            ViewLessonDetails.theUser,
            ViewLessonDetails.theLessonId,
            ViewLessonDetails.theReturnRole
        );
    }

    /**********
     * <p> Method: performToggleFieldLock(String field) </p>
     *
     * <p> Description: Called when a curator clicks the padlock beside one field. The lesson is
     * reloaded first, so the lock is flipped against what is in the database now rather than what
     * the form was filled with, and the page is repainted afterwards so the padlock and the
     * field's enabled state both follow.</p>
     *
     * @param field	LessonRecord.FIELD_TITLE, FIELD_DESCRIPTION, FIELD_CATEGORY, or FIELD_EFFORT
     */
    protected static void performToggleFieldLock(String field) {
        if (applicationMain.FoundationsMain.activeHomePage != Role.CURATOR.getRoleIndex()) {
            ViewLessonDetails.showError(ModelLessonDetails.LOCK_ROLE_ERROR);
            return;
        }

        LessonRecord lesson;
        try {
            lesson = ModelLessonDetails.loadLesson(ViewLessonDetails.theLessonId);
        } catch (SQLException e) {
            e.printStackTrace();
            ViewLessonDetails.showError(ModelLessonDetails.DATABASE_ERROR);
            return;
        }

        if (lesson == null) {
            ViewLessonDetails.showError(LessonsEvaluator.LESSON_NOT_FOUND_ERROR);
            return;
        }

        boolean locked = !isFieldLocked(lesson, field);
        String problem = ModelLessonDetails.setFieldLock(lesson.getId(), field, locked,
            ViewLessonDetails.theUser);

        repaintTheWindow();

        if (!problem.isEmpty())
        ViewLessonDetails.showError(problem);
        else
        ViewLessonDetails.showSuccess("The " + field + " field is now "
            + (locked ? "locked." : "unlocked."));
    }

    // Private helper: read one field's current lock off a lesson
    private static boolean isFieldLocked(LessonRecord lesson, String field) {
        if (field.compareTo(LessonRecord.FIELD_TITLE) == 0) return lesson.isTitleLocked();
        if (field.compareTo(LessonRecord.FIELD_DESCRIPTION) == 0) return lesson.isDescriptionLocked();
        if (field.compareTo(LessonRecord.FIELD_CATEGORY) == 0) return lesson.isCategoryLocked();
        if (field.compareTo(LessonRecord.FIELD_EFFORT) == 0) return lesson.isEffortLocked();
        return false;
    }


    /**********
     * <p> Method: performUpdate() </p>
     *
     * <p> Description: This method directs the user to the User Update Page so the user can change
     * the user account attributes. </p>
     */
    protected static void performUpdate () {
        guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewLessonDetails.theStage,
            ViewLessonDetails.theUser);
    }

    /**********
     * <p> Method: performReturn() </p>
     *
     * <p> Description: This method returns the user to the My Lessons page, which reloads the
     * list so any change made here is shown. </p>
     */
    protected static void performReturn() {
        switch (ViewLessonDetails.theReturnRole) {
            case Role.ADMIN       -> guiAdminHome.ViewAdminHome.displayAdminHome(ViewLessonDetails.theStage, ViewLessonDetails.theUser);
            case Role.CONTRIBUTOR -> ViewContributorLessons.displayContributorLessons(ViewLessonDetails.theStage, ViewLessonDetails.theUser);
            case Role.CURATOR     -> ViewCurator.displayCurator(ViewLessonDetails.theStage, ViewLessonDetails.theUser);
            case Role.VIEWER      -> guiViewerHome.ViewViewerHome.displayViewerHome(ViewLessonDetails.theStage, ViewLessonDetails.theUser);
        }
    }

    /**********
     * <p> Method: performLogout() </p>
     *
     * <p> Description: This method logs out the current user and proceeds to the normal login
     * page where existing users can log in or potential new users with a invitation code can
     * start the process of setting up an account. </p>
     */
    protected static void performLogout() {
        ViewUserLogin.displayUserLogin(ViewLessonDetails.theStage);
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

    // Private helper: show a lesson in the form, disabling each locked field and the buttons
    // that may not be used
    private static void fillForm(LessonRecord lesson) {
        ViewLessonDetails.text_Title.setText(lesson.getTitle());
        ViewLessonDetails.text_Description.setText(lesson.getDescription());
        ViewLessonDetails.combobox_Category.setValue(lesson.getCategory());
        ViewLessonDetails.text_Effort.setText(String.valueOf(lesson.getDurationHours()));

        ViewLessonDetails.label_Created.setText("Created: " + (lesson.getCreatedAt() == null ? ""
            : lesson.getCreatedAt().format(ViewLessonDetails.DATE_FORMAT)));

        boolean isCurator = applicationMain.FoundationsMain.activeHomePage == Role.CURATOR.getRoleIndex();

		ViewLessonDetails.showLock(ViewLessonDetails.label_TitleLocked,
				ViewLessonDetails.label_Title, ViewLessonDetails.text_Title,
				ViewLessonDetails.TITLE_LABEL, lesson.isTitleLocked(), isCurator);
		ViewLessonDetails.showLock(ViewLessonDetails.label_DescLocked,
				ViewLessonDetails.label_Description, ViewLessonDetails.text_Description,
				ViewLessonDetails.DESCRIPTION_LABEL, lesson.isDescriptionLocked(), isCurator);
		ViewLessonDetails.showLock(ViewLessonDetails.label_CategoryLocked,
				ViewLessonDetails.label_Category, ViewLessonDetails.combobox_Category,
				ViewLessonDetails.CATEGORY_LABEL, lesson.isCategoryLocked(), isCurator);
		ViewLessonDetails.showLock(ViewLessonDetails.label_EffortLocked,
				ViewLessonDetails.label_Effort, ViewLessonDetails.text_Effort,
				ViewLessonDetails.EFFORT_LABEL, lesson.isEffortLocked(), isCurator);

        // Story 3: a lesson with a locked field shows Delete as a grayed-out button. Story 5
        // also blocks deleting a lesson someone else has changed, so that disables it too.
        boolean isOwner = lesson.getCreatorUsername().equals(ViewLessonDetails.theUser.getUserName());
        boolean isViewer = applicationMain.FoundationsMain.activeHomePage
                == Role.VIEWER.getRoleIndex();
        boolean canEdit = isOwner && !isViewer && !lesson.isAllLocked();
        boolean canDelete = canEdit && !lesson.isAnyLocked() && !lesson.isAlteredByAnother();
        ViewLessonDetails.button_Save.setDisable(!canEdit);
        ViewLessonDetails.button_Delete.setDisable(!canDelete);
        ViewLessonDetails.button_AddExperience.setDisable(!canEdit);

        if (!isOwner) {
            ViewLessonDetails.label_LockNote.setText("This lesson belongs to "
                + lesson.getCreatorUsername() + " and is shown read only.");
        }
        else if (isViewer) {
            ViewLessonDetails.label_LockNote.setText("a viewer may only read lessons, so this "
                + "lesson is shown read only.");
        }
        else if (!canEdit) {
            ViewLessonDetails.label_LockNote.setText("every field is locked, so this lesson "
                + "is shown read only.");
        }
        else if (!canDelete) {
            ViewLessonDetails.label_LockNote.setText("locked fields cannot be edited, and "
                + "this lesson cannot be deleted.");
        }
        else {
            ViewLessonDetails.label_LockNote.setText("");
        }
    }

    // Private helper: empty and disable the form when there is no lesson that may be shown
    private static void clearForm() {
        ViewLessonDetails.text_Title.clear();
        ViewLessonDetails.text_Description.clear();
        ViewLessonDetails.combobox_Category.setValue(null);
        ViewLessonDetails.text_Effort.clear();
        ViewLessonDetails.label_Created.setText("");
        ViewLessonDetails.label_LockNote.setText("");

		// Disabled and with no padlock: there is no lesson, so nothing is locked
		ViewLessonDetails.showLock(ViewLessonDetails.label_TitleLocked,
				ViewLessonDetails.label_Title, ViewLessonDetails.text_Title,
				ViewLessonDetails.TITLE_LABEL, false, false);
		ViewLessonDetails.showLock(ViewLessonDetails.label_DescLocked,
				ViewLessonDetails.label_Description, ViewLessonDetails.text_Description,
				ViewLessonDetails.DESCRIPTION_LABEL, false, false);
		ViewLessonDetails.showLock(ViewLessonDetails.label_CategoryLocked,
				ViewLessonDetails.label_Category, ViewLessonDetails.combobox_Category,
				ViewLessonDetails.CATEGORY_LABEL, false, false);
		ViewLessonDetails.showLock(ViewLessonDetails.label_EffortLocked,
				ViewLessonDetails.label_Effort, ViewLessonDetails.text_Effort,
				ViewLessonDetails.EFFORT_LABEL, false, false);

        ViewLessonDetails.text_Title.setDisable(true);
        ViewLessonDetails.text_Description.setDisable(true);
        ViewLessonDetails.combobox_Category.setDisable(true);
        ViewLessonDetails.text_Effort.setDisable(true);
        ViewLessonDetails.button_Save.setDisable(true);
        ViewLessonDetails.button_Delete.setDisable(true);
        ViewLessonDetails.button_AddExperience.setDisable(true);
    }
}
