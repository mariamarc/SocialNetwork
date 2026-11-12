package repo;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.Validator;
import exception.RepoException;
import repo.dbrepo.FriendshipDbRepository;
import repo.dbrepo.UserDbRepository;
import repo.filerepo.FriendshipFileRepository;
import repo.filerepo.UserFileRepository;

import java.util.Properties;

/**
 * Factory class for creating repositories based on configuration properties.
 */
public class RepositoryFactory {
    private final Properties prop;

    /**
     * Constructs a RepositoryFactory with configuration properties.
     * @param prop the configuration properties
     */
    public RepositoryFactory(Properties prop){
        this.prop = prop;
    }

    /**
     * Creates a user repository based on configuration.
     * @param validator the user validator
     * @return the user repository instance
     * @throws IllegalArgumentException if the repository type is unknown or properties are missing
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator){
        switch (repoType()){
            case DATABASE:
                return new UserDbRepository(validator, required("dbUrl"), required("dbUser"), required("dbPassword"));
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                return new UserFileRepository(validator, required("file.users"));
            default:
                throw new IllegalArgumentException("Unknown repository type!");
        }
    }

    /**
     * Creates a friendship repository based on configuration.
     * @param validator the friendship validator
     * @return the friendship repository instance
     * @throws RepoException if the repository type is unknown or properties are missing
     */
    public Repository<Tuple<Long, Long>, Friendship> createFriendshipRepository(Validator<Friendship> validator){
        switch ((repoType())){
            case DATABASE:
                return new FriendshipDbRepository(validator, required("dbUrl"), required("dbUser"), required("dbPassword"));
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                return new FriendshipFileRepository(validator, required("file.friendships"));
            default:
                throw new RepoException("Unknown repository type!");
        }
    }

    /**
     * Determines the repository type from properties.
     * @return the RepositoryType enum value
     * @throws RepoException if the repository type is invalid or missing
     */
    private RepositoryType repoType(){
        final String type = required("repository.type");
        try{
            return RepositoryType.valueOf(type.trim());
        } catch (IllegalArgumentException e){
            throw new RepoException("Unknown repository.type " + type, e);
        }
    }

    /**
     * Retrieves a required property value.
     * @param key the property key
     * @return the property value
     * @throws IllegalArgumentException if the property is missing
     */
    private String required(String key){
        final String value = prop.getProperty(key);
        if(value == null){
            throw new IllegalArgumentException("Missing property: " + key);
        }
        return value;
    }

}
