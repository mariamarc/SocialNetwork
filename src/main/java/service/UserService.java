package service;

import domain.User;
import exception.ServiceException;
import repo.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Manages user-related operations.
 */
public class UserService {
    private final Repository<Long, User> userRepo;
    //private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    private final FriendshipService friendshipService;

    public UserService(Repository<Long, User> repoU, FriendshipService friendshipService){
        this.userRepo = repoU;
        //this.friendshipRepo = repoF;
        this.friendshipService = friendshipService;
    }

    /**
     * Adds a new user to the network
     * @param id id of the user
     * @param firstName first name of the user
     * @param lastName last name of the user
     * @throws IllegalArgumentException if the given user id is null
     * @throws exception.RepoException if the user could not be written to file
     * @throws ServiceException if a user with the given id already exists
     */
    public void addUser(Long id, String firstName, String lastName) {
        User user = new User(firstName, lastName);
        user.setId(id);

        Optional.ofNullable(userRepo.save(user)).ifPresent(existingUser -> {
            throw new ServiceException("User with id " + id + " already exists!");
        });
    }

    /**
     * Deletes a user and removes all their friendships
     * @param id id of the user to delete
     * @throws exception.RepoException if the user could not be deleted from file
     * @throws ServiceException if the user does not exist
     */
    public void removeUser(Long id) {
        Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("User with id " + id + " does not exist!\n"));

        friendshipService.removeFriendshipsOf(id);
        userRepo.delete(id);
    }

    /**
     * Updates a user's data (firstName, lastName).
     * @param id ID of the user to update
     * @param firstName new first name
     * @param lastName new last name
     * @throws exception.RepoException if the user could not be updated in file
     * @throws ServiceException if the user was not found
     */
    public void updateUser(Long id, String firstName, String lastName) {
        User existing = Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("User with ID " + id + " does not exist!\n"));

        existing.setFirstName(firstName);
        existing.setLastName(lastName);

        Optional.ofNullable(userRepo.update(existing)).ifPresent(failedUpdate -> {
            throw new ServiceException("Update failed!");
        });
    }

    /**
     * Returns the user with the specified ID
     * @param id the given id
     * @return the user with the given id
     * @throws IllegalArgumentException if id is null
     * @throws ServiceException if the user does not exist
     */
    public User getUser(Long id) {
        return Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("User with ID " + id + " was not found!"));
    }

    /**
     * Returns all existing users
     * @return existing users in an Iterable
     */
    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }

    /**
     * Returns all existing users with a satisfied condition
     * @param p the given condition that users must respect
     * @return the list of users satisfying the condition
     */
    public List<User> findAll(Predicate<User> p){
        return userRepo.findAll(p);
    }
}
