package guiCuratorSearchTerms;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.LessonRecord;
import guiAITools.ModelAITools;
import lessons.LessonsEvaluator;

/*******
 * <p> Title: ModelCuratorSearchTerms Class. </p>
 *
 * <p> Description: The data half of the Curator Search Terms page. It reads the lesson the
 * curator selected, asks the AI tool for search terms for that lesson, shapes the reply into a
 * clean comma separated list, and stores the list the curator accepts. None of these methods
 * touch the GUI, so the test bed can run exactly the work the page does.</p>
 *
 * @author Edis Jakupovic
 */
public class ModelCuratorSearchTerms {

    /**
     * Error message displayed when a database operation cannot be completed.
     */
    public static final String DATABASE_ERROR = "Unable to connect to database at this time...";

    /**
     * The AI tool category this page uses, passed to ModelAITools.suggestSearchTerms.
     */
    public static final String AI_CATEGORY = "SearchTerms";

    private static Database database;

    /**********
     * <p> Method: ModelCuratorSearchTerms() </p>
     *
     * <p> Description: Default constructor for the ModelCuratorSearchTerms class.
     * It is not directly used.</p>
     */
    public ModelCuratorSearchTerms() {
    }

    /**********
     * <p> Method: setDatabase(Database db) </p>
     *
     * <p> Description: Sets the database instance used by this class. Allows a separate
     * database to be provided for testing purposes, such as an in-memory H2 database. If no
     * database is assigned, the application's default database is used.</p>
     *
     * @param db the database instance to use
     */
    public static void setDatabase(Database db) {
        database = db;
    }

    /**********
     * <p> Method: db() </p>
     *
     * <p> Description: Retrieves the currently assigned database instance. Uses the
     * application's default database if no alternate database has been assigned.
     * Throws an exception if no database has been initialized.</p>
     *
     * @return the active database instance
     * @throws SQLException if no database has been initialized
     */
    private static Database db() throws SQLException {
        Database d = (database != null) ? database : applicationMain.FoundationsMain.database;
        if (d == null) {
            throw new SQLException("Database has not been initialized.");
        }
        return d;
    }

    /**********
     * <p> Method: loadLesson(int lessonId) </p>
     *
     * <p> Description: Retrieves the lesson the curator selected so the page can show its
     * text above the search terms box.</p>
     *
     * @param lessonId the unique database identifier of the lesson
     * @return the requested lesson record, or null if no matching lesson exists
     * @throws SQLException if the database cannot be accessed
     */
    protected static LessonRecord loadLesson(int lessonId) throws SQLException {
        return db().getLesson(lessonId);
    }

    /**********
     * <p> Method: loadSearchTerms(int lessonId) </p>
     *
     * <p> Description: Retrieves the search terms already accepted for a lesson. A lesson
     * whose terms have never been accepted returns an empty string, which is how the page
     * decides to ask the AI tool for a fresh suggestion instead.</p>
     *
     * @param lessonId the unique database identifier of the lesson
     * @return the accepted terms, or an empty string if the lesson has none
     * @throws SQLException if the database cannot be accessed
     */
    protected static String loadSearchTerms(int lessonId) throws SQLException {
        return db().getLessonSearchTerms(lessonId);
    }

    /**********
     * <p> Method: saveSearchTerms(int lessonId, String searchTerms, String acceptedBy) </p>
     *
     * <p> Description: Stores the search terms the curator accepted for a lesson, replacing
     * any terms accepted earlier. The terms are normalized first, so what is stored is the
     * same clean list no matter how the curator spaced or ordered the commas.</p>
     *
     * @param lessonId the unique database identifier of the lesson
     * @param searchTerms the terms shown in the search terms box
     * @param acceptedBy the user name of the curator accepting the terms
     * @throws SQLException if the terms cannot be saved
     */
    protected static void saveSearchTerms(int lessonId, String searchTerms, String acceptedBy)
            throws SQLException {
        db().setLessonSearchTerms(lessonId, normalizeTerms(searchTerms), acceptedBy);
    }

    /**********
     * <p> Method: suggestSearchTerms(LessonRecord lesson) </p>
     *
     * <p> Description: Asks the AI tool for search terms for one lesson. The lesson's title,
     * category and description are sent as the body text, and the reply is normalized before
     * it is returned, because the AI tool is asked for a comma separated line but does not
     * always return exactly that.</p>
     *
     * @param lesson the lesson to suggest search terms for
     * @return up to five suggested terms as a comma separated string
     * @throws Exception if the AI request fails
     */
    protected static String suggestSearchTerms(LessonRecord lesson) throws Exception {
        String suggestion = ModelAITools.suggestSearchTerms(AI_CATEGORY, buildLessonBody(lesson));
        return normalizeTerms(suggestion);
    }

