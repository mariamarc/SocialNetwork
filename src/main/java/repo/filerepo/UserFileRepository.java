package repo.filerepo;

import domain.User;
import domain.validator.Validator;
import exception.RepoException;
import exception.ValidationException;

public class UserFileRepository extends AbstractFileRepository<Long, User>{
    //private final Validator<User> main.java.domain.validator;
    //private final String fileName;

    public UserFileRepository(Validator<User> valid, String fileName){
        super(valid, fileName);
    }

    /**
     * Converts a line from the file into a user
     * @param line - the line from the file to convert
     * @return the resulting user
     */
    @Override
    protected User extractEntity(String line) {
        String[] fields = line.split(";", -1);
        int size = fields.length;
        if(size != 3){
            throw new ValidationException("Line should contain only three fields!");
        }
        User u = new User(fields[1], fields[2]);
        u.setId(Long.parseLong(fields[0]));
        return u;
    }

    /**
     * Creates a string for a user
     * @param entity - the user we want to transform into a String
     * @return a string representing the user
     */
    @Override
    protected String createEntityAsString(User entity){
        return entity.getId() + ";" + entity.getFirstName() + ";" + entity.getLastName();
    }

}
