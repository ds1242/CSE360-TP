package lessons.lessonLock;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import database.Database;
import entityClasses.LessonRecord;
import entityClasses.User;
import entityClasses.User.Role;

/*******
 * <p> Title: LessonLockTest Class. </p>
 *
 * <p> Description: Tests for the testable portion of the TP3 curator locking aspect selected in
 *
 * The four cases:
 *   1) a curator locking a lesson written by somebody else
 *   2) a plain contributor being refused
 *   3) a curator clearing a lock
 *   4) the lesson's own creator being refused.
 *
 * Every test runs against its own in-memory H2 database, so no test can see another test's rows
 * and none of them reaches the FoundationDatabase in the home directory. </p>
 *
 * @author Edis Jakupovic
 *
 */
public class LessonLockTest {

	private Database db;
	private LessonLock locks;

	/** The lesson every test acts on is written by this contributor. */
	private static final String OWNER = "user1";

	@BeforeEach
	void setUp() throws SQLException {
		db = new Database("jdbc:h2:mem:lock_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
		db.connectToDatabase();
		locks = new LessonLock(db);
	}

	private User createUserWithRole(String name, Role role) {
		boolean[] roles = new boolean[Role.values().length];
		roles[role.getRoleIndex()] = true;
		return new User(name, "pw", "F", "M", "L", "P", "e@asu.edu", roles, false);
	}

	private User curator(String name) {
        return createUserWithRole(name, Role.CURATOR);
	}

	private User contributor(String name) {
        return createUserWithRole(name, Role.CONTRIBUTOR);
	}

	private LessonRecord aLessonByOwner() throws SQLException {
		return db.createLesson("A good enough title", "A description long enough to pass.",
				"Process", 2.0f, OWNER);
	}

	/**********
	 * <p> Method: curatorMayLockAnotherContributorsLesson() </p>
	 *
	 * <p> Description: Ordinary positive case. This test makes sure that
	 * a curator can in fact lock a lesson. </p>
	 *
	 * @throws SQLException when the test database cannot be reached
	 */
	@Test
	@DisplayName("A curator may lock a lesson written by another contributor")
	void curatorMayLockAnotherContributorsLesson() throws SQLException {
		LessonRecord lesson = aLessonByOwner();

		boolean changed = locks.setFieldLock(lesson.getId(), LessonRecord.FIELD_TITLE, true,
				curator("user2"));

		assertTrue(changed, "a curator must be allowed to lock the field");
		assertTrue(db.getLesson(lesson.getId()).isTitleLocked(), "the lock must be stored");
	}

	/**********
	 * <p> Method: nonCuratorMayNotLock() </p>
	 *
	 * <p> Description: Negative test case. This test makes sure that if you're
	 * not a curator, you cannot lock a lesson. </p>
	 *
	 * @throws SQLException when the test database cannot be reached
	 */
	@Test
	@DisplayName("A contributor who is not a curator may not lock a lesson")
	void nonCuratorMayNotLock() throws SQLException {
		LessonRecord lesson = aLessonByOwner();

		boolean changed = locks.setFieldLock(lesson.getId(), LessonRecord.FIELD_TITLE, true,
				contributor("user2"));

		assertFalse(changed, "a user without the curator role must be refused");
		assertFalse(db.getLesson(lesson.getId()).isTitleLocked(),
				"the refusal must leave the lesson exactly as it was");
	}

	/**********
	 * <p> Method: curatorMayClearALock() </p>
	 *
	 * <p> Description: A curator may clear a lock. Without this test,
	 * it's possible that we mistakingly leave a lock frozen forever. </p>
	 *
	 * @throws SQLException when the test database cannot be reached
	 */
	@Test
	@DisplayName("A curator may clear a lock that was set earlier")
	void curatorMayClearALock() throws SQLException {
		LessonRecord lesson = aLessonByOwner();
		User curator = curator("user2");
		locks.setFieldLock(lesson.getId(), LessonRecord.FIELD_TITLE, true, curator);

		boolean cleared = locks.setFieldLock(lesson.getId(), LessonRecord.FIELD_TITLE, false,
				curator);

		assertTrue(cleared, "a curator must be allowed to clear the lock");
		assertFalse(db.getLesson(lesson.getId()).isTitleLocked(), "the field is open again");
	}

	/**********
	 * <p> Method: ownerWhoIsNotACuratorMayNotLockOwnLesson() </p>
	 *
	 * <p> Description: Owning the lesson is not the same as holding the curator role.
	 * Here, we are testing to make sure that even if you own the lesson, if you are
	 * not a curator, you cannot lock it. </p>
	 *
	 * @throws SQLException when the test database cannot be reached
	 */
	@Test
	@DisplayName("The lesson's own creator may not lock it without the curator role")
	void ownerWhoIsNotACuratorMayNotLockOwnLesson() throws SQLException {
		LessonRecord lesson = aLessonByOwner();

		boolean changed = locks.setFieldLock(lesson.getId(), LessonRecord.FIELD_TITLE, true,
				contributor(OWNER));

		assertFalse(changed, "ownership does not grant the power to lock");
		assertFalse(db.getLesson(lesson.getId()).isTitleLocked(),
				"the creator's own lesson must stay unlocked");
	}
}
