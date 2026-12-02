package entityClasses;

/*******
 * <p> Title: User Class </p>
 *
 * <p> Description: This User class represents a user entity in the system.  It contains the user's
 *  details such as userName, password, and roles being played. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 *
 */

public class User {

	/*
	 * These are the private attributes for this entity object
	 */
    private String userName;
    private String password;
    private String firstName;
    private String middleName;
    private String lastName;
    private String preferredFirstName;
    private String emailAddress;
    private boolean otp;

    private boolean[] roles;
    
    private Role activeRole;
    
    /**
     * The roles a user can have in the application. A user can have more than
     * one role at a time.
     * <p>
     * Each role has two values:
     * <ul>
     *   <li>a <b>role index</b>, which is its position in a user's
     *       {@code boolean[]} roles array, and</li>
     *   <li>a <b>database role string</b>, which is the name of the column in
     *       the user database that stores whether a user has that role.</li>
     * </ul>
     * The constants are listed in the same order as the role columns in the
     * user database. Adding, removing, or reordering a role means the database
     * columns must be changed to match.
     */
    public enum Role {
    	
    	/** An administrator, who manages user accounts and their roles. */
    	ADMIN(0, "adminRole"),
    	/** A contributor, who can submit new lessons learned. */
    	CONTRIBUTOR(1, "contributorRole"),
    	/** A curator, who reviews and manages lessons that have been submitted. */
    	CURATOR(2, "curatorRole"),
    	/** A viewer, who can browse and search lessons. */
    	VIEWER(3, "viewerRole");
    	
    	/** This role's position in a user's roles array. */
    	private int roleIndex;
    	/** The name of the user database column that stores this role. */
    	private String databaseRoleString;
    	
    	/**
         * Creates a role constant with its array position and database column name.
         *
         * @param roleIndex          the role's position in a user's roles array
         * @param databaseRoleString the name of the database column for this role
         */
    	private Role(int roleIndex, String databaseRoleString) {
    		this.roleIndex = roleIndex;
    		this.databaseRoleString = databaseRoleString;
    	}
    	
    	/**
         * Returns this role's position in a user's {@code boolean[]} roles array.
         * For example, {@code roles[Role.CURATOR.getRoleIndex()]} tells whether
         * a user is a curator.
         *
         * @return this role's index, from {@code 0} to one less than the number
         *         of roles
         */
    	public int getRoleIndex() {
    		return this.roleIndex;
    	}
    	
    	/**
         * Returns the name of the user database column that stores whether a
         * user has this role.
         *
         * @return the database column name for this role, such as
         *         {@code "adminRole"}
         */
    	public String getDatabaseRoleString() {
    		return this.databaseRoleString;
    	}

    }


    /*****
     * <p> Method: User(String userName, String password, boolean r1, boolean r2,
     * 		boolean r3, boolean r4, boolean r5) </p>
     *
     * <p> Description: This constructor is used to establish user entity objects. </p>
     *
     * @param userName specifies the account userName for this user
     *
     * @param password specifies the account password for this user
     *
     * @param r1 specifies the the Admin attribute (TRUE or FALSE) for this user
     *
     * @param r2 specifies the the Student attribute (TRUE or FALSE) for this user
     *
     * @param r3 specifies the the Reviewer attribute (TRUE or FALSE) for this user
     *
     */
    // Constructor to initialize a new User object with userName, password, and role.
    public User(String userName, String password, String fn, String mn, String ln, String pfn,
    		String ea, boolean[] roleValues, boolean otp) {
        this.userName = userName;
        this.password = password;
        this.firstName = fn;
        this.middleName = mn;
        this.lastName = ln;
        this.preferredFirstName = pfn;
        this.emailAddress = ea;
        this.otp = otp;

        roles = roleValues;
    }

    /**
     *
     * @return
     */

    public static boolean[] getBlankRolesArray() {
    	return new boolean[Role.values().length];
    }

    /*****
     * <p> Method: void setAdminRole(boolean role) </p>
     *
     * <p> Description: This setter defines the Admin role attribute. </p>
     *
     * @param role is a boolean that specifies if this user in playing the Admin role.
     *
     */
    // Sets the role of the Admin user.
    public void setAdminRole(boolean role) {
    	this.roles[Role.ADMIN.roleIndex] = role;
    }

    /*****
     * <p> Method: void setRole1User(boolean role) </p>
     *
     * <p> Description: This setter defines the role1 attribute. </p>
     *
     * @param role is a boolean that specifies if this user in playing role1.
     *
     */
    // Sets the role1 user.
    public void setContributorUser(boolean role) {
    	this.roles[Role.CONTRIBUTOR.roleIndex] = role;
    }

