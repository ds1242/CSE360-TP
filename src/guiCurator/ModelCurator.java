package guiCurator;

import java.sql.SQLException;

import database.Database;
import entityClasses.User;
import lessons.lessonLock.LessonLock;

/*******
 * <p> Title: ModelCurator Class. </p>
 *
 * <p> Description: The data half of the Curator page. It owns the database work the page needs
 * that is not a plain read, which currently is changing a lesson's locks through LessonLock. </p>
 *
 * <p> Copyright: Andrew Kannas © 2026 </p>
 */
public class ModelCurator {

    private static Database database;

    /**********
     * <p> Method: ModelCurator() </p>
     *
     * <p> Description: Default constructor for the ModelCurator class. It is not directly
     * used.</p>
     */
    public ModelCurator() {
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
     * <p> Method: setLessonLock(int lessonId, boolean locked, User requester) </p>
     *
     * <p> Description: Locks or unlocks every field of one lesson. The request goes through
     * LessonLock, so the curator rule is decided in one place rather than by this page, and a
     * requester who is not a curator changes nothing.</p>
     *
     * @param lessonId the unique database identifier of the lesson
     * @param locked true to lock every field, false to unlock them
     * @param requester the user asking for the change
     * @return true if the locks were changed, false if the requester may not change them
     * @throws SQLException if the locks cannot be written
     */
    protected static boolean setLessonLock(int lessonId, boolean locked, User requester)
    throws SQLException {
        return new LessonLock(db()).setLessonLock(lessonId, locked, requester);
    }
}
