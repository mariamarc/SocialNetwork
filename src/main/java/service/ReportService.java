package service;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.report.FriendSuggestion;
import domain.report.HistoryEntry;
import domain.report.MonthCount;
import domain.report.StatusCount;
import domain.report.UserStat;
import exception.ServiceException;
import repo.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Computes the reports of the social network (history, top users, friend suggestions, statistics).
 * All the reports are computed with streams, from the data that already exists in the repositories.
 */
public class ReportService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    private final Repository<Long, FriendRequest> requestRepo;

    /**
     * The constructor of the ReportService
     * @param userRepo       repository of users
     * @param friendshipRepo repository of friendships
     * @param requestRepo    repository of friend requests
     */
    public ReportService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo,
                         Repository<Long, FriendRequest> requestRepo)
    {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
    }

    /**
     * R1. The history of a user between two dates: the friendships created and the requests
     * sent / received (with their status), sorted chronologically.
     * @param userId id of the user
     * @param from   the first day of the period
     * @param to     the last day of the period
     * @return the events from the period, oldest first
     * @throws ServiceException if a date is missing or from is after to
     */
    public List<HistoryEntry> getHistory(Long userId, LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ServiceException("Both dates must be selected!");
        }
        if (from.isAfter(to)) {
            throw new ServiceException("The start date must be before the end date!");
        }

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        Stream<HistoryEntry> friendships = friendshipRepo.toStream()
                .filter(f -> f.involvesUser(userId))
                .map(f -> new HistoryEntry(f.getFriendshipStartDate(), "Friendship",
                        "Became friends with " + fullName(f.getOtherUserId(userId))));

        Stream<HistoryEntry> sent = requestRepo.toStream()
                .filter(r -> r.getFromId().equals(userId))
                .map(r -> new HistoryEntry(r.getRequestedDate(), "Request sent",
                        "To " + fullName(r.getToId()) + " (" + r.getStatus() + ")"));

        Stream<HistoryEntry> received = requestRepo.toStream()
                .filter(r -> r.getToId().equals(userId))
                .map(r -> new HistoryEntry(r.getRequestedDate(), "Request received",
                        "From " + fullName(r.getFromId()) + " (" + r.getStatus() + ")"));

        return Stream.concat(Stream.concat(friendships, sent), received)
                .filter(e -> !e.date().isBefore(start) && e.date().isBefore(end))
                .sorted(Comparator.comparing(HistoryEntry::date))
                .collect(Collectors.toList());
    }

    /**
     * R2. The first n users with the most friends; users with the same number of friends
     * are ordered by last name, then by first name.
     * @param n how many users to return
     * @return at most n users, together with their number of friends
     * @throws ServiceException if n is not positive
     */
    public List<UserStat> getTopUsers(int n) {
        if (n <= 0) {
            throw new ServiceException("N must be a positive number!");
        }

        Map<Long, Set<Long>> friends = friendsOfEveryUser();

        return userRepo.toStream()
                .map(u -> new UserStat(u, friends.getOrDefault(u.getId(), Set.of()).size()))
                .sorted(Comparator.comparingLong(UserStat::nrFriends).reversed()
                        .thenComparing(s -> s.user().getLastName())
                        .thenComparing(s -> s.user().getFirstName()))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * R3. Friend suggestions: the friends of the user's friends who are not already friends with the user,
     * ordered by the number of mutual friends (most first).
     * @param userId id of the user
     * @return the suggested users, together with the number of mutual friends
     */
    public List<FriendSuggestion> getFriendSuggestions(Long userId) {
        Map<Long, Set<Long>> friends = friendsOfEveryUser();
        Set<Long> myFriends = friends.getOrDefault(userId, Set.of());

        // id of a friend of a friend -> how many of my friends know them
        Map<Long, Long> mutualCount = myFriends.stream()
                .flatMap(friendId -> friends.get(friendId).stream())
                .filter(id -> !id.equals(userId) && !myFriends.contains(id))
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));

        return mutualCount.entrySet().stream()
                .map(e -> new FriendSuggestion(userRepo.findOne(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(FriendSuggestion::mutualFriends).reversed()
                        .thenComparing(s -> s.user().getLastName()))
                .collect(Collectors.toList());
    }

    /**
     * R4. The number of requests (sent or received by the user) for each status.
     * Every status appears in the result, even if it has 0 requests.
     * @param userId id of the user
     * @return one entry for each status
     */
    public List<StatusCount> getRequestsPerStatus(Long userId) {
        List<FriendRequest> myRequests = requestRepo.toStream()
                .filter(r -> r.getFromId().equals(userId) || r.getToId().equals(userId))
                .collect(Collectors.toList());

        // for each status, count my requests that have it
        return Arrays.stream(FriendRequestStatus.values())          // PENDING, APPROVED, REJECTED
                .map(status -> new StatusCount(status, myRequests.stream()
                        .filter(r -> r.getStatus() == status)
                        .count()))
                .collect(Collectors.toList());
    }

    /**
     * R4. The number of new friendships of the user in each month, in chronological order.
     * @param userId id of the user
     * @return one entry for each month that has at least one new friendship
     */
    public List<MonthCount> getNewFriendshipsPerMonth(Long userId) {
        List<Friendship> myFriendships = friendshipRepo.toStream()
                .filter(f -> f.involvesUser(userId))
                .collect(Collectors.toList());

        // first find the different months, then count the friendships from each month
        return myFriendships.stream()
                .map(f -> YearMonth.from(f.getFriendshipStartDate()))   // 2026-10, 2026-11, 2026-11 ...
                .distinct()                                              // 2026-10, 2026-11
                .sorted()                                                // chronological order
                .map(month -> new MonthCount(month, myFriendships.stream()
                        .filter(f -> YearMonth.from(f.getFriendshipStartDate()).equals(month))
                        .count()))
                .collect(Collectors.toList());
    }

    /**
     * Gives the full name of a user.
     * @param id id of the user
     * @return "FirstName LastName"
     */
    private String fullName(Long id){
        User found = userRepo.findOne(id);
        return found.getFirstName() + " " + found.getLastName();
    }

    /**
     * Loads all the friendships once and groups them: user id -> ids of their friends.
     * Users without friends do not appear in the map.
     * @return the friends of every user
     */
    private Map<Long, Set<Long>> friendsOfEveryUser(){
        return friendshipRepo.toStream()
                .flatMap(f -> Stream.of(Map.entry(f.getFirstUserId(), f.getSecondUserId()),
                        Map.entry(f.getSecondUserId(), f.getFirstUserId())))
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())));
    }

}
