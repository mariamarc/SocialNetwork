package service;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.User;
import exception.ServiceException;
import repo.Repository;
import util.observer.AbstractObservable;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Sends and answers friend requests. A friendship is created only when the recipient approves.
 * Observers are notified after every change.
 */
public class FriendRequestService extends AbstractObservable<ChangeEvent> {
    private final Repository<Long, FriendRequest> requestRepo;
    private final Repository<Long, User> userRepo;
    private final FriendshipService friendshipService;

    /**
     * The constructor of the FriendRequestService
     * @param requestRepo       repository of friend requests
     * @param userRepo          repository of users
     * @param friendshipService service used to check and create friendships
     */
    public FriendRequestService(Repository<Long, FriendRequest> requestRepo,
                                Repository<Long, User> userRepo,
                                FriendshipService friendshipService) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.friendshipService = friendshipService;
    }

    /**
     * Sends a request with the status PENDING.
     * @param fromId id of the sender
     * @param toId   id of the recipient
     * @return the id of the new request
     * @throws IllegalArgumentException if an id is null
     * @throws ServiceException         if a user does not exist, the users are the same, they are already
     *                                  friends, or a PENDING request already exists between them (in any direction)
     * @throws exception.RepoException  if the request cannot be stored
     */
    public Long sendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("The user ids must not be null");
        }
        if (fromId.equals(toId)) {
            throw new ServiceException("You cannot send a request to yourself!");
        }

        requireUser(fromId);
        requireUser(toId);

        if (friendshipService.areFriends(fromId, toId)) {
            throw new ServiceException("These users are already friends!");
        }
        if (hasPendingBetween(fromId, toId)) {
            throw new ServiceException("A pending request already exists between these users!");
        }

        FriendRequest request = new FriendRequest(fromId, toId, FriendRequestStatus.PENDING,
                LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));

        Optional.ofNullable(requestRepo.save(request)).ifPresent(refused -> {
            throw new ServiceException("The request could not be saved!");
        });

        notifyObservers(new ChangeEvent(ChangeEventType.ADD));
        return request.getId();
    }

    /**
     * Answers a request. Only the recipient can answer, and only once.
     * On APPROVED the friendship is created.
     * @param requestId   id of the request
     * @param responderId id of the user who answers
     * @param answer      APPROVED or REJECTED
     * @throws IllegalArgumentException if an argument is null or the answer is PENDING
     * @throws ServiceException         if the request does not exist, the responder is not the recipient,
     *                                  or the request was already answered
     * @throws exception.RepoException  if the data cannot be stored
     */
    public void respond(Long requestId, Long responderId, FriendRequestStatus answer) {
        if (requestId == null || responderId == null || answer == null) {
            throw new IllegalArgumentException("The arguments must not be null");
        }
        if (answer == FriendRequestStatus.PENDING) {
            throw new IllegalArgumentException("The answer must be APPROVED or REJECTED");
        }

        FriendRequest request = Optional.ofNullable(requestRepo.findOne(requestId))
                .orElseThrow(() -> new ServiceException("The request does not exist!"));

        if (!request.getToId().equals(responderId)) {
            throw new ServiceException("Only the recipient can answer this request!");
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new ServiceException("This request was already answered!");
        }

        if (answer == FriendRequestStatus.APPROVED) {
            friendshipService.createFriendship(request.getFromId(), request.getToId());
        }

        Optional.ofNullable(requestRepo.update(request.withNewStatus(answer))).ifPresent(failed -> {
            throw new ServiceException("The request could not be updated!");
        });
        notifyObservers(new ChangeEvent(ChangeEventType.UPDATE));
    }

    /**
     * @param userId id of the recipient
     * @return the requests received by the user, newest first
     * @throws IllegalArgumentException if userId is null
     * @throws exception.RepoException  if the requests cannot be read
     */
    public List<FriendRequest> getReceivedRequests(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("The user id must not be null");
        }

        return requestRepo.findAll(r -> r.getToId().equals(userId)).stream()
                .sorted(Comparator.comparing(FriendRequest::getRequestedDate)
                        .thenComparing(FriendRequest::getId)
                        .reversed())
                .collect(Collectors.toList());
    }

    /**
     * Checks if two users have a pending friendship request
     * @param a the first user
     * @param b the second user
     * @return true, if the users have a pending request between them
     *         false, otherwise
     */
    private boolean hasPendingBetween(Long a, Long b) {
        return requestRepo.toStream().anyMatch(r -> r.getStatus() == FriendRequestStatus.PENDING
                && ((r.getFromId().equals(a) && r.getToId().equals(b))
                || (r.getFromId().equals(b) && r.getToId().equals(a))));
    }

    /**
     * Checks if an user exists
     * @param id the id of the user
     * @throws ServiceException if the user doesn't exist
     */
    private void requireUser(Long id) {
        Optional.ofNullable(userRepo.findOne(id))
                .orElseThrow(() -> new ServiceException("User " + id + " does not exist!"));
    }
}
