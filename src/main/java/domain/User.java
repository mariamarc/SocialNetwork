package domain;

import java.util.Objects;

/**
 * User class representing a user entity with a Long ID and managing user data.
 */
public class User extends Entity<Long> {
    private String firstName;
    private String lastName;

    /**
     * Constructs a User with the given first name and last name.
     * @param firstName the first name of the user
     * @param lastName the last name of the user
     */
    public User(String firstName, String lastName){
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Returns the first name of the user.
     * @return the first name
     */
    public String getFirstName(){
        return this.firstName;
    }

    /**
     * Returns the last name of the user.
     * @return the last name
     */
    public String getLastName(){
        return this.lastName;
    }

    /**
     * Sets the first name of the user.
     * @param firstName - the new first name of the user
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Sets the last name of the user.
     * @param lastName - the new last name of the user
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Returns the string representation of the user.
     * @return the string representation of the user (without the friends list)
     */
    @Override
    public String toString() {
        return "User{id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(firstName, user.firstName) && Objects.equals(lastName, user.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName);
    }
}
