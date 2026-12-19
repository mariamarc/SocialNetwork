import controller.MainController;
import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validator.FriendRequestValidator;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import domain.validator.Validator;
import exception.RepoException;
import exception.ServiceException;
import exception.ValidationException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import repo.PagingRepository;
import repo.Repository;
import repo.RepositoryFactory;
import repo.dbrepo.FriendRequestDbRepository;
import repo.dbrepo.UserDbRepository;
import service.FriendRequestService;
import service.FriendshipService;
import service.ReportService;
import service.UserService;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class NetworkApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        try {
            Validator<User> userValidator = new UserValidator();

            Validator<User> NameToShortValidator = userValidator.andThen(u -> {
                if (u.getLastName().length() < 3 || u.getFirstName().length() < 3) {
                    throw new ValidationException("Each name should be at least 3 characters long!\n");
                }
            });

            Validator<User> NameToLongValidator = NameToShortValidator.andThen(u -> {
                if (u.getFirstName().length() > 15 || u.getLastName().length() > 15) {
                    throw new ValidationException("Each name should be shorter than 15 characters!\n");
                }
            });

            final Repository<Long, User> userRepo = new RepositoryFactory(loadProperties()).createUserRepository(NameToLongValidator);

            Validator<Friendship> friendshipValidator = new FriendshipValidator(userRepo);
            final Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new RepositoryFactory(loadProperties()).createFriendshipRepository(friendshipValidator);

            FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
            UserService userService = new UserService(userRepo, friendshipService);

            Validator<FriendRequest> friendRequestValidator = new FriendRequestValidator();
            final Repository<Long, FriendRequest> friendRequestRepository = new RepositoryFactory(loadProperties()).createFriendRequestRepository(friendRequestValidator);

            FriendRequestService friendRequestService = new FriendRequestService(friendRequestRepository, userRepo, friendshipService);

            ReportService reportService = new ReportService(userRepo, friendshipRepo, friendRequestRepository);

            Properties props = loadProperties();
            int pageSize = getPageSize(props);


            FXMLLoader loader = new FXMLLoader(NetworkApp.class.getResource("/views/main-view.fxml"));
            stage.setScene(new Scene(loader.load()));


            MainController controller = loader.getController();
            controller.setServices(userService, friendshipService, friendRequestService, reportService, pageSize);

            stage.setTitle("Social Network");
            stage.getIcons().add(new Image(NetworkApp.class.getResourceAsStream("social-media.png")));
            stage.show();
        }
        catch(IOException | RepoException | ServiceException e){
            System.out.println("Error: " + e.getMessage());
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
