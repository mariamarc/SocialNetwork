package domain.validator;


import domain.Friendship;
import domain.User;
import exception.ValidationException;
import repo.Repository;

import java.time.LocalDateTime;

/**
 * Validator that implements the Validator interface and validates friendship entities.
 */
public class FriendshipValidator implements Validator<Friendship>{

    private final Repository<Long, User> userRepo;

    public FriendshipValidator(Repository<Long, User> userRepo) {
        this.userRepo = userRepo;
    }

    /**
     * Validates the given friendship entity.
     * @param friendship the friendship entity to validate
     * @throws ValidationException if the friendship is invalid (e.g., null ID, invalid user IDs, self-friendship, or future date)
     */
    @Override
    public void validate(Friendship friendship) throws ValidationException {

        StringBuilder errors = new StringBuilder();

//        if(friendship.getId() == null){
//            errors.append("Friendship ID cannot be null!\n");
//        }

        if(friendship.getFirstUserId() == null || friendship.getSecondUserId() == null){
            errors.append("User IDs cannot be null! Choose users to form the friendship!\n");
        }
        else{
            if(friendship.getFirstUserId() <= 0 || friendship.getSecondUserId() <= 0){
                errors.append("User IDs must be non-zero natural numbers!\n");
            }

            if(friendship.getFirstUserId().equals(friendship.getSecondUserId())){
                errors.append("A user cannot be friends with themselves!\n");
            }

            if (userRepo.findOne(friendship.getFirstUserId()) == null) {
                errors.append("User " + friendship.getFirstUserId() + " does not exist. ");
            }

            if (userRepo.findOne(friendship.getSecondUserId()) == null) {
                errors.append("User " + friendship.getSecondUserId() + " does not exist. ");
            }
        }


        if (friendship.getFriendshipStartDate() == null) {
            errors.append("Friendship date and time must be set!\n");
        }
        else if (friendship.getFriendshipStartDate().isAfter(LocalDateTime.now())) {
            errors.append("Friendship date and time cannot be set in the future!\n");
        }

        if (errors.length() > 0) {
            throw new ValidationException(errors.toString().trim());
        }

    }
}
