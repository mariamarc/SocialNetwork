package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.criteria.UserCriteria;
import exception.ServiceException;
import repo.Repository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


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

        return friendshipRepo.toStream().filter(f -> f.involvesUser(userId))
                .map(f -> f.getOtherUserId(userId))
                .map(userRepo::findOne)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

//        List<User> friends = new ArrayList<>();
//        for(Friendship f : friendshipRepo.findAll()){
//            if(f.involvesUser(userId)){
//                long user1Id = f.getFirstUserId();
//                long user2Id = f.getSecondUserId();
//
//                if(userId.equals(user1Id)){
//                    friends.add(userRepo.findOne(user2Id));
//                }
//                else {
//                    friends.add(userRepo.findOne(user1Id));
//                }
//            }
//        }
//        return friends;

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
        Optional.ofNullable(userRepo.findOne(idUser1))
                .orElseThrow(() -> new ServiceException("The first user does not exist!\n"));
        Optional.ofNullable(userRepo.findOne(idUser2))
                .orElseThrow(() -> new ServiceException("The second user does not exist!\n"));

        Friendship friendship = new Friendship(idUser1, idUser2, LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));

        // If a friendship is found with this ID, throw an exception
        Optional.ofNullable(friendshipRepo.findOne(friendship.getId())).ifPresent(existing -> {
            throw new ServiceException("These users are already friends!");
        });

        // If save returns a non-null value, it means a conflict occurred
        Optional.ofNullable(friendshipRepo.save(friendship)).ifPresent(failed -> {
            throw new ServiceException("The friendship could not be saved!");
        });
    }


    /**
     * Deletes a friendship by its users ids
     * @param user1Id the first user id
     * @param user2Id the second user id
     * @throws ServiceException if the friendships doesn't exist
     */
    public void deleteFriendship(Long user1Id, Long user2Id) {
        Tuple<Long, Long> friendshipId = new Tuple<>(Math.min(user1Id, user2Id), Math.max(user1Id, user2Id));

        // If delete returns null (meaning it didn't exist), throw an exception
        Optional.ofNullable(friendshipRepo.delete(friendshipId))
                .orElseThrow(() -> new ServiceException("The friendship with ID " + friendshipId + " does not exist!"));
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

        List<Tuple<Long,Long>> toDeleteIds = friendshipRepo.toStream()
                .filter(f -> f.involvesUser(userId))
                .map(Friendship::getId)
                .toList();

        toDeleteIds.forEach(friendshipRepo::delete);

//        List<Tuple<Long, Long>> toDelete = new ArrayList<>();
//
//        for (Friendship f : friendshipRepo.findAll()) {
//            if (f.involvesUser(userId)) {
//                toDelete.add(f.getId());
//            }
//        }
//        for (Tuple<Long, Long> id : toDelete) {
//            friendshipRepo.delete(id);
//        }
    }

    /**
     * Returns a list of users which don't have friends
     * @return the list of users that don't have friends
     */
    public List<User> getUsersWithoutFriends() {
        Set<Long> withFriends = friendshipRepo.toStream()
                .flatMap(f -> Stream.of(f.getFirstUserId(), f.getSecondUserId()))
                .collect(Collectors.toSet());
        return userRepo.findAll(UserCriteria.withoutFriends(withFriends));
    }

    /**
     * DFS algorithm for traversing connected components
     * @param current current user (node)
     * @param visited set of already visited user IDs
     */
    private void dfs(User current, Set<Long> visited) {
        visited.add(current.getId());
        getFriends(current.getId()).stream()
                .filter(f -> !visited.contains(f.getId()))
                .forEach(f -> dfs(f, visited));
    }

    /**
     * Finds the community of a given user
     * @param start the given user
     * @return the community of a given user (using DFS algorithm)
     */
    private Set<Long> communityOf(User start) {
        Set<Long> visited = new HashSet<>();
        dfs(start, visited);
        return visited; // the visited set is the community
    }

    /**
     * Finds all communities in the social network
     * @return all communities (a list of lists of users)
     */
    private List<Set<Long>> findCommunities() {
        return userRepo.toStream()
                .map(this::communityOf)
                .distinct()                   // users in the same community give equal sets
                .collect(Collectors.toList());
    }

    /**
     * Returns the number of communities
     * @return the number of communities
     */
    public int getNumberOfCommunities() {
        return findCommunities().size();
    }

    /**
     * Calculates the longest path in a community starting from a given user
     * @param current current user from which to start searching
     * @param onPath set of user IDs currently traversed on the path
     * @return length of the longest path starting from current
     */
    private int longestPathFrom(User current, Set<Long> onPath) {
        onPath.add(current.getId());
        int best = getFriends(current.getId()).stream()
                .filter(f -> !onPath.contains(f.getId()))
                .mapToInt(f -> 1 + longestPathFrom(f, onPath))
                .max()
                .orElse(0);
        onPath.remove(current.getId());       // backtrack, after the terminal operation finished
        return best;
    }

    /**
     * Finds the length of the longest path in a community (connected component)
     * @param community the community to find the longest path in
     * @return the length of the longest path
     */
    private int longestPathInCommunity(Set<Long> community) {
        return community.stream()
                .map(userRepo::findOne)
                .mapToInt(u -> longestPathFrom(u, new HashSet<>()))
                .max()
                .orElse(0);
    }

    /**
     * Converts a set of ids to the list of users corresponding to the ids
     * @param ids the set of longs
     * @return a list of users
     */
    private List<User> toUsers(Set<Long> ids) {
        return ids.stream()
                .map(userRepo::findOne)
                .sorted(Comparator.comparing(User::getId))
                .collect(Collectors.toList());
    }

    /**
     * Finds the most sociable community (having the longest path)
     * @return list of users in the most sociable community
     */
    public List<User> getMostSociableCommunity() {
        return findCommunities().stream()
                .max(Comparator.comparingInt(this::longestPathInCommunity))
                .map(this::toUsers)
                .orElse(Collections.emptyList());
    }



//    /**
//     * Finds the most sociable community (having the longest path)
//     * @return list of users in the most sociable community
//     */
////    public List<User> getMostSociableCommunity() {
////        List<User> bestCommunity = new ArrayList<>();
////        int bestLength = -1;
////
////        for (List<User> community : findCommunities()) {
////            int length = longestPathInCommunity(community);
////            if (length > bestLength) {
////                bestLength = length;
////                bestCommunity = community;
////            }
////        }
////        return bestCommunity;
////        return null;
////    }
//
//    /**
//     * Finds the length of the longest path in a community (connected component)
//     * @param community the community to find the longest path in
//     * @return the length of the longest path
//     */
////    private int longestPathInCommunity(List<User> community) {
////        int best = 0;
////        for (User start : community) {
////            best = Math.max(best, longestPathFrom(start, new HashSet<>()));
////        }
////        return best;
////    }
//
//    /**
//     * Calculates the longest path in a community starting from a given user
//     * @param current current user from which to start searching
//     * @param onPath set of user IDs currently traversed on the path
//     * @return length of the longest path starting from current
//     */
////    private int longestPathFrom(User current, Set<Long> onPath) {
////        onPath.add(current.getId());
////
////        int best = 0;
////        for (User friend : getFriends(current.getId())) {
////            if (!onPath.contains(friend.getId())) {
////                best = Math.max(best, 1 + longestPathFrom(friend, onPath));
////            }
////        }
////        onPath.remove(current.getId());   // backtrack
////        return best;
////    }

}