package service;

import domain.User;
import exception.ServiceException;
import repo.PagingRepository;
import repo.Repository;
import util.observer.AbstractObservable;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;
import util.paging.Page;
import util.paging.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Manages user-related operations.
 */
public class UserService extends AbstractObservable<ChangeEvent> {
    private final Repository<Long, User> userRepo;
    private final FriendshipService friendshipService;

    public UserService(Repository<Long, User> repoU, FriendshipService friendshipService){
        this.userRepo = repoU;
        this.friendshipService = friendshipService;
    }

    /**
     * Adds a new user to the network
     * @param firstName first name of the user
     * @param lastName last name of the user
     * @return the generated id of the user
     * @throws exception.RepoException if the user could not be written to file
     * @throws ServiceException if a user with the given id already exists
     */
    public Long addUser(String firstName, String lastName) {
        User user = new User(firstName, lastName);

        Optional.ofNullable(userRepo.save(user)).ifPresent(existingUser -> {
            throw new ServiceException("User with id " + user.getId() + " already exists!");
        });

        notifyObservers(new ChangeEvent(ChangeEventType.ADD));
        return user.getId();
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

        notifyObservers(new ChangeEvent(ChangeEventType.DELETE));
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
        Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("User with ID " + id + " does not exist!"));

        User newUser = new User(firstName, lastName);
        newUser.setId(id);

        Optional.ofNullable(userRepo.update(newUser)).ifPresent(failedUpdate -> {
            throw new ServiceException("Update failed!");
        });

        notifyObservers(new ChangeEvent(ChangeEventType.UPDATE));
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

    /**
     * Finds the page with a given number and size
     * @param pageNumber the page number the method wants to find
     * @param pageSize the elements the page has
     * @return the page with the given number and size
     * @throws IllegalArgumentException if pageNumber < 0 or pageSize <= 0
     * @throws ServiceException if the repo type is other than DATABASE
     */
    public Page<User> findUsersOnPage(int pageNumber, int pageSize){
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if(userRepo instanceof PagingRepository<Long, User>){
            return ((PagingRepository<Long, User>) userRepo).findAllOnPage(pageable);
        }

        throw new ServiceException("Paging is available only using DATABASE storage!");
    }
}
