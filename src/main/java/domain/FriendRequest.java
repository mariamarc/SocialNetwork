package domain;

import java.time.LocalDateTime;

public class FriendRequest extends Entity<Long>{
    private final Long fromId;
    private final Long toId;
    private FriendRequestStatus status;
    private final LocalDateTime requestedDate;

    /**
     * The FriendRequest constructor
     * @param from
     * @param to
     * @param status
     * @param date
     */
    public FriendRequest(Long from, Long to, FriendRequestStatus status, LocalDateTime date){
        this.fromId = from;
        this.toId = to;
        this.status = status;
        this.requestedDate = date;
    }

    /**
     * Gets the id of the user which sends the friend request
     * @return the id of the user that sends the request
     */
    public Long getFromId() {
        return fromId;
    }

    /**
     * Gets the id of the user which the friend request will be sent to
     * @return the id of the user that gets send to
     */
    public Long getToId() {
        return toId;
    }

    /**
     * Gets the status from the friend request
     * @return the status from the friend request
     */
    public FriendRequestStatus getStatus() {
        return status;
    }

    /**
     * Gets the date from the friend request
     * @return the date from the friend request
     */
    public LocalDateTime getRequestedDate() {
        return requestedDate;
    }

    /**
     * Creates a copy of the current friend request, but with a different given status
     * @param newStatus the new given status
     * @return the copy of the current friend request
     */
    public FriendRequest withNewStatus(FriendRequestStatus newStatus){
        FriendRequest copy = new FriendRequest(this.getFromId(), this.toId, newStatus, this.getRequestedDate());
        copy.setId(this.getId());

        return copy;
    }

}
