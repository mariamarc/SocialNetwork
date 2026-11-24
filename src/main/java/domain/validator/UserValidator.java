package domain.validator;


import domain.User;
import exception.ValidationException;

/**
 * Validator that implements the Validator interface and validates user entities.
 */
public class UserValidator implements Validator<User>{

    /**
     * Validates the given user entity.
     * @param user the user entity to validate
     * @throws ValidationException if the user is invalid (e.g., invalid ID, empty names, or names not starting with a capital letter)
     */
    @Override
    public void validate(User user) throws ValidationException {

        if(user.getId() != null && user.getId() <= 0){
            throw new ValidationException("User ID must be a non-zero natural number!\n");
        }

        if(user.getFirstName() == null || user.getFirstName().isEmpty()){
            throw new ValidationException("User first name cannot be empty!\n");
        }

        char firstLetter = user.getFirstName().charAt(0);
        if(firstLetter < 'A' || firstLetter > 'Z')
        {
            throw new ValidationException("First name must start with a capital letter!\n");
        }

        if(user.getLastName() == null || user.getLastName().isEmpty()){
            throw new ValidationException("User last name cannot be empty!\n");
        }

        firstLetter = user.getLastName().charAt(0);
        if(firstLetter < 'A' || firstLetter > 'Z')
        {
            throw new ValidationException("Last name must start with a capital letter!\n");
        }

    }
}