    /**********
     * <p> Method: buildLessonBody(LessonRecord lesson) </p>
     *
     * <p> Description: Builds the lesson text sent to the AI tool. The title and category are
     * labeled so the AI tool can tell them apart from the lesson body itself.</p>
     *
     * @param lesson the lesson to describe
     * @return the lesson text, or an empty string if no lesson was given
     */
    protected static String buildLessonBody(LessonRecord lesson) {
        if (lesson == null) return "";

        StringBuilder body = new StringBuilder();
        body.append("Title: ").append(lesson.getTitle()).append("\n");
        body.append("Category: ").append(lesson.getCategory()).append("\n");
        body.append("Lesson: ").append(lesson.getDescription());
        return body.toString();
    }

    /**********
     * <p> Method: buildLessonDisplay(LessonRecord lesson) </p>
     *
     * <p> Description: Builds the read-only lesson text shown in the box at the top of the
     * page, so the curator can judge the suggested terms against the lesson they belong to.</p>
     *
     * @param lesson the lesson to describe
     * @return the text to display, or an empty string if no lesson was given
     */
    protected static String buildLessonDisplay(LessonRecord lesson) {
        if (lesson == null) return "";

        StringBuilder display = new StringBuilder();
        display.append("Title: ").append(lesson.getTitle()).append("\n");
        display.append("Category: ").append(lesson.getCategory()).append("\n");
        display.append("Contributor: ").append(lesson.getCreatorUsername()).append("\n\n");
        display.append(lesson.getDescription());
        return display.toString();
    }

    /**********
     * <p> Method: normalizeTerms(String rawTerms) </p>
     *
     * <p> Description: Turns whatever arrives into the one list shape this page stores. Each
     * line and each comma starts a new term, bullet and numbering characters the AI tool may
     * have added are stripped, blank and repeated terms are dropped, and no more than
     * SEARCH_TERMS_COUNT terms are kept. Comparison is case-insensitive, so "H2" and "h2" are
     * the same term, and the first spelling is the one kept.</p>
     *
     * @param rawTerms the terms as typed by the curator or returned by the AI tool
     * @return the cleaned terms as a comma separated string, or an empty string if none remain
     */
    protected static String normalizeTerms(String rawTerms) {
        if (rawTerms == null) return "";

        List<String> terms = new ArrayList<>();
        List<String> seen = new ArrayList<>();

        for (String piece : rawTerms.split("[,\n\r]")) {
            String term = stripListMarkers(piece);

            if (term.isEmpty()) continue;

            if (seen.contains(term.toLowerCase())) continue;

            seen.add(term.toLowerCase());
            terms.add(term);

            if (terms.size() == LessonsEvaluator.SEARCH_TERMS_COUNT) break;
        }

        return String.join(", ", terms);
    }

    /**********
     * <p> Method: stripListMarkers(String term) </p>
     *
     * <p> Description: Removes the bullet, dash, numbering and quotation characters an AI
     * reply often carries, leaving the term itself.</p>
     *
     * @param term one piece of the AI reply or of the curator's text
     * @return the trimmed term without its list markers
     */
    private static String stripListMarkers(String term) {
        String cleaned = term.trim();

        int start = 0;
        while (start < cleaned.length()) {
            char c = cleaned.charAt(start);
            if (c == '+' || c == '-' || c == '*' || c == '.' || c == ')' || c == '"'
                    || c == '\'' || c == ' ' || Character.isDigit(c))
                start++;
            else
                break;
        }
        cleaned = cleaned.substring(start);

        int end = cleaned.length();
        while (end > 0) {
            char c = cleaned.charAt(end - 1);
            if (c == '.' || c == '"' || c == '\'' || c == ' ')
                end--;
            else
                break;
        }
        return cleaned.substring(0, end);
    }

    /**********
     * <p> Method: validateSearchTerms(String searchTerms) </p>
     *
     * <p> Description: Checks the terms the curator is about to accept, using the same
     * evaluator the rest of the lessons code uses.</p>
     *
     * @param searchTerms the terms shown in the search terms box
     * @return "" if the terms may be accepted, otherwise the error messages to display
     */
    protected static String validateSearchTerms(String searchTerms) {
        return LessonsEvaluator.evaluateSearchTerms(searchTerms);
    }
}
