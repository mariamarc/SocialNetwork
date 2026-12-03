package domain.validator;

import domain.FriendRequest;
import exception.ValidationException;

/**
 * Checks one friend request on its own. Rules that involve other entities (the users exist,
 * they are not friends yet) are checked by the service.
 */
public class FriendRequestValidator implements Validator<FriendRequest> {

    /**
     * @param request the request to check
     * @throws ValidationException if the request is invalid
     */
    @Override
    public void validate(FriendRequest request) {
        if (request == null) {
            throw new ValidationException("The friend request must not be null");
        }
        StringBuilder errors = new StringBuilder();
        if (request.getFromId() == null || request.getToId() == null) {
            errors.append("Both users must be set. ");
        } else if (request.getFromId().equals(request.getToId())) {
            errors.append("A user cannot send a request to themselves. ");
        }
        if (request.getStatus() == null) {
            errors.append("The status must be set. ");
        }
        if (request.getRequestedDate() == null) {
            errors.append("The date must be set. ");
        }
        if (errors.length() > 0) {
            throw new ValidationException(errors.toString().trim());
        }
    }
}
