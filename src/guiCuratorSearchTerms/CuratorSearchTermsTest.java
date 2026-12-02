package guiCuratorSearchTerms;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import database.Database;
import entityClasses.LessonRecord;
import lessons.LessonsEvaluator;

/*******
 * <p> Title: CuratorSearchTermsTest Class. </p>
 *
 * <p> Description: Tests for the curator search terms epic: a reply is cleaned into a list
 * of at most five distinct terms, a curator may not accept a list that breaks the limits, the
 * accepted list replaces whatever was stored before, and a lesson is then found by a term that
 * appears nowhere in its own text.
 *
 * Each test runs against its own in-memory H2 database. </p>
 *
 * @author Edis Jakupovic
 *
 */
public class CuratorSearchTermsTest {
    private Database db;

    /**********
	 * fresh database per test. The name is unique so JUnit may run the tests in any order, and
	 * DB_CLOSE_DELAY=-1 keeps the database alive for the whole test rather than discarding it
	 * when the first statement finishes.
     */
    @BeforeEach
    public void setUp() throws SQLException {
        db = new Database("jdbc:h2:mem:terms_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        db.connectToDatabase();
        ModelCuratorSearchTerms.setDatabase(db);
    }

    private LessonRecord lesson() throws SQLException {
        return db.createLesson("aaa", "bbb", "Other", 1.0f, "user1");
    }

    /**********
     * A comma or a newline starts a new term, and spacing, repeats and a longer than wanted
     * list are all tidied before the curator sees them.
     */
    @Test
    @DisplayName("a reply is cleaned into at most five distinct terms")
    public void replyIsNormalized() {
        assertEquals(
            "t1, t2, t3",
            ModelCuratorSearchTerms.normalizeTerms(" t1 \n t2 ,, T1\nt3 ")
        );
        assertEquals(
            "t1, t2, t3, t4, t5",
            ModelCuratorSearchTerms.normalizeTerms("t1,t2,t3,t4,t5,t6,t7")
        );
        assertEquals("", ModelCuratorSearchTerms.normalizeTerms(null));
    }

    /**********
     * Accept is refused when the box is empty, holds more than five terms, or holds a term too
     * short to be worth searching for.
     */
    @Test
    @DisplayName("search terms outside the limits are refused")
    public void limitsAreEnforced() {
        assertEquals("", ModelCuratorSearchTerms.validateSearchTerms("t1, t2"));
        assertEquals(LessonsEvaluator.SEARCH_TERMS_EMPTY_ERROR,
            ModelCuratorSearchTerms.validateSearchTerms("   "));
        assertEquals(LessonsEvaluator.SEARCH_TERMS_COUNT_ERROR,
            ModelCuratorSearchTerms.validateSearchTerms("t1,t2,t3,t4,t5,t6"));
        assertEquals(LessonsEvaluator.SEARCH_TERM_LENGTH_ERROR,
            ModelCuratorSearchTerms.validateSearchTerms("x, t2"));
    }

    /**********
     * A lesson starts with no terms, stores the cleaned list when the curator accepts, and keeps
     * only the most recent list when the curator accepts again.
     */
    @Test
    @DisplayName("accepting search terms stores list and replaces the previous one")
    public void acceptingReplacesTheStoredList() throws SQLException {
        int id = lesson().getId();
        assertEquals("", db.getLessonSearchTerms(id));

        ModelCuratorSearchTerms.saveSearchTerms(id, " t1 , T1 , t2 ", "user2");
        assertEquals("t1, t2", db.getLessonSearchTerms(id));

        ModelCuratorSearchTerms.saveSearchTerms(id, "t3", "user2");
        assertEquals("t3", db.getLessonSearchTerms(id));
    }

    /**********
     * The point of the epic: a search matches a term the curator accepted even though the word
     * is in neither the title, the description nor the category.
     */
    @Test
    @DisplayName("search term finds a lesson")
    public void searchMatchesAnAcceptedTerm() throws SQLException {
        int id = lesson().getId();
        assertTrue(db.searchLessons("zz").getLessons().isEmpty());

        ModelCuratorSearchTerms.saveSearchTerms(id, "zz", "user2");

        assertEquals(1, db.searchLessons("zz").size());
        assertEquals(id, db.searchLessons("zz").getLesson(0).getId());
    }
}
