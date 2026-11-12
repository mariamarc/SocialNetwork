package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.ServiceException;
import repo.Repository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * Manages friendship relations and community analysis in the network.
 */
public class FriendshipService {

    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public FriendshipService(Repository<Long, User> repoU, Repository<Tuple<Long, Long>, Friendship> repoF) {
        this.userRepo = repoU;
        this.friendshipRepo = repoF;
    }

    /**
     * Finds all friends of a user by their ID
     * @param userId the user ID
     * @return list of friend users
     */
    public List<User> getFriends(Long userId){
        List<User> friends = new ArrayList<>();
        for(Friendship f : friendshipRepo.findAll()){
            if(f.involvesUser(userId)){
                long user1Id = f.getFirstUserId();
                long user2Id = f.getSecondUserId();

                if(userId.equals(user1Id)){
                    friends.add(userRepo.findOne(user2Id));
                }
                else {
                    friends.add(userRepo.findOne(user1Id));
                }
            }
        }
        return friends;
    }

    /**
     * Creates a friendship between two users
     * @param idUser1 id of the first user
     * @param idUser2 id of the second user
     * @throws ServiceException if one or both users do not exist or they are already friends
     * @throws exception.ValidationException if the IDs are not valid
     * @throws exception.RepoException if writing to file fails
     */
    public void createFriendship(Long idUser1, Long idUser2) {
        User u1 = userRepo.findOne(idUser1);
        User u2 = userRepo.findOne(idUser2);

        if (u1 == null || u2 == null) {
            throw new ServiceException("One or both users do not exist!\n");
        }

        Friendship friendship = new Friendship(idUser1, idUser2, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));

        if (friendshipRepo.findOne(friendship.getId()) != null) {
            throw new ServiceException("These users are already friends!");
        }

        if (friendshipRepo.save(friendship) != null) {
            throw new ServiceException("The friendship could not be saved!");
        }
    }


    /**
     * Deletes a friendship by its users ids
     * @param user1Id the first user id
     * @param user2Id the second user id
     * @throws ServiceException if the friendships doesn't exist
     */
    public void deleteFriendship(Long user1Id, Long user2Id) {
        Tuple<Long, Long> friendshipId = new Tuple<>(Math.min(user1Id, user2Id), Math.max(user1Id, user2Id));

        Friendship deleted = friendshipRepo.delete(friendshipId);
        if (deleted == null) {
            throw new ServiceException("The friendship with ID " + friendshipId + " does not exist!");
        }
    }

    /**
     * Returns all friendships
     * @return all friendships
     */
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }

    /**
     * Removes every friendship that involves the given user.
     * @param userId id of the user
     * @throws IllegalArgumentException if userId is null
     */
    public void removeFriendshipsOf(Long userId) {
        List<Tuple<Long, Long>> toDelete = new ArrayList<>();
        for (Friendship f : friendshipRepo.findAll()) {
            if (f.involvesUser(userId)) {
                toDelete.add(f.getId());
            }
        }
        for (Tuple<Long, Long> id : toDelete) {
            friendshipRepo.delete(id);
        }
    }


    /**
     * Finds all communities in the social network
     * @return all communities (a list of lists of users)
     */
    private List<List<User>> findCommunities() {
        List<List<User>> communities = new ArrayList<>();
        Set<Long> visited = new HashSet<>();

        for (User user : userRepo.findAll()) {
            if (!visited.contains(user.getId())) {
                List<User> community = new ArrayList<>();
                dfs(user, visited, community);
                communities.add(community);
            }
        }
        return communities;
    }

    /**
     * DFS algorithm for traversing connected components
     * @param current current user (node)
     * @param visited set of already visited user IDs
     * @param community list of users in the current community
     */
    private void dfs(User current, Set<Long> visited, List<User> community) {
        visited.add(current.getId());
        community.add(current);

        for (User friend : getFriends(current.getId())) {
            if (!visited.contains(friend.getId())) {
                dfs(friend, visited, community);
            }
        }
    }

    /**
     * Returns the number of communities
     * @return the number of communities
     */
    public int getNumberOfCommunities() {
        return findCommunities().size();
    }

    /**
     * Finds the most sociable community (having the longest path)
     * @return list of users in the most sociable community
     */
    public List<User> getMostSociableCommunity() {
        List<User> bestCommunity = new ArrayList<>();
        int bestLength = -1;

        for (List<User> community : findCommunities()) {
            int length = longestPathInCommunity(community);
            if (length > bestLength) {
                bestLength = length;
                bestCommunity = community;
            }
        }
        return bestCommunity;
    }

    /**
     * Finds the length of the longest path in a community (connected component)
     * @param community the community to find the longest path in
     * @return the length of the longest path
     */
    private int longestPathInCommunity(List<User> community) {
        int best = 0;
        for (User start : community) {
            best = Math.max(best, longestPathFrom(start, new HashSet<>()));
        }
        return best;
    }

    /**
     * Calculates the longest path in a community starting from a given user
     * @param current current user from which to start searching
     * @param onPath set of user IDs currently traversed on the path
     * @return length of the longest path starting from current
     */
    private int longestPathFrom(User current, Set<Long> onPath) {
        onPath.add(current.getId());

        int best = 0;
        for (User friend : getFriends(current.getId())) {
            if (!onPath.contains(friend.getId())) {
                best = Math.max(best, 1 + longestPathFrom(friend, onPath));
            }
        }
        onPath.remove(current.getId());   // backtrack
        return best;
    }
}