import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import domain.validator.Validator;
import exception.RepoException;
import repo.Repository;
import repo.RepositoryFactory;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

import java.io.IOException;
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
            final Repository<Long, User> userRepo = new RepositoryFactory(loadProperties()).createUserRepository(userValidator);

            Validator<Friendship> friendshipValidator = new FriendshipValidator(userRepo);
            final Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new RepositoryFactory(loadProperties()).createFriendshipRepository(friendshipValidator);

            FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
            UserService userService = new UserService(userRepo, friendshipService);

            ConsoleUI ui = new ConsoleUI(userService, friendshipService);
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
}