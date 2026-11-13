package domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Manages the data of a friendship between two users.
 */
public class Friendship extends Entity<Tuple<Long, Long>> {
    private final LocalDateTime friendshipStartDate;

    /**
     * Constructs a Friendship between two users with a start date.
     * @param idUser1 the ID of the first user
     * @param idUser2 the ID of the second user
     * @param dateTimeFr the start date and time of the friendship
     */
    public Friendship(Long idUser1, Long idUser2, LocalDateTime dateTimeFr){
        super.setId(new Tuple<>(Math.min(idUser1, idUser2), Math.max(idUser1, idUser2)));
        this.friendshipStartDate = dateTimeFr;
    }

    /**
     * Returns the ID of the first user involved in the friendship.
     * @return the first user's ID
     */
    public Long getFirstUserId(){
        return getId().getEntity1();
    }

    /**
     * Returns the ID of the second user involved in the friendship.
     * @return the second user's ID
     */
    public Long getSecondUserId(){
        return getId().getEntity2();
    }

    /**
     * Get other user id that the current user is friends with
     * @param userId the given id
     * @return the other user id from the friendship
     */
    public Long getOtherUserId(Long userId) {
        return getFirstUserId().equals(userId) ? getSecondUserId() : getFirstUserId();
    }

    /**
     * Returns the start date and time of the friendship.
     * @return the friendship start date and time
     */
    public LocalDateTime getFriendshipStartDate() {
        return friendshipStartDate;
    }

    /**
     * Checks whether the friendship involves the specified user.
     * @param userId the user ID to check
     * @return true if the user is involved in this friendship, false otherwise
     * @throws IllegalArgumentException if userId is null
     */
    public boolean involvesUser(Long userId){
        if(userId == null){
            throw new IllegalArgumentException("ID cannot be null!");
        }

        return this.getFirstUserId().equals(userId) || this.getSecondUserId().equals(userId);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Friendship that = (Friendship) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(friendshipStartDate, that.friendshipStartDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), friendshipStartDate);
    }

    @Override
    public String toString() {
        return "Friendship{" +
                "friendshipStartDate=" + friendshipStartDate +
                ", id=" + id +
                '}';
    }
}
