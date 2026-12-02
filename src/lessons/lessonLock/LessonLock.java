package lessons.lessonLock;

import java.sql.SQLException;

import database.Database;
import entityClasses.LessonRecord;
import entityClasses.User;

/*******
 * <p> Title: LessonLockPrototype Class. </p>
 *
 * <p> Description: The prototype for the TP3 curator locking aspect.  It answers
 * one question before any lock reaches the database: is the user making the request allowed to
 * change this lock?
 *
 * The prototype sits in front of Database.setLessonFieldLock rather than replacing it.  That
 * method takes a lesson id and a field name but no requester, so it performs the change for
 * whoever calls it. Wrapping it keeps the TP2 class untouched while giving the
 * lock a single place where the rule is decided, which is what the rest of the aspect can be built on.
 * </p>
 *
 * @author Edis Jakupovic
 *
 */
public class LessonLock {

	/*
	 * The database this prototype locks lessons in.  It is supplied by the caller rather than
	 * taken from FoundationsMain, so the tests can hand over an in-memory database and never
	 * touch the one in the user's home directory.
	 */
	private final Database theDatabase;

	/*****
	 * <p> Method: LessonLockPrototype(Database theDatabase) </p>
	 *
	 * @param theDatabase is the already connected database the locks are stored in
	 *
	 */
	public LessonLock(Database theDatabase) {
		this.theDatabase = theDatabase;
	}

	/*****
	 * <p> Method: boolean setFieldLock(int lessonId, String field, boolean locked,
	 * 		User requester) </p>
	 *
	 * <p> Description: Sets or clears the lock on one field of one lesson, but only when the
	 * requester holds the curator role.</p>
	 *
	 * @param lessonId is the database id of the lesson
	 *
	 * @param field is LessonRecord.FIELD_TITLE, FIELD_DESCRIPTION, FIELD_CATEGORY, or FIELD_EFFORT
	 *
	 * @param locked is true to lock the field, false to unlock it
	 *
	 * @param requester is the user asking for the change
	 *
	 * @return true if the lock was changed, false if the requester is not a curator, the field
	 * 		name is not recognized, or no lesson has that id
	 *
	 * @throws SQLException when the lock cannot be changed
	 *
	 */
	public boolean setFieldLock(int lessonId, String field, boolean locked, User requester)
			throws SQLException {

		// The authorization decision comes first, before the lesson is read
		// or any statement is prepared.
		if (!isCurator(requester)) return false;

		return theDatabase.setLessonFieldLock(lessonId, field, locked);
	}

	/*****
	 * <p> Method: boolean setFieldLock(int lessonId, boolean locked, User requester) </p>
	 *
	 * <p> Description: Sets the lock on every field in the lesson, but only when the
	 * requester holds the curator role.</p>
	 *
	 * @param lessonId is the database id of the lesson
	 *
	 * @param lock is true to lock the field, false to unlock it
	 *
	 * @param requester is the user asking for the change
	 *
	 * @return true if the lock was changed, false if the requester is not a curator, the field
	 * 		name is not recognized, or no lesson has that id
	 *
	 * @throws SQLException when the lock cannot be changed
	 */
    public boolean setLessonLock(int lessonId, boolean lock, User requester) throws SQLException {
		return (true
            && setFieldLock(lessonId, "title", lock, requester)
            && setFieldLock(lessonId, "description", lock, requester)
            && setFieldLock(lessonId, "category", lock, requester)
            && setFieldLock(lessonId, "effort", lock, requester)
        );
    }

	/*****
	 * <p> Method: boolean isCurator(User user) </p>
	 *
	 * <p> Description: Reports whether a user may set or clear locks.</p>
	 *
	 * @param user is the user to examine, which may be null
	 *
	 * @return true if the user holds the curator role
	 *
	 */
	public static boolean isCurator(User user) {
		return user != null && user.getCuratorRole();
	}

	/*****
	 * <p> Method: boolean isLockedAgainst(LessonRecord lesson, User requester) </p>
	 *
	 * <p> Description: Reports whether the lesson holds a lock that the requester cannot clear,
	 * which is what a contributor page needs to know before offering an edit.</p>
	 *
	 * @param lesson is the lesson to examine, which may be null
	 *
	 * @param requester is the user who wants to change the lesson
	 *
	 * @return true if the lesson is locked and the requester is not a curator
	 *
	 */
	public static boolean isLockedAgainst(LessonRecord lesson, User requester) {
		return lesson != null && lesson.isAnyLocked() && !isCurator(requester);
	}
}
