package repo;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.Validator;
import exception.RepoException;
import repo.dbrepo.FriendRequestDbRepository;
import repo.dbrepo.FriendshipDbRepository;
import repo.dbrepo.UserDbRepository;
import repo.filerepo.FriendshipFileRepository;
import repo.filerepo.UserFileRepository;

import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

/**
 * Factory class for creating repositories based on configuration properties.
 */
public class RepositoryFactory {
    private final Properties prop;

    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userRepoCreators;
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Tuple<Long, Long>, Friendship>>> friendshipRepoCreators;
    private final Map<RepositoryType, Function<Validator<FriendRequest>, Repository<Long, FriendRequest>>> friendRequestRepoCreators;
    /**
     * Constructs a RepositoryFactory with configuration properties.
     * @param prop the configuration properties
     */
    public RepositoryFactory(Properties prop){
        this.prop = prop;

        // Register User Repository creation strategies
        this.userRepoCreators = Map.of(
                RepositoryType.DATABASE, v -> new UserDbRepository(v, required("dbUrl"), required("dbUser"), required("dbPassword")),
                RepositoryType.MEMORY, InMemoryRepository::new,
                RepositoryType.FILE, v -> new UserFileRepository(v, required("file.users"))
        );

        // Register Friendship Repository creation strategies
        this.friendshipRepoCreators = Map.of(
                RepositoryType.DATABASE, v -> new FriendshipDbRepository(v, required("dbUrl"), required("dbUser"), required("dbPassword")),
                RepositoryType.MEMORY, InMemoryRepository::new,
                RepositoryType.FILE, v -> new FriendshipFileRepository(v, required("file.friendships"))
        );

        // Register Friend Request Repository creation strategies
        this.friendRequestRepoCreators = Map.of(
                RepositoryType.DATABASE, v -> new FriendRequestDbRepository(v, required("dbUrl"), required("dbUser"), required("dbPassword")),
                RepositoryType.MEMORY, v -> {throw new RepoException("The GUI and friend requests need repository.type=DATABASE"); },
                RepositoryType.FILE, v -> {throw new RepoException("The GUI and friend requests need repository.type=DATABASE");}
        );
    }

    /**
     * Creates a user repository based on configuration.
     * @param validator the user validator
     * @return the user repository instance
     * @throws IllegalArgumentException if the repository type is unknown or properties are missing
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator){
        return Optional.ofNullable(userRepoCreators.get(repoType()))
                .orElseThrow(() -> new IllegalArgumentException("Unknown repository type!"))
                .apply(validator);
    }

    /**
     * Creates a friendship repository based on configuration.
     * @param validator the friendship validator
     * @return the friendship repository instance
     * @throws RepoException if the repository type is unknown or properties are missing
     */
    public Repository<Tuple<Long, Long>, Friendship> createFriendshipRepository(Validator<Friendship> validator){
        return Optional.ofNullable(friendshipRepoCreators.get(repoType()))
                .orElseThrow(() -> new RepoException("Unknown repository type!"))
                .apply(validator);
    }

    public Repository<Long, FriendRequest> createFriendRequestRepository(Validator<FriendRequest> validator){
        return Optional.ofNullable(friendRequestRepoCreators.get(repoType()))
                .orElseThrow(() -> new RepoException("Unknown repository type!"))
                .apply(validator);
    }

    /**
     * Determines the repository type from properties.
     * @return the RepositoryType enum value
     * @throws RepoException if the repository type is invalid or missing
     */
    private RepositoryType repoType(){
        return Optional.ofNullable(prop.getProperty("repository.type"))
                .map(String::trim)
                .map(type -> {
                    try {
                        return RepositoryType.valueOf(type);
                    } catch (IllegalArgumentException e) {
                        throw new RepoException("Unknown repository.type " + type, e);
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Missing property: repository.type"));
    }

    /**
     * Retrieves a required property value.
     * @param key the property key
     * @return the property value
     * @throws IllegalArgumentException if the property is missing
     */
    private String required(String key){
        return Optional.ofNullable(prop.getProperty(key))
                .orElseThrow(() -> new IllegalArgumentException("Missing property: " + key));
    }

}
