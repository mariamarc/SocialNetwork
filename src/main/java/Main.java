import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import domain.validator.Validator;
import exception.RepoException;
import exception.ValidationException;
import repo.Repository;
import repo.RepositoryFactory;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

import java.io.IOException;
import java.util.Optional;
import java.util.Properties;


/**
 * Main class of the application.
 */
public class Main {
    /**
     * Main entry point of the application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        try {
            Validator<User> userValidator = new UserValidator();

            Validator<User> NameToShortValidator = userValidator.andThen(u -> {
                if(u.getLastName().length() < 3 || u.getFirstName().length() < 3){
                    throw new ValidationException("Each name should be at least 3 characters long!\n");
                }
            });

            Validator<User> NameToLongValidator = NameToShortValidator.andThen(u ->{
                if(u.getFirstName().length() > 15 || u.getLastName().length() > 15){
                    throw new ValidationException("Each name should be shorter than 15 characters!\n");
                }
            });

            final Repository<Long, User> userRepo = new RepositoryFactory(loadProperties()).createUserRepository(NameToLongValidator);

            Validator<Friendship> friendshipValidator = new FriendshipValidator(userRepo);
            final Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new RepositoryFactory(loadProperties()).createFriendshipRepository(friendshipValidator);

            FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
            UserService userService = new UserService(userRepo, friendshipService);

            Properties props = loadProperties();
            int pageSize = getPageSize(props);
            ConsoleUI ui = new ConsoleUI(userService, friendshipService, pageSize);
            ui.run();

        } catch (RepoException e){
            System.out.println("Application could not be opened: " + e.getMessage());
        } catch (IllegalArgumentException e){
            System.out.println("Application could not be opened: " + e.getMessage());
        }

    }

    /**
     * Loads application properties from configuration file.
     * @return loaded Properties object
     */
    static Properties loadProperties() {
        final var props = new Properties();
        try (final var io = Main.class.getResourceAsStream("/config.properties")) {
            if (io == null) throw new RepoException("Could not find config properties");
            props.load(io);
        } catch (IOException e) {
            throw new RepoException("Error: ", e);
        }
        return props;
    }

    /**
     * Fetch page size from configuration file.
     * @param props -
     * @return page size
     */
    static int getPageSize(Properties props){
        String value = props.getProperty("page.size");
        if (value == null || value.isBlank()) {
            throw new RepoException("Missing property: page.size");
        }
        int size;
        try {
            size = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new RepoException("page.size must be an integer, found: " + value, e);
        }
        if (size <= 0) {
            throw new RepoException("page.size must be positive, found: " + size);
        }
        return size;
    }
}