    /*****
     * <p> Method: void setRole2User(boolean role) </p>
     *
     * <p> Description: This setter defines the role2 attribute. </p>
     *
     * @param role is a boolean that specifies if this user in playing role2.
     *
     */
    // Sets the role2 user.
    public void setCuratorUser(boolean role) {
    	this.roles[Role.CURATOR.roleIndex] = role;
    }


    /**
     *
     * @param role
     */
    public void setViewerUser(boolean role) {
    	this.roles[Role.VIEWER.roleIndex] = role;
    }

    /*****
     * <p> Method: String getUserName() </p>
     *
     * <p> Description: This getter returns the UserName. </p>
     *
     * @return a String of the UserName
     *
     */
    // Gets the current value of the UserName.
    public String getUserName() { return userName; }

    /*****
     * <p> Method: String getPassword() </p>
     *
     * <p> Description: This getter returns the Password. </p>
     *
     * @return a String of the password
	 *
     */
    // Gets the current value of the Password.
    public String getPassword() { return password; }

    /*****
     * <p> Method: String getFirstName() </p>
     *
     * <p> Description: This getter returns the FirstName. </p>
     *
     * @return a String of the FirstName
	 *
     */
    // Gets the current value of the FirstName.
    public String getFirstName() { return firstName; }

    /*****
     * <p> Method: String getMiddleName() </p>
     *
     * <p> Description: This getter returns the MiddleName. </p>
     *
     * @return a String of the MiddleName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getMiddleName() { return middleName; }

    /*****
     * <p> Method: String getLasteName() </p>
     *
     * <p> Description: This getter returns the LastName. </p>
     *
     * @return a String of the LastName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getLastName() { return lastName; }

    /*****
     * <p> Method: String getPreferredFirstName() </p>
     *
     * <p> Description: This getter returns the PreferredFirstName. </p>
     *
     * @return a String of the PreferredFirstName
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getPreferredFirstName() { return preferredFirstName; }

    /*****
     * <p> Method: String getEmailAddress() </p>
     *
     * <p> Description: This getter returns the EmailAddress. </p>
     *
     * @return a String of the EmailAddress
	 *
     */
    // Gets the current value of the Student role attribute.
    public String getEmailAddress() { return emailAddress; }


    public Role getActiveRole() { return activeRole; }

    public void setUserName(String s) { userName = s; }
    public void setPassword(String s) { password = s; }
    public void setFirstName(String s) { firstName = s; }
    public void setMiddleName(String s) { middleName = s; }
    public void setLastName(String s) { lastName = s; }
    public void setPreferredFirstName(String s) { preferredFirstName = s; }
    public void setEmailAddress(String s) { emailAddress = s; }
    public void setOneTimePassword(boolean otp) { this.otp = otp; }
    public void setActiveRole(Role role) { this.activeRole = role; }

    /*****
     * <p> Method: String getAdminRole() </p>
     *
     * <p> Description: This getter returns the value of the Admin role attribute. </p>
     *
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the Admin role attribute.
    public boolean getAdminRole() { return this.roles[Role.ADMIN.roleIndex]; }

    /*****
     * <p> Method: String getRole1() </p>
     *
     * <p> Description: This getter returns the value of the role1 attribute. </p>
     *
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the role1 attribute.
	public boolean getContributorRole() { return this.roles[Role.CONTRIBUTOR.roleIndex]; }

    /*****
     * <p> Method: String getRole2() </p>
     *
     * <p> Description: This getter returns the value of the role2 attribute. </p>
     *
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    // Gets the current value of the role2 attribute.
    public boolean getCuratorRole() { return this.roles[Role.CURATOR.roleIndex]; }


    /**
     *
     * @return
     */
    public boolean getViewerRole() { return this.roles[Role.VIEWER.roleIndex]; }

    /*****
     * <p> Method: String getOneTimePassword() </p>
     *
     * <p> Description: This getter returns the value of the otp attribute. </p>
     *
     * @return a String of "TRUE" or "FALSE" based on state of the attribute
	 *
     */
    public boolean getOneTimePassword() { return otp; }

    /*****
     * <p> Method: int getNumRoles() </p>
     *
     * <p> Description: This getter returns the number of roles this user plays (0 - 5). </p>
     *
     * @return a value 0 - 5 of the number of roles this user plays
	 *
     */
    // Gets the current value of the Staff role attribute.
    public int getNumRoles() {
    	int numRoles = 0;
    	for (boolean role : this.roles) {
    		if (role)
    			numRoles++;
    	}
    	return numRoles;
    }
}
